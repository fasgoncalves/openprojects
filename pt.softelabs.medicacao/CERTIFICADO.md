# Certificado do código · Medicacao 1.0.8

Gerado pelo VoltaireAI 1.14.1 em 2026-12-21 23:04 UTC.

| | |
|---|---|
| Pacote | `pt.softelabs.medicacao` |
| Linguagem | Kotlin |
| Design | Material You |
| Modelo | glm-5.3 |
| Ficheiros do modelo | 25 (69 871 caracteres) |
| Internet | sim |

## Pedidos e versões

- **v1** · 2026-12-21 21:53 UTC: App de medicação offline-first em Views + Material 3 (sem Compose). Inclui: ecrã Hoje com progresso e ações Tomei/Adiar, lista de medicamentos (ativos/arquivados) com swipe-to-delete, formulário com horários (hora + dias), histórico com filtros, definições (notificações, tema, exportar CSV). Notific
- **v2** · 2026-12-21 22:42 UTC: Corrigi os erros de compilação em Fragments.kt: as chamadas às funções suspend (marcarToma, adiarToma, setAtivo) passam a correr dentro de lifecycleScope.launch, e o acesso ao item arrastado no MedsFragment usa adapter.currentList[position] em vez do método protegido getItem. Nenhum comportamento fo
- **v3** · 2026-12-21 22:42 UTC: Correção automática da app (1): Fragments.kt: 'adapter' era local de outra função → passou a propriedade da classe
- **v4** · 2026-12-21 22:43 UTC: Correção automática do build (2): Corrigi os erros de compilação com alterações mínimas: em Fragments.kt o sortedByDescending recebe agora um valor não nulo (evita a inferência falhada); em MainActivity.kt o filtro de tomas passa a usar nomeMedicamento (Toma não tem medId), as chamadas suspend (marc
- **v5** · 2026-12-21 22:43 UTC: Correção automática do build (3): Corrigi os erros de compilação: no histórico, a ordenação misturava tipos não comparáveis ( resolvido convertendo a chave de ordenação para String ) e, no diálogo do medicamento, o construtor de Horario exigia os parâmetros nome e um Long, passando agora os argument
- **v6** · 2026-12-21 22:44 UTC: Correção automática do build (4): Corrigidos os erros de compilação em MainActivity.kt: o construtor de Horario não tem parâmetro 'nome' (removido) e Medicamento recebe o id (Long) como primeiro parâmetro, pelo que passámos a usar o parâmetro nomeado 'nome = nome'.
- **v7** · 2026-12-21 23:02 UTC: Implementei a app como um arquivo pessoal de notas conversacional (RAG on-device) dentro do pacote e tema fixos: captura rápida de notas num toque (FAB), segmentação automática em chunks (~512 caracteres com overlap), indexação semântica local com embeddings de hashing normalizados + similaridade de
- **v8** · 2026-12-21 23:03 UTC: Correção automática do build (1): Corrigi os erros de compilação: a referência 'activityViewModels' não era resolvida porque faltava o import do delegado do Fragment KTX. Adicionei 'androidx.fragment.app.activityViewModels' em ambos os ficheiros e passei a usá-lo por import em vez da referência qual

## Arquitetura

**Atividades**

- `java/pt/softelabs/medicacao/MainActivity.kt` · 131 linhas · MainActivity

**Fragmentos**

- `java/pt/softelabs/medicacao/Fragments.kt` · 138 linhas · NotasFragment, PerguntarFragment, DefFragment
- `java/pt/softelabs/medicacao/GravarFragment.kt` · 126 linhas · GravarFragment
- `java/pt/softelabs/medicacao/PerguntaRagFragment.kt` · 82 linhas · PerguntaRagFragment

**ViewModels**

- `java/pt/softelabs/medicacao/ViewModel.kt` · 124 linhas · AppViewModel

**Listas (adapters)**

- `java/pt/softelabs/medicacao/Adapters.kt` · 68 linhas · DataFmt, NotaAdapter, VH, ResultadoAdapter
- `java/pt/softelabs/medicacao/Rag.kt` · 47 linhas · Resposta, RagAdapter, Diff, VH

**Dados (Room)**

- `java/pt/softelabs/medicacao/Database.kt` · 65 linhas · NotaDao, ChunkDao, AppDatabase
- `java/pt/softelabs/medicacao/Models.kt` · 27 linhas · Nota, Chunk, Resultado

**Lógica e utilitários**

- `java/pt/softelabs/medicacao/Audio.kt` · 140 linhas · Segmento, AudioRecorder, AudioPlayer
- `java/pt/softelabs/medicacao/Embedding.kt` · 51 linhas · Embedding

**Ecrãs (layouts)**

- `res/layout/activity_main.xml` · 48 linhas
- `res/layout/dialog_nota.xml` · 42 linhas
- `res/layout/fragment_definicoes.xml` · 127 linhas
- `res/layout/fragment_gravar.xml` · 76 linhas
- `res/layout/fragment_notas.xml` · 30 linhas
- `res/layout/fragment_pergunta_rag.xml` · 79 linhas
- `res/layout/fragment_perguntar.xml` · 59 linhas
- `res/layout/item_nota.xml` · 41 linhas
- `res/layout/item_resultado.xml` · 56 linhas
- `res/layout/item_resultado_rag.xml` · 42 linhas

**Recursos**

- `res/values/colors.xml` · 8 linhas
- `res/values/strings.xml` · 80 linhas
- `res/values/strings_audio.xml` · 18 linhas
- `res/values/themes.xml` · 17 linhas

Bibliotecas detetadas no código: `core-ktx`, `appcompat`, `material`, `recyclerview`, `constraintlayout`, `activity-ktx`, `fragment-ktx`, `lifecycle-runtime-ktx`, `lifecycle-viewmodel-ktx`, `lifecycle-livedata-ktx`, `kotlinx-coroutines-android`, `room-runtime`, `room-ktx` (Room com KSP).

## Verificações estáticas (antes do Gradle)

- ✓ Delimitadores equilibrados em todos os ficheiros (nenhum ficheiro cortado).
- ✓ Todos os tipos usados estão declarados no projeto ou importados.
- ✓ Regras do Room: entidades com @Entity e @PrimaryKey, tabelas e colunas das queries existentes.
- Correções automáticas aplicadas na exportação (estilos, atributos de tema, recursos duplicados, Room…): `fragment_pergunta_rag.xml`.

## Compilação e lint no servidor

```
Verificação de Medicacao 1.0.8 · 2026-12-21 23:04 UTC

[OK] Integridade: ficheiros iguais aos do certificado
[OK] Compilação: assembleDebug
[OK] Lint: 0 errors, 83 warnings
[INFO] Testes unitários: o projeto não tem testes
[INFO] APK debug SHA-256: 636a965feb8644a9c273356e39c8a547e9a30a5632dad8454f6ef61af62d2e71

RESULTADO: APROVADO
```

## Integridade

Somas SHA-256 de todos os ficheiros em `.voltaire/sha256.txt` (confirma com `sha256sum -c .voltaire/sha256.txt`).

Impressão digital do projeto: `95e8ebd0e689b6c8d0aec6c7bb08db3927476d4d77cb9d0d99ce05ededaeb45b`

| Ficheiro do modelo | SHA-256 |
|---|---|
| `java/pt/softelabs/medicacao/Adapters.kt` | `6e33542f7789cfcf…` |
| `java/pt/softelabs/medicacao/Audio.kt` | `84cc45b080fee109…` |
| `java/pt/softelabs/medicacao/Database.kt` | `18ea4c55a37e07bc…` |
| `java/pt/softelabs/medicacao/Embedding.kt` | `6e19b891f5834bb5…` |
| `java/pt/softelabs/medicacao/Fragments.kt` | `6c38dac3b667d6b9…` |
| `java/pt/softelabs/medicacao/GravarFragment.kt` | `640667181e021abe…` |
| `java/pt/softelabs/medicacao/MainActivity.kt` | `a6f1eb6f5431d146…` |
| `java/pt/softelabs/medicacao/Models.kt` | `734d63935db4df70…` |
| `java/pt/softelabs/medicacao/PerguntaRagFragment.kt` | `1ddee76cce829f7c…` |
| `java/pt/softelabs/medicacao/Rag.kt` | `13b3921994bfde24…` |
| `java/pt/softelabs/medicacao/ViewModel.kt` | `cdf353f2d5979554…` |
| `res/layout/activity_main.xml` | `836704f6d1b58771…` |
| `res/layout/dialog_nota.xml` | `f20113e68b7cfec8…` |
| `res/layout/fragment_definicoes.xml` | `514fb6fac5b2399e…` |
| `res/layout/fragment_gravar.xml` | `d5afb44f19c3195b…` |
| `res/layout/fragment_notas.xml` | `1152d491428323f7…` |
| `res/layout/fragment_pergunta_rag.xml` | `abb51bf0dd677302…` |
| `res/layout/fragment_perguntar.xml` | `3eb7776b9ebc7e84…` |
| `res/layout/item_nota.xml` | `c85f86af0b2a1542…` |
| `res/layout/item_resultado.xml` | `bd0d6e6ebb6cb3ce…` |
| `res/layout/item_resultado_rag.xml` | `20051a52d427a5d3…` |
| `res/values/colors.xml` | `b214ae351539501f…` |
| `res/values/strings.xml` | `27e7079a4ac200fb…` |
| `res/values/strings_audio.xml` | `313dad76422cf007…` |
| `res/values/themes.xml` | `827af686c74f119a…` |
