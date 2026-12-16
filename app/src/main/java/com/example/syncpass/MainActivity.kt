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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.syncpass.data.remote.dto.ActividadesApi
import com.example.syncpass.data.remote.dto.EventoRequest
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    private val db by lazy {
        Room.databaseBuilder(applicationContext, SyncPassBdd::class.java, "syncpass.db")
            .addMigrations(
                SyncPassBdd.MIGRATION_1_2,
                SyncPassBdd.MIGRATION_2_3,
                SyncPassBdd.MIGRATION_3_4
            )
            .build()
    }

    private val registroApi by lazy {
        Retrofit.Builder()
            .baseUrl(getString(R.string.registro_base_url))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RegistroApi::class.java)
    }

    private val actividadesApi by lazy {
        Retrofit.Builder()
            .baseUrl(getString(R.string.actividades_base_url))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ActividadesApi::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            db.eventoDao().contar()
        }
        setContent {
            var eventos by remember { mutableStateOf<List<EventoEntity>>(emptyList()) }
            var errorEventos by remember { mutableStateOf<String?>(null) }
            var cargandoEventos by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()
            val asistenciasFlow = remember { db.asistenciaDao().observarAsistencias() }
            val asistencias by asistenciasFlow.collectAsState(initial = emptyList())

            suspend fun actualizarEventos() {
                cargandoEventos = true
                errorEventos = null
                try {
                    val respuesta = actividadesApi.listarEventos()
                    if (!respuesta.isSuccessful) {
                        throw IllegalStateException("HTTP ${respuesta.code()}")
                    }
                    eventos = (respuesta.body()
                        ?: throw IllegalStateException("Respuesta vacía"))
                        .map { it.toEntity() }
                        .sortedBy { it.fechaHoraMillis }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    errorEventos = "No se pudieron cargar los eventos. Revisa la conexión con Actividades."
                } finally {
                    cargandoEventos = false
                }
            }

            SyncpassTheme {
                val navController = rememberNavController()
                var tipoActual by remember { mutableStateOf<TipoParticipante?>(null) }
                var usuarioActualId by remember { mutableStateOf<Long?>(null) }
                var eventoActualId by remember { mutableIntStateOf(0) }
                var ultimoRegistro by remember { mutableStateOf<AsistenciaEntity?>(null) }
                val backStackEntry by navController.currentBackStackEntryAsState()
                val rutaActual = backStackEntry?.destination?.route

                LaunchedEffect(usuarioActualId) {
                    if (usuarioActualId != null) actualizarEventos()
                }

                Scaffold(
                    bottomBar = {
                        if (tipoActual == TipoParticipante.ESTUDIANTE &&
                            (rutaActual == Routes.HOME_ESTUDIANTE ||
                            rutaActual == Routes.ESCANER ||
                            rutaActual == Routes.PENDIENTES)
                        ) {
                            BarraInferior(
                                rutaActual = rutaActual,
                                eventoSeleccionado = eventoActualId != 0,
                                onNavegar = { ruta ->
                                    if (ruta != rutaActual) {
                                        navController.navigate(ruta) {
                                            popUpTo(Routes.HOME_ESTUDIANTE) { saveState = true }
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
                                        val usuario = respuesta.body()
                                        val autenticado = respuesta.isSuccessful && usuario?.rol == tipo
                                        if (autenticado && usuario != null) {
                                            tipoActual = usuario.rol
                                            usuarioActualId = usuario.id
                                        }
                                        autenticado
                                    },
                                    onLoginSuccess = { rol ->
                                        navController.navigate(Routes.inicioPara(rol)) {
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
                                    },
                                    onRegistroSuccess = {
                                        navController.popBackStack()
                                    },
                                    onVolverClick = { navController.popBackStack() }
                                )
                            }
                            composable(Routes.HOME) {
                                if (tipoActual == TipoParticipante.DOCENTE) {
                                    HomeScreen(
                                        titulo = "Panel docente",
                                        eventos = eventos,
                                        puedeCrearEvento = true,
                                        onCrearEvento = { navController.navigate(Routes.CREAR_EVENTO) },
                                        onEventoClick = { id -> navController.navigate(Routes.detalle(id)) },
                                        cargandoEventos = cargandoEventos,
                                        errorEventos = errorEventos,
                                        onReintentar = { scope.launch { actualizarEventos() } }
                                    )
                                }
                            }
                            composable(Routes.HOME_ESTUDIANTE) {
                                if (tipoActual == TipoParticipante.ESTUDIANTE) {
                                    HomeScreen(
                                        titulo = "Eventos para estudiantes",
                                        eventos = eventos,
                                        puedeCrearEvento = false,
                                        onCrearEvento = {},
                                        onEventoClick = { id -> navController.navigate(Routes.detalle(id)) },
                                        cargandoEventos = cargandoEventos,
                                        errorEventos = errorEventos,
                                        onReintentar = { scope.launch { actualizarEventos() } }
                                    )
                                }
                            }
                            composable(Routes.HOME_ASISTENTE) {
                                if (tipoActual == TipoParticipante.ASISTENTE) {
                                    HomeScreen(
                                        titulo = "Eventos disponibles",
                                        eventos = eventos,
                                        puedeCrearEvento = false,
                                        onCrearEvento = {},
                                        onEventoClick = { id -> navController.navigate(Routes.detalle(id)) },
                                        cargandoEventos = cargandoEventos,
                                        errorEventos = errorEventos,
                                        onReintentar = { scope.launch { actualizarEventos() } }
                                    )
                                }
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
                                        puedeTomarAsistencia = tipoActual == TipoParticipante.ESTUDIANTE,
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
                                            val usuarioId = usuarioActualId
                                                ?: throw IllegalStateException("Inicia sesión nuevamente")
                                            val respuesta = actividadesApi.crearEvento(
                                                EventoRequest(
                                                    creadoPorUsuarioId = usuarioId,
                                                    titulo = titulo,
                                                    lugar = lugar,
                                                    fechaHoraMillis = fechaHoraMillis,
                                                    maxCupos = maxCupos
                                                )
                                            )
                                            if (!respuesta.isSuccessful) {
                                                val mensaje = when (respuesta.code()) {
                                                    400 -> "Revisa los datos del evento"
                                                    403 -> "El usuario no tiene permiso para crear eventos"
                                                    else -> "No se pudo crear el evento: HTTP ${respuesta.code()}"
                                                }
                                                throw IllegalStateException(mensaje)
                                            }
                                            val creado = respuesta.body()?.toEntity()
                                                ?: throw IllegalStateException("Respuesta vacía al crear el evento")
                                            eventos = (eventos + creado)
                                                .distinctBy { it.id }
                                                .sortedBy { it.fechaHoraMillis }
                                            Toast.makeText(
                                                this@MainActivity,
                                                "Evento creado",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            navController.popBackStack()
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
                                if (tipoActual != TipoParticipante.ESTUDIANTE) {
                                    Text(
                                        "Solo los estudiantes pueden usar el escáner",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                } else if (eventoActualId == 0) {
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
                                if (tipoActual == TipoParticipante.ESTUDIANTE && registro != null) {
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
                                if (tipoActual == TipoParticipante.ESTUDIANTE) {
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
}
