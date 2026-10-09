package com.bafigueiredo.greenly

import java.time.LocalDateTime

/**
 * Fonte de dados simulada (mock), em memória.
 *
 * Existe um CATÁLOGO com todas as plantas conhecidas pelo app. As que têm `local`
 * preenchido formam a COLEÇÃO do usuário ("Minhas plantas").
 * A lista é imutável: para alterar uma planta, [atualizar] troca a lista por uma nova.
 */
object PlantasData {

    /** Locais que o usuário pode escolher ao adicionar uma planta. */
    val locaisDisponiveis: List<String> = listOf(
        "Cozinha",
        "Quarto",
        "Quintal",
        "Sala",
        "Varanda"
    )

    private var catalogo: List<Planta> = criarCatalogo()

    /** Plantas que o usuário tem em casa. */
    val colecao: List<Planta>
        get() = catalogo.filter { it.naColecao }

    fun buscarPorId(id: String): Planta? {
        return catalogo.find {
            it.id == id
        }
    }

    /** Plantas similares, buscadas no catálogo pelos ids guardados na planta. */
    fun similaresDe(planta: Planta): List<Planta> {
        return planta.similaresIds.mapNotNull { buscarPorId(it) }
    }

    fun atualizar(planta: Planta) {
        catalogo = catalogo.map {
            if (it.id == planta.id) planta else it
        }
    }

