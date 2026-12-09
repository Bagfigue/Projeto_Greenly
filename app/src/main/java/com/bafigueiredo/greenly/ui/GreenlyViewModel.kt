package com.bafigueiredo.greenly.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bafigueiredo.greenly.BuildConfig
import com.bafigueiredo.greenly.data.PlantasRepository
import com.bafigueiredo.greenly.model.Planta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LoadState {
    data object Idle : LoadState
    data object Loading : LoadState
    data class Success(val plantas: List<Planta>) : LoadState
    data class Error(val message: String) : LoadState
}

class GreenlyViewModel(
    private val repository: PlantasRepository = PlantasRepository()
) : ViewModel() {
    private val _colecao = MutableStateFlow<List<Planta>>(emptyList())
    val colecao: StateFlow<List<Planta>> = _colecao.asStateFlow()

    private val _catalogo = MutableStateFlow<LoadState>(LoadState.Idle)
    val catalogo: StateFlow<LoadState> = _catalogo.asStateFlow()

    private val _detalhe = MutableStateFlow<LoadState>(LoadState.Idle)
    val detalhe: StateFlow<LoadState> = _detalhe.asStateFlow()

    fun pesquisar(termo: String) {
        if (termo.isBlank()) {
            _catalogo.value = LoadState.Error("Digite o nome de uma planta para pesquisar.")
            return
        }
        viewModelScope.launch {
            _catalogo.value = LoadState.Loading
            try {
                _catalogo.value = LoadState.Success(repository.buscarCatalogo(termo))
            } catch (_: Exception) {
                _catalogo.value = LoadState.Error(
                    if (BuildConfig.PERENUAL_API_KEY.isBlank())
                        "Configure sua chave da Perenual em secrets.properties e tente novamente."
                    else "Não foi possível consultar a Perenual. Verifique a conexão, a chave e o limite diário da API."
                )
            }
        }
    }

    fun carregarDetalhe(id: Int) {
        viewModelScope.launch {
            _detalhe.value = LoadState.Loading
            try {
                _detalhe.value = LoadState.Success(listOf(repository.buscarDetalhes(id)))
            } catch (_: Exception) {
                _detalhe.value = LoadState.Error("Não foi possível carregar os detalhes desta planta.")
            }
        }
    }

    fun adicionar(planta: Planta) {
        if (_colecao.value.none { it.id == planta.id }) _colecao.value = _colecao.value + planta
    }

    fun remover(id: Int) {
        _colecao.value = _colecao.value.filterNot { it.id == id }
    }

    class Factory : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = GreenlyViewModel() as T
    }
}