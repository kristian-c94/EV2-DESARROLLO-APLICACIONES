package com.duoc.madera

import com.duoc.madera.data.model.Madera
import com.duoc.madera.data.remote.MaderaApiService
import com.duoc.madera.repository.MaderaRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import retrofit2.Response

// Prueba del repositorio que consume el microservicio.
// Se mockea MaderaApiService para no depender de que el microservicio esté corriendo.
class MaderaRepositoryTest : StringSpec({

    "listar() debe retornar las maderas que entrega el microservicio" {
        val fakeMaderas = listOf(
            Madera(id = 1, nombre = "Nogal", tipo = "Madera Dura", descripcion = "Durable"),
            Madera(id = 2, nombre = "Pino", tipo = "Madera Blanda", descripcion = "Fácil de trabajar")
        )
        val mockApi = mockk<MaderaApiService>()
        coEvery { mockApi.listar() } returns fakeMaderas

        val repo = MaderaRepository(mockApi)

        runTest {
            repo.listar() shouldContainExactly fakeMaderas
        }
    }

    "crear() debe enviar la madera al microservicio y retornar la creada con id" {
        val nueva = Madera(nombre = "Raulí", tipo = "Madera Semidura", descripcion = "Nativa")
        val creada = nueva.copy(id = 5)
        val mockApi = mockk<MaderaApiService>()
        coEvery { mockApi.crear(nueva) } returns creada

        val repo = MaderaRepository(mockApi)

        runTest {
            repo.crear(nueva) shouldBe creada
            coVerify(exactly = 1) { mockApi.crear(nueva) }
        }
    }

    "eliminar() debe llamar al endpoint DELETE con el id correcto" {
        val mockApi = mockk<MaderaApiService>()
        coEvery { mockApi.eliminar(3) } returns Response.success(Unit)

        val repo = MaderaRepository(mockApi)

        runTest {
            repo.eliminar(3)
            coVerify(exactly = 1) { mockApi.eliminar(3) }
        }
    }
})
