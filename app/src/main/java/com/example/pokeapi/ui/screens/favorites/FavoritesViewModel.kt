package com.example.pokeapi.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokeapi.data.repository.PokemonRepository
import com.example.pokeapi.domain.model.PokemonItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class FavoritesViewModel(private val repository: PokemonRepository) : ViewModel() {
    val favorites: Flow<List<PokemonItem>> = repository.getAllFavorites()?.map { entities ->
        entities.map { entity ->
            PokemonItem(
                id = entity.id,
                name = entity.name,
                imageUrl = entity.imageUrl,
                types = emptyList() // Room only stores basic info, types are fetched on detail if needed
            )
        }
    } ?: kotlinx.coroutines.flow.flowOf(emptyList())

    fun toggleFavorite(pokemon: PokemonItem) {
        viewModelScope.launch {
            repository.toggleFavorite(pokemon)
        }
    }
}
