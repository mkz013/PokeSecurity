package app.ktsec1.network

import com.squareup.moshi.Json

data class PokemonDetailResponse(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "height") val height: Int,
    @Json(name = "weight") val weight: Int,
    @Json(name = "base_experience") val baseExperience: Int? = null,
    @Json(name = "abilities") val abilities: List<AbilitySlot> = emptyList(),
    @Json(name = "stats") val stats: List<StatSlot> = emptyList(),
    @Json(name = "types") val types: List<TypeSlot> = emptyList(),
    @Json(name = "sprites") val sprites: Sprites? = null
)

data class AbilitySlot(
    @Json(name = "ability") val ability: NamedResource,
    @Json(name = "is_hidden") val isHidden: Boolean,
    @Json(name = "slot") val slot: Int
)

data class StatSlot(
    @Json(name = "base_stat") val baseStat: Int,
    @Json(name = "effort") val effort: Int,
    @Json(name = "stat") val stat: NamedResource
)

data class TypeSlot(
    @Json(name = "slot") val slot: Int,
    @Json(name = "type") val type: NamedResource
)

data class NamedResource(
    @Json(name = "name") val name: String,
    @Json(name = "url") val url: String
)

data class Sprites(
    @Json(name = "front_default") val frontDefault: String? = null,
    @Json(name = "front_shiny") val frontShiny: String? = null,
    @Json(name = "other") val other: OtherSprites? = null
)

data class OtherSprites(
    @Json(name = "official-artwork") val officialArtwork: OfficialArtwork? = null
)

data class OfficialArtwork(
    @Json(name = "front_default") val frontDefault: String? = null
)
