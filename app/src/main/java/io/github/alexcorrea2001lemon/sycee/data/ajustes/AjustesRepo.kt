package io.github.alexcorrea2001lemon.sycee.data.ajustes

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.alexcorrea2001lemon.sycee.ui.theme.Acento
import io.github.alexcorrea2001lemon.sycee.ui.theme.Logo
import io.github.alexcorrea2001lemon.sycee.ui.theme.ModoAcento
import io.github.alexcorrea2001lemon.sycee.ui.theme.TamanoTexto
import io.github.alexcorrea2001lemon.sycee.ui.theme.Tema
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class Ajustes(
    val tema: Tema = Tema.AUTOMATICO,
    val modoAcento: ModoAcento = ModoAcento.PALETA,
    val acento: Acento = Acento.POR_DEFECTO,
    val acentoPersonalizado: Long = Acento.POR_DEFECTO.argb,
    val iconoLogo: Logo = Logo.A,
    val iconoColor: Acento = Acento.POR_DEFECTO,
    val tamanoTexto: TamanoTexto = TamanoTexto.NORMAL,
    val modoDiscreto: Boolean = false,
    val sueldoHabitual: Long? = null,
    val actualizacionesSoloWifi: Boolean = true,
    val buscarActualizaciones: Boolean = true,
    val bienvenidaVista: Boolean = false,
    val versionDisponible: String? = null,
    val driveSoloWifi: Boolean = false,
    val notificaciones: Boolean = false,
    val avisoSueldo: Boolean = true,
    val avisoPagos: Boolean = true,
    val avisoPresupuestos: Boolean = true,
    val bloqueo: Boolean = false,
    val vibracion: Boolean = true,
    val compacto: Boolean = false,
    /** Orden de las tarjetas de Inicio («ultimos,ahorrado,…»; vacío = el de siempre) y las que no se muestran. */
    val tarjetasInicio: String = "",
    val tarjetasOcultas: Set<String> = emptySet(),
    val formaTarjetas: io.github.alexcorrea2001lemon.sycee.ui.theme.FormaTarjetas = io.github.alexcorrea2001lemon.sycee.ui.theme.FormaTarjetas.NORMAL,
    /** Importes mostrados con la huella: se vuelven a ocultar al salir de la app. */
    val discretoTemporal: Boolean = false,
    val letra: io.github.alexcorrea2001lemon.sycee.ui.theme.TipoLetra = io.github.alexcorrea2001lemon.sycee.ui.theme.TipoLetra.SISTEMA,
    /** Ingresos en azul y gastos en naranja (se distinguen mejor sin ver bien el rojo y el verde). */
    val coloresAccesibles: Boolean = false,
    /** Fondo y tarjetas con un toque del color de la app. */
    val tinteFondo: Boolean = false,
    /** Cuánto tiempo fuera de la app antes de pedir otra vez la huella. */
    val bloqueoTras: BloqueoTras = BloqueoTras.UN_MINUTO,
    /** Impide capturas de pantalla y oculta Sycee en la lista de apps recientes. */
    val ocultarEnRecientes: Boolean = false,
)

/** Tiempo fuera de la app tras el que se vuelve a pedir la identidad. */
enum class BloqueoTras(val nombre: String, val ms: Long) {
    AL_INSTANTE("Al instante", 0L),
    UN_MINUTO("1 minuto", 60_000L),
    CINCO_MINUTOS("5 minutos", 300_000L),
    QUINCE_MINUTOS("15 minutos", 900_000L),
}

private val Context.almacen: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

@Singleton
class AjustesRepo internal constructor(private val store: DataStore<Preferences>) {
    @Inject constructor(@ApplicationContext context: Context) : this(context.almacen)

