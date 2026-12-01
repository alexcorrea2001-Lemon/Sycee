package io.github.alexcorrea2001lemon.sycee

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import io.github.alexcorrea2001lemon.sycee.data.ajustes.AjustesRepo
import io.github.alexcorrea2001lemon.sycee.data.icono.IconoApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class SyceeApp : Application(), Configuration.Provider {
    @Inject lateinit var fabricaTrabajos: HiltWorkerFactory
    @Inject lateinit var ajustes: AjustesRepo

    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(fabricaTrabajos).build()

    override fun onCreate() {
        super.onCreate()
        // Si la app se cerró de golpe con los importes a la vista (huella), vuelven a ocultarse.
        alcance.launch { runCatching { ajustes.volverADiscretoSiTemporal() } }
        // El icono elegido se aplica cuando la app pasa a segundo plano: así el lanzador lo recoge
        // en cuanto vuelves a la pantalla de inicio y la app no se cierra en mitad de un ajuste.
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = io.github.alexcorrea2001lemon.sycee.ui.bloqueo.Cerrojo.alVolver()

            override fun onStop(owner: LifecycleOwner) {
                io.github.alexcorrea2001lemon.sycee.ui.bloqueo.Cerrojo.alSalir()
                alcance.launch {
                    runCatching { ajustes.volverADiscretoSiTemporal() } // importes vistos con la huella: se ocultan de nuevo
                    val a = ajustes.ajustes.first()
                    runCatching { IconoApp.aplicarSiCambia(this@SyceeApp, a.iconoLogo, a.iconoColor) }
                }
            }
        })
    }
}
