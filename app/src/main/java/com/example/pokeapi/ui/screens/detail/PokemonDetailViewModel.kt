package com.example.pokeapi.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokeapi.data.repository.PokemonRepository
import com.example.pokeapi.domain.model.PokemonItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PokemonDetailViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<PokemonDetailUiState>(PokemonDetailUiState.Loading)
    val uiState: StateFlow<PokemonDetailUiState> = _uiState

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite

    fun loadPokemon(id: Int) {
        viewModelScope.launch {
            _uiState.value = PokemonDetailUiState.Loading
            try {
                val detail = repository.getPokemonDetail(id)
                _uiState.value = PokemonDetailUiState.Success(detail)
                _isFavorite.value = repository.isFavorite(id)
            } catch (e: Exception) {
                _uiState.value = PokemonDetailUiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun toggleFavorite() {
        val state = _uiState.value
        if (state is PokemonDetailUiState.Success) {
            viewModelScope.launch {
                val pokemonItem = PokemonItem(
                    id = state.pokemon.id,
                    name = state.pokemon.name,
                    imageUrl = state.pokemon.imageUrl,
                    types = state.pokemon.types
                )
                repository.toggleFavorite(pokemonItem)
                _isFavorite.value = repository.isFavorite(state.pokemon.id)
            }
        }
    }
}