    private object K {
        val tema = stringPreferencesKey("tema")
        val modoAcento = stringPreferencesKey("modo_acento")
        val acento = stringPreferencesKey("acento")
        val acentoPersonalizado = longPreferencesKey("acento_personalizado")
        val iconoLogo = stringPreferencesKey("icono_logo")
        val iconoColor = stringPreferencesKey("icono_color")
        val tamanoTexto = stringPreferencesKey("tamano_texto")
        val modoDiscreto = booleanPreferencesKey("modo_discreto")
        val sueldo = longPreferencesKey("sueldo_habitual")
        val soloWifi = booleanPreferencesKey("actualizar_solo_wifi")
        val buscar = booleanPreferencesKey("buscar_actualizaciones")
        val bienvenida = booleanPreferencesKey("bienvenida_vista")
        val versionDisponible = stringPreferencesKey("version_disponible")
        val driveSoloWifi = booleanPreferencesKey("drive_solo_wifi")
        val notificaciones = booleanPreferencesKey("notificaciones")
        val avisoSueldo = booleanPreferencesKey("aviso_sueldo")
        val avisoPagos = booleanPreferencesKey("aviso_pagos")
        val avisoPresupuestos = booleanPreferencesKey("aviso_presupuestos")
        val avisosHechos = stringSetPreferencesKey("avisos_hechos")
        val copiaLocal = longPreferencesKey("ultima_copia_local")
        val bloqueo = booleanPreferencesKey("bloqueo")
        val mantenimiento = longPreferencesKey("ultimo_mantenimiento")
        val vibracion = booleanPreferencesKey("vibracion")
        val compacto = booleanPreferencesKey("compacto")
        val tarjetasInicio = androidx.datastore.preferences.core.stringPreferencesKey("tarjetas_inicio")
        val tarjetasOcultas = stringSetPreferencesKey("tarjetas_ocultas")
        val formaTarjetas = stringPreferencesKey("forma_tarjetas")
        val discretoTemporal = booleanPreferencesKey("discreto_temporal")
        val letra = stringPreferencesKey("letra")
        val coloresAccesibles = booleanPreferencesKey("colores_accesibles")
        val tinteFondo = booleanPreferencesKey("tinte_fondo")
        val bloqueoTras = stringPreferencesKey("bloqueo_tras")
        val ocultarEnRecientes = booleanPreferencesKey("ocultar_en_recientes")
    }

    val ajustes: Flow<Ajustes> = store.data.map { p ->
        val d = Ajustes()
        Ajustes(
            tema = enumO(p[K.tema], d.tema),
            modoAcento = enumO(p[K.modoAcento], d.modoAcento),
            acento = enumO(p[K.acento], d.acento),
            acentoPersonalizado = p[K.acentoPersonalizado] ?: d.acentoPersonalizado,
            iconoLogo = enumO(p[K.iconoLogo], d.iconoLogo),
            iconoColor = enumO(p[K.iconoColor], d.iconoColor),
            tamanoTexto = enumO(p[K.tamanoTexto], d.tamanoTexto),
            modoDiscreto = p[K.modoDiscreto] ?: d.modoDiscreto,
            sueldoHabitual = p[K.sueldo],
            actualizacionesSoloWifi = p[K.soloWifi] ?: d.actualizacionesSoloWifi,
            buscarActualizaciones = p[K.buscar] ?: d.buscarActualizaciones,
            bienvenidaVista = p[K.bienvenida] ?: d.bienvenidaVista,
            versionDisponible = p[K.versionDisponible],
            driveSoloWifi = p[K.driveSoloWifi] ?: d.driveSoloWifi,
            notificaciones = p[K.notificaciones] ?: d.notificaciones,
            avisoSueldo = p[K.avisoSueldo] ?: d.avisoSueldo,
            avisoPagos = p[K.avisoPagos] ?: d.avisoPagos,
            avisoPresupuestos = p[K.avisoPresupuestos] ?: d.avisoPresupuestos,
            bloqueo = p[K.bloqueo] ?: d.bloqueo,
            vibracion = p[K.vibracion] ?: d.vibracion,
            compacto = p[K.compacto] ?: d.compacto,
            tarjetasInicio = p[K.tarjetasInicio] ?: d.tarjetasInicio,
            tarjetasOcultas = p[K.tarjetasOcultas] ?: d.tarjetasOcultas,
            formaTarjetas = enumO(p[K.formaTarjetas], d.formaTarjetas),
            discretoTemporal = p[K.discretoTemporal] ?: d.discretoTemporal,
            letra = enumO(p[K.letra], d.letra),
            coloresAccesibles = p[K.coloresAccesibles] ?: d.coloresAccesibles,
            tinteFondo = p[K.tinteFondo] ?: d.tinteFondo,
            bloqueoTras = enumO(p[K.bloqueoTras], d.bloqueoTras),
            ocultarEnRecientes = p[K.ocultarEnRecientes] ?: d.ocultarEnRecientes,
        )
    }

