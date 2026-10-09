package com.bafigueiredo.greenly

import androidx.annotation.DrawableRes
import java.time.Duration
import java.time.LocalDateTime

enum class StatusPlanta {
    SAUDAVEL,
    ATENCAO,
    CRITICO
}


enum class TipoCuidado {
    REGA,
    ADUBACAO
}


data class Cuidado(
    val intervaloHoras: Long,
    val ultimoRegistro: LocalDateTime? = null,
    val lembreteAtivo: Boolean = false
) {

    init {
        require(intervaloHoras > 0) {

        }
    }


    fun proximoRegistro(): LocalDateTime? =
        ultimoRegistro?.plusHours(intervaloHoras)


    fun tempoRestante(
        agora: LocalDateTime = LocalDateTime.now()
    ): Duration {

        val proximo = proximoRegistro() ?: return Duration.ZERO

        val restante = Duration.between(agora, proximo)

        return if (restante.isNegative) {
            Duration.ZERO
        } else {
            restante
        }
    }

    fun estaPendente(
        agora: LocalDateTime = LocalDateTime.now()
    ): Boolean {
        return tempoRestante(agora).isZero
    }


    fun progresso(
        agora: LocalDateTime = LocalDateTime.now()
    ): Int {

        val ultimo = ultimoRegistro ?: return 100

        val decorridoMin =
            Duration.between(ultimo, agora)
                .toMinutes()
                .toDouble()

        val totalMin = intervaloHoras * 60.0

        return ((decorridoMin / totalMin) * 100)
            .toInt()
            .coerceIn(0, 100)
    }


    fun registrar(
        agora: LocalDateTime = LocalDateTime.now()
    ): Cuidado {
        return copy(ultimoRegistro = agora)
    }

    fun alternarLembrete(): Cuidado {
        return copy(
            lembreteAtivo = !lembreteAtivo
        )
    }
}


data class DetalhesPlantaInfo(
    val familia: String? = null,
    val origem: String? = null,
    val tipo: String? = null,
    val porte: String? = null,
    val luminosidade: String? = null,
    val rega: String? = null,
    val dificuldade: String? = null
)


data class Planta(
    val id: String,
    val nome: String,
    val nomeCientifico: String,

    @param:DrawableRes
    val imagem: Int? = null,

    val local: String? = null,
    val tags: List<String>,
    val descricao: String,

    val detalhes: DetalhesPlantaInfo,

    val rega: Cuidado,
    val adubacao: Cuidado,

    val similaresIds: List<String> = emptyList()
) {

    val naColecao: Boolean
        get() = local != null


    val status: StatusPlanta
        get() = when {

            rega.estaPendente() &&
                    adubacao.estaPendente() ->
                StatusPlanta.CRITICO

            rega.estaPendente() ||
                    adubacao.estaPendente() ->
                StatusPlanta.ATENCAO

            else ->
                StatusPlanta.SAUDAVEL
        }

    fun cuidado(tipo: TipoCuidado): Cuidado = when (tipo) {
        TipoCuidado.REGA -> rega
        TipoCuidado.ADUBACAO -> adubacao
    }

    fun comCuidado(tipo: TipoCuidado, novo: Cuidado): Planta = when (tipo) {
        TipoCuidado.REGA -> copy(rega = novo)
        TipoCuidado.ADUBACAO -> copy(adubacao = novo)
    }


    fun adicionarA(
        novoLocal: String,
        agora: LocalDateTime = LocalDateTime.now()
    ): Planta = copy(
        local = novoLocal,
        rega = rega.registrar(agora).copy(lembreteAtivo = false),
        adubacao = adubacao.registrar(agora).copy(lembreteAtivo = false)
    )


    fun removerDaColecao(): Planta = copy(
        local = null,
        rega = rega.copy(ultimoRegistro = null, lembreteAtivo = false),
        adubacao = adubacao.copy(ultimoRegistro = null, lembreteAtivo = false)
    )
}
