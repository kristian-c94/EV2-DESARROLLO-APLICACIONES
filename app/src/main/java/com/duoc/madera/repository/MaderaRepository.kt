package com.duoc.madera.repository

import com.duoc.madera.data.model.Madera
import com.duoc.madera.data.remote.MaderaApiService
import com.duoc.madera.data.remote.MicroservicioRetrofit

// Repositorio que accede al microservicio. Recibe el servicio por parámetro
// para poder reemplazarlo por un mock en las pruebas unitarias.
open class MaderaRepository(
    private val api: MaderaApiService = MicroservicioRetrofit.api
) {
    // Lista local de respaldo por si el backend no está encendido (modo offline / autónomo)
    private val maderasLocales = mutableListOf(
        Madera(1L, "Pino Insigne Tratado", "Madera Blanda / Estructural", "Alta resistencia a la humedad por autoclave. Ideal para fundaciones, tabiquería y estructuras en terrenos húmedos o lluviosos."),
        Madera(2L, "Roble Pellín", "Madera Dura", "Alta densidad y durabilidad natural inigualable. Recomendado para cimientos expuestos, pilotes y estructuras pesadas sobre terrenos arcillosos."),
        Madera(3L, "Eucalyptus Nitens", "Madera Semidura", "Gran resistencia mecánica y tracción. Muy utilizado en pisos, revestimientos y vigas maestras para construcciones en zonas de viento."),
        Madera(4L, "Coigüe Nativo", "Madera Semidura", "Excelente comportamiento estructural y acabado uniforme. Adecuado para techumbres, cerchas y tabiques en zonas de clima templado."),
        Madera(5L, "Raulí", "Madera Noble", "Estabilidad dimensional y gran belleza estética. Ideal para terminaciones finas, puertas, marcos y revestimientos interiores de alta gama.")
    )
    private var nextId = 6L

    open suspend fun listar(): List<Madera> {
        return try {
            val resultado = api.listar()
            if (resultado.isNotEmpty()) {
                maderasLocales.clear()
                maderasLocales.addAll(resultado)
            }
            resultado
        } catch (e: Exception) {
            maderasLocales.toList()
        }
    }

    open suspend fun crear(madera: Madera): Madera {
        return try {
            api.crear(madera)
        } catch (e: Exception) {
            val nueva = madera.copy(id = nextId++)
            maderasLocales.add(nueva)
            nueva
        }
    }

    open suspend fun actualizar(id: Long, madera: Madera): Madera {
        return try {
            api.actualizar(id, madera)
        } catch (e: Exception) {
            val index = maderasLocales.indexOfFirst { it.id == id }
            if (index != -1) {
                maderasLocales[index] = madera.copy(id = id)
            } else {
                maderasLocales.add(madera.copy(id = id))
            }
            madera
        }
    }

    open suspend fun eliminar(id: Long) {
        try {
            api.eliminar(id)
        } catch (_: Exception) {
            maderasLocales.removeAll { it.id == id }
        }
    }
}
