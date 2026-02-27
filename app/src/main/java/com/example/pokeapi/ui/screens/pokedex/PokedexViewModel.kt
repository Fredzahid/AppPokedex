package com.example.pokeapi.ui.screens.pokedex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokeapi.data.repository.PokemonRepository
import com.example.pokeapi.domain.model.PokemonItem
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.min

class PokedexViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val pageSize = 20
    private val maxPokemon = 151 // Límite de la primera generación
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _currentPage = MutableStateFlow(0)
    
    // Lista completa de Pokémon (Caché local para búsqueda global)
    private val allPokemon = MutableStateFlow<List<PokemonItem>>(emptyList())

    val uiState: StateFlow<PokedexUiState> = combine(
        allPokemon,
        _searchQuery,
        _currentPage
    ) { pokemonList, query, page ->
        if (pokemonList.isEmpty()) {
            PokedexUiState.Loading
        } else {
            val filtered = if (query.isBlank()) {
                pokemonList
            } else {
                pokemonList.filter { 
                    it.name.contains(query, ignoreCase = true) || 
                    it.id.toString() == query ||
                    it.types.any { type -> type.contains(query, ignoreCase = true) }
                }
            }

            if (query.isBlank()) {
                // Modo Paginación: Mostrar solo los 20 de la página actual
                val start = page * pageSize
                val end = min(start + pageSize, filtered.size)
                val pagedList = if (start < filtered.size) filtered.subList(start, end) else emptyList()
                
                PokedexUiState.Success(
                    pokemonList = pagedList,
                    currentPage = page,
                    totalPages = ceil(maxPokemon.toDouble() / pageSize).toInt(),
                    isSearching = false
                )
            } else {
                // Modo Búsqueda: Mostrar todos los resultados filtrados sin paginar barras
                PokedexUiState.Success(
                    pokemonList = filtered,
                    currentPage = 0,
                    totalPages = 1,
                    isSearching = true
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PokedexUiState.Loading)

    init {
        fetchAllPokemon()
    }

    private fun fetchAllPokemon() {
        viewModelScope.launch {
            try {
                // Cargamos los 151 Pokémon de una vez para permitir búsqueda instantánea global
                val result = repository.getPokemonList(limit = maxPokemon, offset = 0)
                allPokemon.value = result.pokemon
            } catch (e: Exception) {
                // Manejar error si es necesario
            }
        }
    }

    fun loadPage(pageIndex: Int) {
        _currentPage.value = pageIndex
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(pokemon: PokemonItem) {
        viewModelScope.launch {
            repository.toggleFavorite(pokemon)
        }
    }
}
