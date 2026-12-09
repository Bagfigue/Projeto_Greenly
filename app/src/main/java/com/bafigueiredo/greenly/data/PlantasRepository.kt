package com.bafigueiredo.greenly.data

import com.bafigueiredo.greenly.model.Planta

class PlantasRepository(
    private val api: PerenualApi = PerenualClient.api,
    private val apiKey: String = PerenualClient.apiKey
) {
    suspend fun buscarCatalogo(termo: String): List<Planta> {
        require(apiKey.isNotBlank()) { "Configure a chave da Perenual no arquivo secrets.properties." }
        return api.searchSpecies(apiKey = apiKey, query = termo.trim()).data.map { it.toPlanta() }
    }

    suspend fun buscarDetalhes(id: Int): Planta {
        require(apiKey.isNotBlank()) { "Configure a chave da Perenual no arquivo secrets.properties." }
        return api.speciesDetails(id = id, apiKey = apiKey).toPlanta()
    }
}

private fun SpeciesDto.toPlanta(): Planta = Planta(
    id = id,
    nome = commonName?.takeIf(String::isNotBlank) ?: scientificNames.firstOrNull() ?: "Planta sem nome",
    nomeCientifico = scientificNames.firstOrNull().orEmpty(),
    imagemUrl = defaultImage?.originalUrl ?: defaultImage?.regularUrl ?: defaultImage?.mediumUrl,
    familia = family,
    origem = origin.takeIf { it.isNotEmpty() }?.joinToString(", "),
    descricao = description?.takeIf(String::isNotBlank)
        ?: "A Perenual não disponibilizou uma descrição para esta espécie.",
    luminosidade = sunlight.takeIf { it.isNotEmpty() }?.joinToString(", "),
    rega = watering,
    ciclo = cycle
)