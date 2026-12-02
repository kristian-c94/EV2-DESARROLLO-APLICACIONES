package com.duoc.madera.repository

import com.duoc.madera.data.model.Proveedor
import com.duoc.madera.data.remote.MicroservicioRetrofit
import com.duoc.madera.data.remote.ProveedorApiService

// Repositorio que accede al microservicio proveedores-api
open class ProveedorRepository(
    private val api: ProveedorApiService = MicroservicioRetrofit.proveedoresApi
) {
    open suspend fun listar(): List<Proveedor> = api.listar()

    open suspend fun crear(proveedor: Proveedor): Proveedor = api.crear(proveedor)

    open suspend fun actualizar(id: Long, proveedor: Proveedor): Proveedor = api.actualizar(id, proveedor)

    open suspend fun eliminar(id: Long) {
        api.eliminar(id)
    }
}