    suspend fun tema(t: Tema) = store.edit { it[K.tema] = t.name }
    suspend fun acento(a: Acento) = store.edit { it[K.acento] = a.name; it[K.modoAcento] = ModoAcento.PALETA.name }
    suspend fun acentoPersonalizado(argb: Long) = store.edit { it[K.acentoPersonalizado] = argb; it[K.modoAcento] = ModoAcento.PERSONALIZADO.name }
    suspend fun acentoFondoPantalla() = store.edit { it[K.modoAcento] = ModoAcento.FONDO_PANTALLA.name }
    suspend fun icono(logo: Logo, color: Acento) = store.edit { it[K.iconoLogo] = logo.name; it[K.iconoColor] = color.name }
    suspend fun tamanoTexto(t: TamanoTexto) = store.edit { it[K.tamanoTexto] = t.name }
    suspend fun modoDiscreto(v: Boolean) = store.edit { it[K.modoDiscreto] = v; it[K.discretoTemporal] = false }
    suspend fun sueldoHabitual(c: Long?) = store.edit { if (c == null) it.remove(K.sueldo) else it[K.sueldo] = c }
    suspend fun actualizacionesSoloWifi(v: Boolean) = store.edit { it[K.soloWifi] = v }
    suspend fun buscarActualizaciones(v: Boolean) = store.edit { it[K.buscar] = v }
    suspend fun driveSoloWifi(v: Boolean) = store.edit { it[K.driveSoloWifi] = v }
    suspend fun notificaciones(v: Boolean) = store.edit { it[K.notificaciones] = v }
    suspend fun avisoSueldo(v: Boolean) = store.edit { it[K.avisoSueldo] = v }
    suspend fun avisoPagos(v: Boolean) = store.edit { it[K.avisoPagos] = v }
    suspend fun avisoPresupuestos(v: Boolean) = store.edit { it[K.avisoPresupuestos] = v }
    suspend fun bloqueo(v: Boolean) = store.edit { it[K.bloqueo] = v }

    suspend fun letra(l: io.github.alexcorrea2001lemon.sycee.ui.theme.TipoLetra) = store.edit { it[K.letra] = l.name }
    suspend fun coloresAccesibles(v: Boolean) = store.edit { it[K.coloresAccesibles] = v }
    suspend fun tinteFondo(v: Boolean) = store.edit { it[K.tinteFondo] = v }
    suspend fun bloqueoTras(b: BloqueoTras) = store.edit { it[K.bloqueoTras] = b.name }
    suspend fun ocultarEnRecientes(v: Boolean) = store.edit { it[K.ocultarEnRecientes] = v }

    suspend fun vibracion(v: Boolean) = store.edit { it[K.vibracion] = v }
    suspend fun compacto(v: Boolean) = store.edit { it[K.compacto] = v }
    suspend fun tarjetasInicio(orden: List<String>, ocultas: Set<String>) = store.edit { it[K.tarjetasInicio] = orden.joinToString(","); it[K.tarjetasOcultas] = ocultas }
    suspend fun formaTarjetas(f: io.github.alexcorrea2001lemon.sycee.ui.theme.FormaTarjetas) = store.edit { it[K.formaTarjetas] = f.name }

    /** Muestra los importes hasta salir de la app (tras pedir la huella). */
    suspend fun mostrarImportesTemporal() = store.edit { it[K.modoDiscreto] = false; it[K.discretoTemporal] = true }

    /** Al salir de la app: si se mostraron con la huella, se vuelven a ocultar. */
    suspend fun volverADiscretoSiTemporal() = store.edit {
        if (it[K.discretoTemporal] == true) { it[K.modoDiscreto] = true; it[K.discretoTemporal] = false }
    }

    /** Día (epoch) de la última copia guardada en archivo. */
    suspend fun ultimaCopiaLocal(): Long? = store.data.first()[K.copiaLocal]
    suspend fun ultimaCopiaLocal(dia: Long) = store.edit { it[K.copiaLocal] = dia }

    suspend fun ultimoMantenimiento(): Long? = store.data.first()[K.mantenimiento]
    suspend fun ultimoMantenimiento(dia: Long) = store.edit { it[K.mantenimiento] = dia }

    suspend fun avisosHechos(): Set<String> = store.data.first()[K.avisosHechos].orEmpty()

    /** Guarda los avisos ya mostrados (los 300 últimos, para no crecer sin fin). */
    suspend fun anotarAvisos(claves: Collection<String>) = store.edit { p ->
        p[K.avisosHechos] = (p[K.avisosHechos].orEmpty().toList() + claves).distinct().takeLast(300).toSet()
    }

    suspend fun bienvenidaVista() = store.edit { it[K.bienvenida] = true }
    suspend fun versionDisponible(v: String?) = store.edit { if (v == null) it.remove(K.versionDisponible) else it[K.versionDisponible] = v }

    private inline fun <reified E : Enum<E>> enumO(v: String?, d: E): E =
        v?.let { s -> enumValues<E>().firstOrNull { it.name == s } } ?: d
}
