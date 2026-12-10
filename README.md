# Estante

A Estante é uma estante de livros pessoal que funciona offline. Você cadastra os livros que já leu, dá uma nota pra cada um e marca os que quer ler. Com base nas notas, o app sugere livros parecidos, sempre dizendo a porcentagem de compatibilidade e o motivo da sugestão ("porque você gostou de livros de Fantasia", por exemplo). Não usa internet nem nenhuma API de recomendação: o catálogo de onde saem as sugestões vem embutido no próprio app.

Este é o trabalho final da disciplina, todo em Jetpack Compose (a entrega parcial, em XML, era a versão só com as telas de lista e detalhe).

## As telas

A **Minha Estante** é a tela inicial. Mostra os livros cadastrados em duas abas, Lidos e Quero Ler, e tem um botão pra cadastrar um livro novo e outro pra ver as recomendações. Quando a estante está vazia, ela explica o que fazer em vez de mostrar uma lista em branco.

O **Detalhe do livro** mostra capa, autor, gênero, ano, páginas, status e nota. Daqui dá pra editar o livro, removê-lo (com confirmação) ou buscar livros parecidos com aquele.

O **Cadastro** serve tanto pra cadastrar quanto pra editar. Título, autor, gênero e ano são obrigatórios, páginas é opcional e a nota (de 1 a 5 estrelas) só aparece, e só é exigida, quando o livro está como Lido. Cada campo com problema mostra a própria mensagem de erro, que some assim que a pessoa corrige.

As **Recomendações** listam livros do catálogo que ainda não estão na estante, do mais compatível pro menos. Vindo da Minha Estante, a base é o gosto geral (livros lidos com 4 ou 5 estrelas); vindo do Detalhe, a base é aquele livro. Cada sugestão tem um botão "Quero ler" que já coloca o livro na estante.

## Rodando o projeto

Pré-requisitos:

- **Android Studio Quail 2 (2026.1.2) ou mais novo.** O projeto usa o Android Gradle Plugin 9.3.2, e as versões anteriores do Android Studio não suportam essa versão do plugin. É por isso que o projeto não abre direito num Android Studio antigo.
- **JDK 17.** O JDK que já vem dentro do Android Studio serve, não precisa instalar nada à parte.
- **Android SDK Platform 37** instalado (o `compileSdk` do projeto é 37). Se faltar, o Android Studio oferece baixar na hora da sincronização.
- **Internet na primeira sincronização**, pro Gradle baixar o próprio Gradle (o wrapper do projeto usa a versão 9.5.0) e as dependências.
- Um **emulador ou aparelho com Android 13 (API 33) ou mais novo**, que é o `minSdk` do projeto.

Passo a passo:

1. Abra o Android Studio e escolha *Open*, apontando pra pasta do projeto (a que tem o `settings.gradle.kts`).
2. Espere a sincronização do Gradle terminar. Na primeira vez demora um pouco.
3. Escolha um emulador ou conecte um aparelho e clique em *Run*.

Não precisa de chave de API, `secrets.properties` nem nenhuma configuração local. O app também não escreve nada no Logcat.

Pra rodar os testes unitários: `./gradlew :app:testDebugUnitTest` (ou clique com o botão direito na pasta `app/src/test` e escolha *Run Tests*).

## Bibliotecas

- **Jetpack Compose** (com o Material 3): toda a interface. Não existe nenhum layout XML; o único XML de interface é o tema da janela, que só define o fundo creme que aparece antes do Compose desenhar a primeira tela.
- **Navigation 3** (`navigation3-runtime` e `navigation3-ui`): a navegação entre as telas, dentro de uma única Activity. Cada tela é uma rota, e entre as telas só viaja o id do livro.
- **Lifecycle ViewModel e Lifecycle Runtime Compose**: o `ViewModel` guarda o estado de cada tela e o `collectAsStateWithLifecycle` faz a tela acompanhar esse estado respeitando o ciclo de vida. O `lifecycle-viewmodel-navigation3` liga os dois, dando um ViewModel próprio pra cada tela da pilha de navegação.
- **kotlinx.serialization (JSON)**: lê o catálogo de livros (`assets/livros_seed.json`) e lê/grava a estante do usuário no aparelho (`estante.json`). Também é o que permite salvar a pilha de navegação, por exemplo quando o sistema recria o app.
- **Material Components** (a biblioteca de Views): só entra porque o tema da janela herda dela.
- **Figtree** e **Newsreader**, duas fontes do Google Fonts, embutidas em `res/font/`.

