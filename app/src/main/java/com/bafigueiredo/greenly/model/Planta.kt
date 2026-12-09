package com.bafigueiredo.greenly.model

import kotlinx.serialization.Serializable

@Serializable
data class Planta(
    val id: Int,
    val nome: String,
    val nomeCientifico: String,
    val imagemUrl: String? = null,
    val familia: String? = null,
    val origem: String? = null,
    val descricao: String,
    val luminosidade: String? = null,
    val rega: String? = null,
    val ciclo: String? = null
)