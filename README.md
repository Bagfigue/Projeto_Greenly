# Greenly 🌱

Aplicativo Android (Kotlin + Views em XML) para cuidar das plantas de casa: ver a coleção,
acompanhar quando regar/adubar cada planta, receber lembretes e descobrir plantas similares.

> Disciplina Programação Mobile 1 — **Parcial: Android Views (XML), navegação + Intent**.

## Como rodar

1. Abra a pasta do projeto no **Android Studio** e aguarde o *Gradle Sync* (precisa de internet na primeira vez).
2. Escolha um emulador/aparelho com **Android 12 (API 31) ou superior** e clique em **Run ▶**.
3. Para testar o lembrete no Android 13+, aceite a permissão de notificações quando for pedida.

Não há chaves de API nem `.env`: os dados são simulados (mock) em memória e voltam ao estado inicial
quando o app é fechado.

## Telas

### 1. Minhas Plantas (`MinhasPlantasActivity`)
Duas abas (`TabLayout` + `ViewPager2`, cada aba é um `Fragment`):
- **Minhas plantas** — resumo de quantas plantas estão *Saudáveis* (nada atrasado), em *Atenção*
  (rega **ou** adubação atrasada) ou *Críticas* (rega **e** adubação atrasadas) e a lista com status e local.
- **Locais** — as mesmas plantas agrupadas por local.
- Tocar numa planta abre os detalhes (Intent explícita com o id da planta).
- O botão **+** ainda não foi implementado e avisa isso ao usuário.

### 2. Detalhes da planta (`DetalhesPlanta`)
Cabeçalho com foto, nome, nome científico e tags, e duas abas:
- **Visão geral** — contagens regressivas em tempo real para a próxima **rega** e a próxima **adubação**.
  **Concluído** reinicia a contagem para o intervalo completo. O **sino** liga/desliga o lembrete (notificação).
  Abaixo, o botão **Adicionar / Remover** a planta da coleção (ao adicionar, escolhe-se o local).
- **Sobre a planta** — descrição, detalhes e **plantas similares**; tocar numa similar abre os detalhes
  dela, onde dá para adicioná-la às suas plantas.

## Arquitetura (resumo)

| Arquivo | Papel |
|---|---|
| `Planta.kt` | Modelos imutáveis (`Planta`, `Cuidado`, `DetalhesPlantaInfo`) e regras (status, contagem, adicionar/remover) |
| `PlantasData.kt` | Dados simulados: catálogo de plantas; as que têm `local` formam a coleção |
| `Lembretes.kt` / `LembreteReceiver.kt` | Notificações de rega/adubação (AlarmManager + BroadcastReceiver) |
| `PlantasAdapter.kt` | `ListAdapter` + `DiffUtil` da lista (itens de planta e cabeçalhos de local) |
| `*Fragment.kt`, `*PagerAdapter.kt` | Abas das duas telas |
| `Insets.kt`, `UiExtensions.kt` | Edge-to-edge, formatação de tempo, imagem/placeholder |

- **ViewBinding** em todo o projeto (sem `findViewById`); nos Fragments a referência é zerada em `onDestroyView`.
- Modelos **imutáveis**: qualquer mudança usa `copy()` e grava a nova versão em `PlantasData`.
- **Opcionais**: `local` (null = fora da coleção), `imagem` (null = placeholder), `ultimoRegistro` (null = nunca feito),
  campos de `DetalhesPlantaInfo`.
- Componentes XML reutilizáveis: `card_cuidado`, `item_contador`, `chip_tag`, `item_detalhe`, `item_planta_similar`.

## Bibliotecas externas

- **AndroidX AppCompat / Activity KTX / Core KTX** — Activities, edge-to-edge, extensões Kotlin e notificações.
- **Material Components** — `TabLayout`, `ShapeableImageView`, `ChipGroup`, `LinearProgressIndicator`,
  `MaterialButton`, diálogos e o tema Material 3. Traz junto **Fragment**, **ViewPager2**, **RecyclerView** e **CoordinatorLayout**.
- **ConstraintLayout** — dependência do template, não usada nos layouts atuais.
- **JUnit** — testes unitários (`PlantaTest`): `./gradlew testDebugUnitTest`.

## Limitações conhecidas

- Os dados não são salvos (ficam em memória). A persistência local fica para a etapa 2.
- Os alarmes de lembrete são inexatos (o Android pode atrasar um pouco) e não sobrevivem a reinício do aparelho.
- Plantas só do catálogo (Jibóia Branca, Renda Portuguesa, Avenca) usam um placeholder no lugar da foto.