    private fun criarCatalogo(): List<Planta> {

        val agora = LocalDateTime.now()

        return listOf(

            // ------------------------------------------------ plantas da coleção
            Planta(
                id = "samambaia",
                nome = "Samambaia",
                nomeCientifico = "Nephrolepis exaltata",
                imagem = R.drawable.samambaia,
                local = "Sala",
                tags = listOf(
                    "Folhagem",
                    "Luz indireta",
                    "Alta"
                ),
                descricao = "A samambaia é uma planta de folhagem muito popular. " +
                        "Suas folhas longas e delicadas dão um aspecto exuberante " +
                        "ao ambiente. Prefere locais com luz indireta e boa umidade.",
                detalhes = DetalhesPlantaInfo(
                    familia = "Nephrolepidaceae",
                    origem = "América Tropical",
                    tipo = "Folhagem",
                    porte = "Médio",
                    luminosidade = "Luz indireta",
                    rega = "Alta",
                    dificuldade = "Fácil"
                ),
                rega = Cuidado(
                    intervaloHoras = 7 * 24,
                    ultimoRegistro = agora.minusDays(4)
                ),
                adubacao = Cuidado(
                    intervaloHoras = 30 * 24,
                    ultimoRegistro = agora.minusDays(15)
                ),
                similaresIds = listOf("jiboia-branca", "renda-portuguesa", "avenca")
            ),

            Planta(
                id = "costela-de-adao",
                nome = "Costela-de-Adão",
                nomeCientifico = "Monstera deliciosa",
                imagem = R.drawable.costela_de_adao,
                local = "Sala",
                tags = listOf(
                    "Folhagem",
                    "Luz indireta",
                    "Média"
                ),
                descricao = "A Costela-de-Adão é uma planta tropical conhecida " +
                        "por suas folhas grandes e recortadas. Prefere ambientes " +
                        "com boa luminosidade indireta e umidade.",
                detalhes = DetalhesPlantaInfo(
                    familia = "Araceae",
                    origem = "América Central",
                    tipo = "Folhagem",
                    porte = "Grande",
                    luminosidade = "Luz indireta",
                    rega = "Média",
                    dificuldade = "Fácil"
                ),
                rega = Cuidado(
                    intervaloHoras = 7 * 24,
                    ultimoRegistro = agora.minusDays(2)
                ),
                adubacao = Cuidado(
                    intervaloHoras = 30 * 24,
                    ultimoRegistro = agora.minusDays(10)
                ),
                similaresIds = listOf("jiboia-branca", "samambaia")
            ),

            Planta(
                id = "gerbera",
                nome = "Gérbera",
                nomeCientifico = "Gerbera jamesonii",
                imagem = R.drawable.gerbera,
                local = "Sala",
                tags = listOf(
                    "Flor",
                    "Luz indireta",
                    "Média"
                ),
                descricao = "A Gérbera é uma planta ornamental conhecida por suas " +
                        "flores coloridas. Gosta de ambientes iluminados e de solo " +
                        "bem drenado.",
                detalhes = DetalhesPlantaInfo(
                    familia = "Asteraceae",
                    origem = "África do Sul",
                    tipo = "Flor",
                    porte = "Médio",
                    luminosidade = "Luz indireta",
                    rega = "Média",
                    dificuldade = "Moderada"
                ),
                // Rega vencida hoje -> status ATENÇÃO
                rega = Cuidado(
                    intervaloHoras = 5 * 24,
                    ultimoRegistro = agora.minusDays(5)
                ),
                adubacao = Cuidado(
                    intervaloHoras = 30 * 24,
                    ultimoRegistro = agora.minusDays(20)
                ),
                similaresIds = listOf("lirio", "violetas")
            ),

            Planta(
                id = "lirio",
                nome = "Lírio",
                nomeCientifico = "Lilium",
                imagem = R.drawable.lirio,
                local = "Quarto",
                tags = listOf(
                    "Flor",
                    "Luz indireta",
                    "Média"
                ),
                descricao = "O Lírio é uma planta ornamental de flores marcantes. " +
                        "Prefere ambientes bem iluminados, mas protegidos do sol direto.",
                detalhes = DetalhesPlantaInfo(
                    familia = "Liliaceae",
                    origem = "Ásia e Europa",
                    tipo = "Flor",
                    porte = "Médio",
                    luminosidade = "Luz indireta",
                    rega = "Média",
                    dificuldade = "Moderada"
                ),
                // Rega E adubação vencidas -> status CRÍTICO (para demonstrar os 3 estados)
                rega = Cuidado(
                    intervaloHoras = 6 * 24,
                    ultimoRegistro = agora.minusDays(8)
                ),
                adubacao = Cuidado(
                    intervaloHoras = 30 * 24,
                    ultimoRegistro = agora.minusDays(31)
                ),
                similaresIds = listOf("gerbera", "violetas")
            ),

            Planta(
                id = "violetas",
                nome = "Violetas",
                nomeCientifico = "Saintpaulia",
                imagem = R.drawable.violetas,
                local = "Quarto",
                tags = listOf(
                    "Flor",
                    "Luz indireta",
                    "Média"
                ),
                descricao = "As violetas são plantas pequenas e delicadas, muito " +
                        "utilizadas para decoração de ambientes internos. Preferem " +
                        "luz indireta e regas moderadas.",
                detalhes = DetalhesPlantaInfo(
                    familia = "Gesneriaceae",
                    origem = "África Oriental",
                    tipo = "Flor",
                    porte = "Pequeno",
                    luminosidade = "Luz indireta",
                    rega = "Média",
                    dificuldade = "Fácil"
                ),
                rega = Cuidado(
                    intervaloHoras = 5 * 24,
                    ultimoRegistro = agora.minusDays(1)
                ),
                adubacao = Cuidado(
                    intervaloHoras = 30 * 24,
                    ultimoRegistro = agora.minusDays(8)
                ),
                similaresIds = listOf("gerbera", "lirio")
            ),

            // ------------------------------------------------ plantas só do catálogo
            // (local = null -> ainda não estão na coleção; sem foto -> usam o placeholder)
            Planta(
                id = "jiboia-branca",
                nome = "Jibóia Branca",
                nomeCientifico = "Epipremnum aureum",
                tags = listOf("Folhagem", "Meia sombra", "Média"),
                descricao = "A jibóia é uma trepadeira de folhas variegadas, muito resistente. " +
                        "Cresce bem em vasos suspensos ou apoiada em tutores.",
                detalhes = DetalhesPlantaInfo(
                    familia = "Araceae",
                    origem = "Ilhas do Pacífico",
                    tipo = "Folhagem",
                    luminosidade = "Meia sombra",
                    rega = "Média",
                    dificuldade = "Fácil"
                ),
                rega = Cuidado(intervaloHoras = 7 * 24),
                adubacao = Cuidado(intervaloHoras = 30 * 24),
                similaresIds = listOf("costela-de-adao", "samambaia")
            ),

            Planta(
                id = "renda-portuguesa",
                nome = "Renda Portuguesa",
                nomeCientifico = "Davallia fejeensis",
                tags = listOf("Folhagem", "Meia sombra", "Alta"),
                descricao = "A renda portuguesa é uma samambaia de folhas rendadas e " +
                        "rizomas peludos que ficam sobre o solo. Gosta de umidade.",
                detalhes = DetalhesPlantaInfo(
                    familia = "Davalliaceae",
                    origem = "Ilhas Fiji",
                    tipo = "Folhagem",
                    luminosidade = "Luz indireta",
                    rega = "Frequente"
                ),
                rega = Cuidado(intervaloHoras = 3 * 24),
                adubacao = Cuidado(intervaloHoras = 30 * 24),
                similaresIds = listOf("samambaia", "avenca")
            ),

            Planta(
                id = "avenca",
                nome = "Avenca",
                nomeCientifico = "Adiantum raddianum",
                tags = listOf("Folhagem", "Meia sombra", "Alta"),
                descricao = "A avenca tem folhinhas delicadas em forma de leque, sobre " +
                        "hastes escuras e finas. Exige solo sempre úmido e boa umidade do ar.",
                detalhes = DetalhesPlantaInfo(
                    familia = "Pteridaceae",
                    origem = "Américas",
                    tipo = "Folhagem",
                    porte = "Pequeno",
                    dificuldade = "Moderada"
                ),
                rega = Cuidado(intervaloHoras = 2 * 24),
                adubacao = Cuidado(intervaloHoras = 30 * 24),
                similaresIds = listOf("samambaia", "renda-portuguesa")
            )
        )
    }
}
