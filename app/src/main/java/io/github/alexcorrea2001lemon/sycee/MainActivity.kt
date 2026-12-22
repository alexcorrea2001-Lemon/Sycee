package io.github.alexcorrea2001lemon.sycee

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.fragment.app.FragmentActivity
import io.github.alexcorrea2001lemon.sycee.ui.bloqueo.Cerrojo
import io.github.alexcorrea2001lemon.sycee.ui.bloqueo.PantallaBloqueo
import dagger.hilt.android.AndroidEntryPoint
import io.github.alexcorrea2001lemon.sycee.ui.nav.AppSycee
import io.github.alexcorrea2001lemon.sycee.ui.theme.SyceeTheme

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    private val vm: MainViewModel by viewModels()

    /** Accesos directos del icono y botón del widget. */
    private fun atender(i: Intent?) {
        vm.destino.value = when (i?.action) {
            ACCION_GASTO -> io.github.alexcorrea2001lemon.sycee.ui.nav.Rutas.gasto()
            ACCION_INGRESO -> io.github.alexcorrea2001lemon.sycee.ui.nav.Rutas.ingreso()
            ACCION_DATOS -> io.github.alexcorrea2001lemon.sycee.ui.nav.Rutas.DATOS
            else -> return
        }
    }

    /** Si la app llevaba abierta desde ayer, al volver se prepara el día nuevo (pagos previstos, papelera, widget). */
    override fun onStart() {
        super.onStart()
        vm.alVolver()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        atender(intent)
    }

    companion object {
        const val ACCION_GASTO = "io.github.alexcorrea2001lemon.sycee.NUEVO_GASTO"
        const val ACCION_INGRESO = "io.github.alexcorrea2001lemon.sycee.NUEVO_INGRESO"
        const val ACCION_DATOS = "io.github.alexcorrea2001lemon.sycee.DATOS"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { vm.ajustes.value == null }
        if (savedInstanceState == null) atender(intent)
        setContent {
            val ajustes by vm.ajustes.collectAsStateWithLifecycle()
            val a = ajustes ?: return@setContent
            val bloqueada by Cerrojo.bloqueada.collectAsStateWithLifecycle()
            val categorias by vm.categorias.collectAsStateWithLifecycle()
            val cerrada = a.bloqueo && bloqueada
            // Cuánto tiempo fuera antes de pedir la huella, y si la app se oculta en «Recientes» y en capturas.
            androidx.compose.runtime.SideEffect {
                Cerrojo.esperaMs = a.bloqueoTras.ms
                if (a.ocultarEnRecientes) window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                else window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
            }
            SyceeTheme(a) {
                androidx.compose.runtime.CompositionLocalProvider(
                    io.github.alexcorrea2001lemon.sycee.ui.comun.LocalCategorias provides categorias,
                    io.github.alexcorrea2001lemon.sycee.ui.comun.LocalDiscreto provides a.modoDiscreto,
                ) {
                Box(Modifier.fillMaxSize()) {
                    // Mientras está bloqueada, lo de debajo no se lee con TalkBack.
                    Box(if (cerrada) Modifier.clearAndSetSemantics { } else Modifier) {
                        AppSycee(a, alTerminarBienvenida = vm::terminarBienvenida)
                    }
                    if (!cerrada) io.github.alexcorrea2001lemon.sycee.ui.comun.CapaHecho()
                    if (cerrada) PantallaBloqueo(a.iconoLogo, a.iconoColor)
                }
                }
            }
        }
    }
}
