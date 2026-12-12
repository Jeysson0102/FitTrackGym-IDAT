package com.jeyssonperez.fittrackgym.data.repository

import android.text.Html
import com.jeyssonperez.fittrackgym.data.local.dao.EjercicioCacheDao
import com.jeyssonperez.fittrackgym.data.local.entity.EjercicioCacheEntity
import com.jeyssonperez.fittrackgym.data.remote.api.ClimaApiService
import com.jeyssonperez.fittrackgym.data.remote.api.FitnessApiService
import com.jeyssonperez.fittrackgym.domain.model.EjercicioRemoto
import com.jeyssonperez.fittrackgym.domain.repository.CatalogoRepository

class CatalogoRepositoryImpl(
    private val fitnessApi: FitnessApiService,
    private val climaApi: ClimaApiService,
    private val cacheDao: EjercicioCacheDao
) : CatalogoRepository {

    override suspend fun obtenerEjercicios(forzarRemoto: Boolean): Result<List<EjercicioRemoto>> {
        return runCatching {
            val locales = cacheDao.obtenerTodos().map { it.toDomain() }
            if (!forzarRemoto && locales.isNotEmpty()) {
                return@runCatching locales
            }
            try {
                val response = fitnessApi.obtenerEjercicios(limit = 30)
                val mapeados = response.results.mapNotNull { dto ->
                    // Prioriza traduccion en espanol (4) o ingles (2)
                    val trad = dto.translations.firstOrNull { it.language == 4 && !it.name.isNullOrBlank() }
                        ?: dto.translations.firstOrNull { it.language == 2 && !it.name.isNullOrBlank() }
                        ?: dto.translations.firstOrNull { !it.name.isNullOrBlank() }
                        ?: return@mapNotNull null

                    val descLimpia = Html.fromHtml(
                        trad.description ?: "Ejercicio recomendado para rutinas de fuerza y resistencia.",
                        Html.FROM_HTML_MODE_COMPACT
                    ).toString().trim()

                    EjercicioRemoto(
                        id = dto.id,
                        nombre = trad.name!!.trim(),
                        categoria = dto.category?.name ?: "General",
                        descripcion = descLimpia.ifBlank { "Ejercicio funcional para control en gimnasio." }
                    )
                }.distinctBy { it.id }

                if (mapeados.isNotEmpty()) {
                    cacheDao.guardarTodos(mapeados.map { EjercicioCacheEntity.fromDomain(it) })
                    mapeados
                } else {
                    locales.ifEmpty { catalogoRespaldoOffline() }
                }
            } catch (e: Exception) {
                if (locales.isNotEmpty()) locales else throw e
            }
        }
    }

    override suspend fun consultarClimaSede(
        ciudad: String,
        latitud: Double,
        longitud: Double
    ): Result<String> {
        return runCatching {
            val resp = climaApi.obtenerClimaActual(latitud, longitud)
            val temp = resp.currentWeather?.temperature
                ?: throw IllegalStateException("No se recibieron datos climaticos.")
            val viento = resp.currentWeather.windspeed
            "Temperatura en $ciudad: $temp °C | Viento: $viento km/h"
        }
    }

    private fun catalogoRespaldoOffline(): List<EjercicioRemoto> = listOf(
        EjercicioRemoto(1, "Press de Banca con Barra", "Pecho", "Acostado en banco plano, baja la barra controladamente hasta el pecho y empuja hacia arriba."),
        EjercicioRemoto(2, "Sentadilla Libre", "Piernas", "Pies al ancho de los hombros, desciende manteniendo la espalda recta y sube impulsando con talones."),
        EjercicioRemoto(3, "Peso Muerto Rumano", "Espalda / Isquiotibiales", "Bisagra de cadera con barra pegada al cuerpo y ligera flexion de rodillas."),
        EjercicioRemoto(4, "Remo con Mancuerna", "Espalda", "Apoya rodilla y mano en banco, tracciona la mancuerna hacia la cadera.")
    )
}
