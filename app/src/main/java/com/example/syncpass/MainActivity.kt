package com.example.syncpass

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.room.Room
import com.example.syncpass.data.local.SyncPassBdd
import com.example.syncpass.data.local.entity.AsistenciaEntity
import com.example.syncpass.data.local.entity.EventoEntity
import com.example.syncpass.data.local.insertarDatos
import com.example.syncpass.data.remote.dto.LoginRequest
import com.example.syncpass.data.remote.dto.RegistroApi
import com.example.syncpass.domain.model.TipoParticipante
import com.example.syncpass.ui.components.BarraInferior
import com.example.syncpass.ui.navigation.Routes
import com.example.syncpass.ui.screens.detalle.DetalleScreen
import com.example.syncpass.ui.screens.escaner.EscanerScreen
import com.example.syncpass.ui.screens.escaner.QrEscaneadoScreen
import com.example.syncpass.ui.screens.forms.FormEventoScreen
import com.example.syncpass.ui.screens.home.HomeScreen
import com.example.syncpass.ui.screens.login.LoginScreen
import com.example.syncpass.ui.screens.pendientes.PendientesScreen
import com.example.syncpass.ui.screens.registro.RegistroScreen
import com.example.syncpass.ui.theme.SyncpassTheme
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    private val db by lazy {
        Room.databaseBuilder(applicationContext, SyncPassBdd::class.java, "syncpass.db")
            .addMigrations(SyncPassBdd.MIGRATION_1_2, SyncPassBdd.MIGRATION_2_3)
            .build()
    }

    private val registroApi by lazy {
        Retrofit.Builder()
            .baseUrl(getString(R.string.registro_base_url))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RegistroApi::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            insertarDatos(db.eventoDao())
        }
        setContent {
            val eventosFlow = remember { db.eventoDao().observarEventos() }
            val eventos by eventosFlow.collectAsState(initial = emptyList())
            val asistenciasFlow = remember { db.asistenciaDao().observarAsistencias() }
            val asistencias by asistenciasFlow.collectAsState(initial = emptyList())
            SyncpassTheme {
                val navController = rememberNavController()
                var tipoActual by remember { mutableStateOf<TipoParticipante?>(null) }
                var eventoActualId by remember { mutableIntStateOf(0) }
                var ultimoRegistro by remember { mutableStateOf<AsistenciaEntity?>(null) }
                val backStackEntry by navController.currentBackStackEntryAsState()
                val rutaActual = backStackEntry?.destination?.route

                Scaffold(
                    bottomBar = {
                        if (rutaActual == Routes.HOME ||
                            rutaActual == Routes.ESCANER ||
                            rutaActual == Routes.PENDIENTES
                        ) {
                            BarraInferior(
                                rutaActual = rutaActual,
                                onNavegar = { ruta ->
                                    if (ruta != rutaActual) {
                                        navController.navigate(ruta) {
                                            popUpTo(Routes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(Modifier.padding(innerPadding)) {
                        NavHost(navController = navController, startDestination = Routes.LOGIN) {
                            composable(Routes.LOGIN) {
                                LoginScreen(
                                    onAutenticar = { nombre, contrasena, tipo ->
                                        val respuesta = registroApi.iniciarSesion(
                                            LoginRequest(
                                                nombre,
                                                contrasena,
                                                tipo
                                            )
                                        )
                                        val autenticado =
                                            respuesta.isSuccessful && respuesta.body()?.rol == tipo
                                        if (autenticado) {
                                            tipoActual = respuesta.body()?.rol ?: tipo
                                        }
                                        autenticado
                                    },
                                    onLoginSuccess = {
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(Routes.LOGIN) { inclusive = true }
                                        }
                                    },
                                    onRegistroClick = { navController.navigate(Routes.REGISTRO) }
                                )
                            }
                            composable(Routes.REGISTRO) {
                                RegistroScreen(
                                    onRegistrar = { nombre, contrasena, tipo ->
                                        val respuesta = registroApi.registrar(
                                            LoginRequest(
                                                nombre,
                                                contrasena,
                                                tipo
                                            )
                                        )
                                        if (!respuesta.isSuccessful) {
                                            throw IllegalStateException("No se pudo registrar: ${respuesta.code()}")
                                        }
                                        tipoActual = respuesta.body()?.rol ?: tipo
                                    },
                                    onRegistroSuccess = {
                                        navController.popBackStack()
                                    },
                                    onVolverClick = { navController.popBackStack() }
                                )
                            }
                            composable(Routes.HOME) {
                                HomeScreen(
                                    eventos = eventos,
                                    puedeCrearEvento = tipoActual == TipoParticipante.DOCENTE,
                                    onCrearEvento = { navController.navigate(Routes.CREAR_EVENTO) },
                                    onEventoClick = { id -> navController.navigate(Routes.detalle(id)) }
                                )
                            }
                            composable(
                                route = Routes.DETALLE,
                                arguments = listOf(navArgument("id") { type = NavType.IntType })
                            ) { entrada ->
                                val id = entrada.arguments?.getInt("id")
                                val evento = eventos.find { it.id == id }
                                if (evento != null) {
                                    DetalleScreen(
                                        evento = evento,
                                        onVolver = { navController.popBackStack() },
                                        onTomarAsistencia = {
                                            eventoActualId = evento.id
                                            navController.navigate(Routes.ESCANER)
                                        }
                                    )
                                }
                            }
                            composable(Routes.CREAR_EVENTO) {
                                if (tipoActual == TipoParticipante.DOCENTE) {
                                    FormEventoScreen(
                                        onGuardar = { titulo, lugar, fechaHoraMillis, maxCupos ->
                                            lifecycleScope.launch {
                                                val nuevoId =
                                                    (eventos.maxOfOrNull { it.id } ?: 0) + 1
                                                db.eventoDao().guardar(
                                                    EventoEntity(
                                                        id = nuevoId,
                                                        titulo = titulo,
                                                        lugar = lugar,
                                                        fechaHoraMillis = fechaHoraMillis,
                                                        cantInscritos = 0,
                                                        maxCupos = maxCupos
                                                    )
                                                )
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Evento creado",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                navController.popBackStack()
                                            }
                                        },
                                        onVolver = { navController.popBackStack() }
                                    )
                                } else {
                                    Text(
                                        "Solo los docentes pueden crear eventos",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                            composable(Routes.ESCANER) {
                                if (eventoActualId == 0) {
                                    Text(
                                        "Primero elige un evento en Eventos y presiona «Tomar asistencia».",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                } else {
                                    EscanerScreen(
                                        onQrLeido = { codigo ->
                                            lifecycleScope.launch {
                                                val registro = AsistenciaEntity(
                                                    eventoId = eventoActualId,
                                                    codigoQr = codigo,
                                                    timestampMillis = System.currentTimeMillis()
                                                )
                                                db.asistenciaDao().insertar(registro)
                                                ultimoRegistro = registro
                                                navController.navigate(Routes.QR_ESCANEADO)
                                            }
                                        }
                                    )
                                }
                            }
                            composable(Routes.QR_ESCANEADO) {
                                val registro = ultimoRegistro
                                if (registro != null) {
                                    val hora = Instant.ofEpochMilli(registro.timestampMillis)
                                        .atZone(ZoneId.systemDefault())
                                        .format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                                    val titulo = eventos.find { it.id == registro.eventoId }?.titulo
                                        ?: "Evento"

                                    QrEscaneadoScreen(
                                        codigo = registro.codigoQr,
                                        tituloEvento = titulo,
                                        hora = hora,
                                        onEscanearOtro = { navController.popBackStack() },
                                        onVerPendientes = { navController.navigate(Routes.PENDIENTES) }
                                    )
                                }
                            }
                            composable(Routes.PENDIENTES) {
                                PendientesScreen(
                                    asistencias = asistencias,
                                    onSincronizar = {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Falta conectar con el servidor de Reportes",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}