## Como o código está organizado

O código fica em `com.jamilealves.estanteparcial`, dividido por responsabilidade:

- `domain` tem os modelos do app (`LivroEstante`, `LivroCatalogo`, `Genero`, `StatusLeitura`), o algoritmo de recomendação e a validação do formulário. Aqui é só Kotlin puro, sem nada de Android, e por isso é a parte que tem testes unitários.
- `data` tem os repositórios, os DTOs (o formato dos arquivos JSON) e os mapeadores que convertem DTO em modelo do domain. Os DTOs ficam separados de propósito: se o formato do arquivo mudar, só essa camada muda.
- `ui` tem uma pasta por tela, cada uma com a tela em Compose e o seu `ViewModel`, mais os componentes reutilizáveis e o tema.
- `navigation` tem as rotas e o `NavDisplay`.

O fluxo de dados é de mão única. O `ViewModel` expõe um estado (`StateFlow`) com uma classe selada: Carregando, Erro, Vazio e Conteúdo, cada um com uma aparência diferente na tela. A tela só desenha esse estado e avisa o `ViewModel` quando o usuário faz algo. Como o estado mora no `ViewModel`, ele sobrevive à rotação da tela.

Os repositórios usam coroutines: o arquivo de catálogo e o da estante são lidos e gravados em `Dispatchers.IO`, e a conta de similaridade das recomendações roda em `Dispatchers.Default`, tudo dentro do `viewModelScope`, então é cancelado sozinho quando a tela sai da pilha.

A estante é salva em `estante.json`, no armazenamento interno do app, e o repositório a expõe como um fluxo. Por isso, quando um livro é cadastrado, editado ou removido, todas as telas que estão observando se atualizam sozinhas, e os livros continuam lá depois de fechar e abrir o app. Na primeira vez que o app abre, a estante já vem com oito livros de exemplo (cinco lidos e três para ler), para que as recomendações apareçam de cara; depois disso, tudo fica salvo em `estante.json`.

## Como as recomendações funcionam

Cada livro vira um vetor com três características: gênero (o de maior peso), autor e época. A época é dividida em faixas (antes de 1500, 1500 a 1799, 1800 a 1899, 1900 a 1949, 1950 a 1989 e de 1990 em diante), e a faixa vizinha também ganha um pouco de peso, pra que um livro de 1899 e um de 1900 não pareçam de mundos diferentes. Usar faixas também faz livros muito antigos, com ano negativo (como *A República*, de 375 a.C.), funcionarem sem problema.

O perfil do usuário é a soma dos vetores dos livros que ele leu e avaliou com 4 ou 5 estrelas, ponderada pela nota. Cada livro do catálogo é comparado com esse perfil pela similaridade de cosseno, e o resultado vira a porcentagem de compatibilidade. Livros que já estão na estante não aparecem nas sugestões.

## O catálogo de livros

O catálogo fica em `app/src/main/assets/livros_seed.json` e tem 160 livros (10 de cada um dos 16 gêneros). Cada item tem `id`, `titulo`, `autor`, `genero`, `decada` (o ano de publicação, negativo pra obras antes de Cristo) e `paginas`. O app aceita qualquer arquivo nesse mesmo formato, então dá pra trocar por um catálogo maior sem mexer no código, desde que os gêneros sejam um dos 16 já usados. Livros com gênero desconhecido são ignorados.
