package com.bafigueiredo.greenly

import java.time.Duration
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlantaTest {

    private val agora = LocalDateTime.now()

    private fun cuidadoEmDia() = Cuidado(intervaloHoras = 24, ultimoRegistro = agora.minusHours(1))
    private fun cuidadoAtrasado() = Cuidado(intervaloHoras = 24, ultimoRegistro = agora.minusHours(30))

    private fun planta(rega: Cuidado, adubacao: Cuidado, local: String? = "Sala") = Planta(
        id = "teste",
        nome = "Teste",
        nomeCientifico = "Testus plantus",
        local = local,
        tags = emptyList(),
        descricao = "",
        detalhes = DetalhesPlantaInfo(),
        rega = rega,
        adubacao = adubacao
    )

    // ---------------------------------------------------------------- status

    @Test
    fun status_saudavel_quandoNenhumCuidadoAtrasado() {
        assertEquals(StatusPlanta.SAUDAVEL, planta(cuidadoEmDia(), cuidadoEmDia()).status)
    }

    @Test
    fun status_atencao_quandoSoUmCuidadoAtrasado() {
        assertEquals(StatusPlanta.ATENCAO, planta(cuidadoAtrasado(), cuidadoEmDia()).status)
        assertEquals(StatusPlanta.ATENCAO, planta(cuidadoEmDia(), cuidadoAtrasado()).status)
    }

    @Test
    fun status_critico_quandoOsDoisAtrasados() {
        assertEquals(StatusPlanta.CRITICO, planta(cuidadoAtrasado(), cuidadoAtrasado()).status)
    }

    // ---------------------------------------------------------------- cuidado

    @Test
    fun tempoRestante_eADiferencaAteOVencimento() {
        val base = LocalDateTime.of(2026, 10, 1, 8, 0)
        val cuidado = Cuidado(intervaloHoras = 7 * 24, ultimoRegistro = base)

        assertEquals(Duration.ofHours(7 * 24 - 10), cuidado.tempoRestante(base.plusHours(10)))
    }

    @Test
    fun concluir_reiniciaContagemParaOIntervaloCompleto() {
        val cuidado = cuidadoAtrasado()

        val concluido = cuidado.registrar(agora)

        assertTrue(cuidado.estaPendente(agora))
        assertFalse(concluido.estaPendente(agora))
        assertEquals(Duration.ofHours(24), concluido.tempoRestante(agora))
        assertEquals(0, concluido.progresso(agora))
    }

    @Test
    fun semRegistro_estaPendente() {
        assertTrue(Cuidado(intervaloHoras = 24).estaPendente())
    }

    @Test(expected = IllegalArgumentException::class)
    fun intervaloInvalido_lancaExcecao() {
        Cuidado(intervaloHoras = 0)
    }

    // ---------------------------------------------------------------- coleção

    @Test
    fun adicionar_defineLocalEComecaContagensDoZero() {
        val fora = planta(Cuidado(24), Cuidado(48), local = null)
        assertFalse(fora.naColecao)

        val dentro = fora.adicionarA("Varanda", agora)

        assertTrue(dentro.naColecao)
        assertEquals("Varanda", dentro.local)
        assertEquals(Duration.ofHours(24), dentro.rega.tempoRestante(agora))
        assertEquals(Duration.ofHours(48), dentro.adubacao.tempoRestante(agora))
        assertEquals(StatusPlanta.SAUDAVEL, dentro.status)
    }

    @Test
    fun remover_tiraDaColecaoEApagaLembretes() {
        val comLembrete = planta(
            cuidadoEmDia().alternarLembrete(),
            cuidadoEmDia().alternarLembrete()
        )

        val removida = comLembrete.removerDaColecao()

        assertFalse(removida.naColecao)
        assertNull(removida.local)
        assertNull(removida.rega.ultimoRegistro)
        assertFalse(removida.rega.lembreteAtivo)
        assertFalse(removida.adubacao.lembreteAtivo)
    }

    @Test
    fun comCuidado_trocaSoOCuidadoPedido() {
        val original = planta(cuidadoEmDia(), cuidadoEmDia())
        val novaRega = cuidadoAtrasado()

        val alterada = original.comCuidado(TipoCuidado.REGA, novaRega)

        assertEquals(novaRega, alterada.rega)
        assertEquals(original.adubacao, alterada.adubacao)
    }

    // ---------------------------------------------------------------- dados simulados

    @Test
    fun catalogo_temPlantasDaColecaoEPlantasSoDoCatalogo() {
        assertTrue(PlantasData.colecao.isNotEmpty())
        assertFalse(PlantasData.buscarPorId("avenca")!!.naColecao)
        assertNull(PlantasData.buscarPorId("nao-existe"))
    }

    @Test
    fun similares_apontamParaPlantasExistentesNoCatalogo() {
        val todas = PlantasData.colecao + listOf("jiboia-branca", "renda-portuguesa", "avenca")
            .mapNotNull { PlantasData.buscarPorId(it) }

        for (planta in todas) {
            assertEquals(planta.similaresIds.size, PlantasData.similaresDe(planta).size)
        }
    }

    @Test
    fun adicionarERemoverNoCatalogo_mudamAColecao() {
        val antes = PlantasData.colecao.size
        val avenca = PlantasData.buscarPorId("avenca")!!

        PlantasData.atualizar(avenca.adicionarA("Quarto"))
        assertEquals(antes + 1, PlantasData.colecao.size)

        PlantasData.atualizar(PlantasData.buscarPorId("avenca")!!.removerDaColecao())
        assertEquals(antes, PlantasData.colecao.size)
    }
}
