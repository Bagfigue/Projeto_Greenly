# Greenly 🌱

Aplicativo Android para descobrir espécies de plantas e organizar uma coleção pessoal. O Greenly consulta a API Perenual para apresentar nome popular e científico, imagem, descrição, origem, família, luminosidade e informações de rega. É possível pesquisar espécies, abrir seus detalhes e adicioná-las à coleção local.

## Tecnologias e arquitetura

- Kotlin e Jetpack Compose: todas as telas são Compose, em uma única `MainActivity`, sem layouts XML.
- Navigation 3: navegação entre coleção, pesquisa e detalhes.
- ViewModel + StateFlow: gerenciamento do estado da interface.
- Coroutines (`viewModelScope`): operações assíncronas.
- Repository + Retrofit + OkHttp: acesso à Perenual.
- kotlinx.serialization: desserialização das respostas da API e serialização do modelo de planta.
- Coil: carregamento de imagens remotas.

## Pré-requisitos

- Android Studio compatível com Android Gradle Plugin 9.4.1 e Gradle Wrapper do projeto.
- JDK 17 ou superior.
- Android SDK Platform 37 instalado (compileSdk 37 e targetSdk 37).
- Conexão com a internet.
- Chave de API da Perenual: https://perenual.com/

## Configuração da API Perenual

1. Crie uma conta em https://perenual.com/ e acesse o painel da API para obter sua chave.
2. Na raiz do projeto (mesma pasta do `settings.gradle.kts`), copie o arquivo `secrets.properties.example` e renomeie a cópia para `secrets.properties`.
3. Abra `secrets.properties` e substitua `SUA_CHAVE_AQUI` pela chave obtida no painel da Perenual:

   ```properties
   PERENUAL_API_KEY=SUA_CHAVE_AQUI
   ```

4. O arquivo `secrets.properties` está listado no `.gitignore` e não deve ser enviado ao GitHub. O modelo `secrets.properties.example` pode permanecer versionado porque contém apenas o marcador, sem uma credencial real. Compartilhe a chave com o professor separadamente, conforme as instruções da disciplina.
5. Sincronize o Gradle e execute o aplicativo.

O app utiliza `GET /api/v2/species-list` para pesquisar espécies e `GET /api/v2/species/details/{id}` para consultar os detalhes. A chave é enviada no parâmetro `key` de cada requisição. As respostas são convertidas em modelos Kotlin por kotlinx.serialization. O aplicativo não registra a chave, URLs completas, parâmetros de autenticação, respostas integrais nem exceções de rede em logs.

**Segurança:** a chave fica fora do controle de versão, mas uma chave incluída em um aplicativo cliente pode ser extraída do APK. Em um produto publicado, o ideal é intermediar as chamadas por um backend próprio e aplicar controles de uso.

## Como compilar e executar

1. Clone o repositório e abra a pasta `Projeto_Greenly` no Android Studio.
2. Copie `secrets.properties.example` para `secrets.properties` e configure `PERENUAL_API_KEY` com sua chave real.
3. Aguarde o Gradle Sync.
4. Selecione um emulador ou dispositivo Android com API 26 ou superior.
5. Execute a configuração `app` pelo botão **Run**.

Pelo terminal, compile com:

```bash
./gradlew assembleDebug
```

No Windows:

```bat
gradlew.bat assembleDebug
```

## Fluxo do aplicativo

1. **Minha coleção:** apresenta as plantas adicionadas e permite iniciar uma pesquisa.
2. **Explorar plantas:** pesquisa o catálogo remoto da Perenual e apresenta estados de carregamento, erro, sucesso e resultado vazio.
3. **Detalhes:** consulta os dados completos de uma espécie e permite adicioná-la ou removê-la da coleção.

A coleção é mantida em memória durante a execução e volta a ficar vazia quando o processo do aplicativo é encerrado. A integração depende de conexão com a internet, chave válida e limites de uso da conta Perenual.

## Segurança

- Nunca versione `secrets.properties`, chaves ou senhas.
- Não coloque credenciais em arquivos Kotlin, no Manifest ou no README.
- Não registre a chave, URLs completas das requisições ou objetos de erro que possam conter parâmetros sensíveis.
- Se uma credencial for publicada por engano, revogue-a no painel do provedor e gere outra.
