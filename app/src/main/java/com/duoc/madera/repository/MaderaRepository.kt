package com.duoc.madera.repository

import com.duoc.madera.data.model.Madera
import com.duoc.madera.data.remote.MaderaApiService
import com.duoc.madera.data.remote.MicroservicioRetrofit

// Repositorio que accede al microservicio. Recibe el servicio por parámetro
// para poder reemplazarlo por un mock en las pruebas unitarias.
open class MaderaRepository(
    private val api: MaderaApiService = MicroservicioRetrofit.api
) {
    open suspend fun listar(): List<Madera> = api.listar()

    open suspend fun crear(madera: Madera): Madera = api.crear(madera)

    open suspend fun actualizar(id: Long, madera: Madera): Madera = api.actualizar(id, madera)

    open suspend fun eliminar(id: Long) {
        api.eliminar(id)
    }
}
