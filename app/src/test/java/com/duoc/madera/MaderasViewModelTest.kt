package com.duoc.madera

import com.duoc.madera.data.model.Madera
import com.duoc.madera.repository.MaderaRepository
import com.duoc.madera.viewmodels.MaderasViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

// Prueba de la lógica de negocio del catálogo: validación del formulario y CRUD.
// Se mockea MaderaRepository, así no se usa la red ni el microservicio.
@OptIn(ExperimentalCoroutinesApi::class)
class MaderasViewModelTest : StringSpec({

    // viewModelScope usa Dispatchers.Main, que no existe fuera de Android:
    // se reemplaza por un dispatcher de prueba que ejecuta las corrutinas al instante
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val maderasIniciales = listOf(
        Madera(id = 1, nombre = "Nogal", tipo = "Madera Dura", descripcion = "Durable")
    )

    fun crearViewModel(repo: MaderaRepository): MaderasViewModel {
        coEvery { repo.listar() } returns maderasIniciales
        return MaderasViewModel(repo)
    }

    "al iniciar debe cargar la lista desde el repositorio" {
        val repo = mockk<MaderaRepository>()
        val viewModel = crearViewModel(repo)

        viewModel.maderas.value shouldBe maderasIniciales
    }

    "el formulario vacío no es válido y muestra los tres errores" {
        val repo = mockk<MaderaRepository>()
        val viewModel = crearViewModel(repo)

        viewModel.abrirNueva()
        viewModel.validarFormulario() shouldBe false

        val errores = viewModel.formulario.value!!.errores
        errores.nombre shouldBe "El nombre es obligatorio"
        errores.tipo shouldBe "El tipo es obligatorio"
        errores.descripcion shouldBe "La descripción es obligatoria"
    }

    "un nombre de menos de 3 caracteres no es válido" {
        val repo = mockk<MaderaRepository>()
        val viewModel = crearViewModel(repo)

        viewModel.abrirNueva()
        viewModel.onNombreChange("Ro")
        viewModel.onTipoChange("Madera Dura")
        viewModel.onDescripcionChange("Resistente")

        viewModel.validarFormulario() shouldBe false
        viewModel.formulario.value!!.errores.nombre shouldBe "El nombre debe tener al menos 3 caracteres"
    }

    "guardar una madera nueva válida llama a crear() (POST) y cierra el formulario" {
        val repo = mockk<MaderaRepository>()
        val viewModel = crearViewModel(repo)
        val esperada = Madera(id = null, nombre = "Raulí", tipo = "Madera Semidura", descripcion = "Nativa")
        coEvery { repo.crear(esperada) } returns esperada.copy(id = 2)

        viewModel.abrirNueva()
        viewModel.onNombreChange("Raulí")
        viewModel.onTipoChange("Madera Semidura")
        viewModel.onDescripcionChange("Nativa")
        viewModel.guardar()

        coVerify(exactly = 1) { repo.crear(esperada) }
        viewModel.formulario.value.shouldBeNull()
    }

    "guardar una madera existente llama a actualizar() (PUT) con su id" {
        val repo = mockk<MaderaRepository>()
        val viewModel = crearViewModel(repo)
        val editada = maderasIniciales[0].copy(descripcion = "Muy durable")
        coEvery { repo.actualizar(1, editada) } returns editada

        viewModel.abrirEdicion(maderasIniciales[0])
        viewModel.onDescripcionChange("Muy durable")
        viewModel.guardar()

        coVerify(exactly = 1) { repo.actualizar(1, editada) }
    }

    "eliminar llama a eliminar() (DELETE) con el id de la madera" {
        val repo = mockk<MaderaRepository>()
        val viewModel = crearViewModel(repo)
        coEvery { repo.eliminar(1) } returns Unit

        viewModel.eliminar(maderasIniciales[0])

        coVerify(exactly = 1) { repo.eliminar(1) }
    }
})
