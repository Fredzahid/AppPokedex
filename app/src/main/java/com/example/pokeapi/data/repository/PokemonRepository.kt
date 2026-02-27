package com.example.pokeapi.data.repository

import com.example.pokeapi.data.local.FavoritePokemonDao
import com.example.pokeapi.data.local.FavoritePokemonEntity
import com.example.pokeapi.data.remote.RetrofitClient
import com.example.pokeapi.domain.model.PokemonDetail
import com.example.pokeapi.domain.model.PokemonItem
import com.example.pokeapi.domain.model.Stat
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow

data class PokemonListResult(
    val pokemon: List<PokemonItem>,
    val totalCount: Int
)

class PokemonRepository(private val favoriteDao: FavoritePokemonDao? = null) {
    private val api = RetrofitClient.api
    private val typeTranslations = mapOf(
        "normal" to "Normal", "fire" to "Fuego", "water" to "Agua",
        "electric" to "Eléctrico", "grass" to "Planta", "ice" to "Hielo",
        "fighting" to "Lucha", "poison" to "Veneno", "ground" to "Tierra",
        "flying" to "Volador", "psychic" to "Psíquico", "bug" to "Bicho",
        "rock" to "Roca", "ghost" to "Fantasma", "dragon" to "Dragón",
        "dark" to "Siniestro", "steel" to "Acero", "fairy" to "Hada"
    )

    suspend fun getPokemonList(limit: Int = 20, offset: Int = 0): PokemonListResult = coroutineScope {
        val response = api.getPokemonList(limit, offset)
        val pokemonList = response.results.map { entry ->
            async {
                val id = entry.url.trimEnd('/').split("/").last().toInt()
                val detail = api.getPokemonDetail(id)
                PokemonItem(
                    id = id,
                    name = entry.name.replaceFirstChar { it.uppercase() },
                    imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png",
                    types = detail.types.map { typeSlot ->
                        typeTranslations[typeSlot.type.name] ?: typeSlot.type.name.replaceFirstChar { it.uppercase() }
                    }
                )
            }
        }.awaitAll()
        PokemonListResult(pokemonList, response.count)
    }

    suspend fun getPokemonDetail(id: Int): PokemonDetail = coroutineScope {
        val detailDeferred = async { api.getPokemonDetail(id) }
        val speciesDeferred = async { api.getPokemonSpecies(id) }
        val response = detailDeferred.await()
        val species = speciesDeferred.await()
        
        val spanishName = species.names.firstOrNull { it.language.name == "es" }?.name
            ?: response.name.replaceFirstChar { it.uppercase() }
        val genus = species.genera.firstOrNull { it.language.name == "es" }?.genus ?: ""
        val description = species.flavorTextEntries.lastOrNull { it.language.name == "es" }
            ?.flavorText?.replace("\n", " ")?.replace("\u000c", " ") ?: ""

        PokemonDetail(
            id = response.id,
            name = spanishName,
            height = response.height,
            weight = response.weight,
            types = response.types.map { typeSlot ->
                typeTranslations[typeSlot.type.name] ?: typeSlot.type.name.replaceFirstChar { it.uppercase() }
            },
            imageUrl = response.sprites.other?.officialArtwork?.frontDefault ?: response.sprites.frontDefault ?: "",
            stats = response.stats.map { statSlot ->
                Stat(name = statSlot.stat.name, value = statSlot.baseStat)
            },
            genus = genus,
            description = description
        )
    }

    // Favoritos
    fun getAllFavorites(): Flow<List<FavoritePokemonEntity>>? = favoriteDao?.getAllFavorites()

    suspend fun toggleFavorite(pokemon: PokemonItem) {
        favoriteDao?.let { dao ->
            if (dao.isFavorite(pokemon.id)) {
                dao.deleteFavorite(FavoritePokemonEntity(pokemon.id, pokemon.name, pokemon.imageUrl))
            } else {
                dao.insertFavorite(FavoritePokemonEntity(pokemon.id, pokemon.name, pokemon.imageUrl))
            }
        }
    }

    suspend fun isFavorite(id: Int): Boolean = favoriteDao?.isFavorite(id) ?: false
}
