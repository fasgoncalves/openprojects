# Certificado do código · Medicacao 1.0.4

Gerado pelo VoltaireAI 1.14.0 em 2026-12-21 22:43 UTC.

| | |
|---|---|
| Pacote | `pt.softelabs.medicacao` |
| Linguagem | Kotlin |
| Design | Material You |
| Modelo | glm-5.3 |
| Ficheiros do modelo | 20 (74 535 caracteres) |
| Internet | sim |

## Pedidos e versões

- **v1** · 2026-12-21 21:53 UTC: App de medicação offline-first em Views + Material 3 (sem Compose). Inclui: ecrã Hoje com progresso e ações Tomei/Adiar, lista de medicamentos (ativos/arquivados) com swipe-to-delete, formulário com horários (hora + dias), histórico com filtros, definições (notificações, tema, exportar CSV). Notific
- **v2** · 2026-12-21 22:42 UTC: Corrigi os erros de compilação em Fragments.kt: as chamadas às funções suspend (marcarToma, adiarToma, setAtivo) passam a correr dentro de lifecycleScope.launch, e o acesso ao item arrastado no MedsFragment usa adapter.currentList[position] em vez do método protegido getItem. Nenhum comportamento fo
- **v3** · 2026-12-21 22:42 UTC: Correção automática da app (1): Fragments.kt: 'adapter' era local de outra função → passou a propriedade da classe
- **v4** · 2026-12-21 22:43 UTC: Correção automática do build (2): Corrigi os erros de compilação com alterações mínimas: em Fragments.kt o sortedByDescending recebe agora um valor não nulo (evita a inferência falhada); em MainActivity.kt o filtro de tomas passa a usar nomeMedicamento (Toma não tem medId), as chamadas suspend (marc

## Arquitetura

**Atividades**

- `java/pt/softelabs/medicacao/MainActivity.kt` · 271 linhas · MainActivity

**Fragmentos**

- `java/pt/softelabs/medicacao/Fragments.kt` · 191 linhas · HojeFragment, MedsFragment, HistFragment, DefFragment

**ViewModels**

- `java/pt/softelabs/medicacao/ViewModel.kt` · 129 linhas · AppViewModel

**Listas (adapters)**

- `java/pt/softelabs/medicacao/Adapters.kt` · 118 linhas · HojeAdapter, VH, MedAdapter, HistAdapter

**Dados (Room)**

- `java/pt/softelabs/medicacao/Database.kt` · 76 linhas · MedicamentoDao, TomaDao, AppDatabase
- `java/pt/softelabs/medicacao/Models.kt` · 58 linhas · Medicamento, Horario, Toma, Converters, EstadoToma

**Tarefas e alertas**

- `java/pt/softelabs/medicacao/Notifications.kt` · 94 linhas · NotifWorker

**Ecrãs (layouts)**

- `res/layout/activity_main.xml` · 48 linhas
- `res/layout/dialog_medicamento.xml` · 88 linhas
- `res/layout/fragment_definicoes.xml` · 126 linhas
- `res/layout/fragment_historico.xml` · 64 linhas
- `res/layout/fragment_hoje.xml` · 49 linhas
- `res/layout/fragment_medicamentos.xml` · 39 linhas
- `res/layout/item_historico.xml` · 61 linhas
- `res/layout/item_hoje.xml` · 85 linhas
- `res/layout/item_horario.xml` · 130 linhas
- `res/layout/item_medicamento.xml` · 58 linhas

**Recursos**

- `res/values/colors.xml` · 8 linhas
- `res/values/strings.xml` · 66 linhas
- `res/values/themes.xml` · 17 linhas

Bibliotecas detetadas no código: `core-ktx`, `appcompat`, `material`, `recyclerview`, `constraintlayout`, `activity-ktx`, `fragment-ktx`, `lifecycle-runtime-ktx`, `lifecycle-viewmodel-ktx`, `lifecycle-livedata-ktx`, `kotlinx-coroutines-android`, `work-runtime-ktx`, `room-runtime`, `room-ktx` (Room com KSP).

## Verificações estáticas (antes do Gradle)

- ✓ Delimitadores equilibrados em todos os ficheiros (nenhum ficheiro cortado).
- ✓ Todos os tipos usados estão declarados no projeto ou importados.
- ✓ Regras do Room: entidades com @Entity e @PrimaryKey, tabelas e colunas das queries existentes.
- Correções automáticas aplicadas na exportação (estilos, atributos de tema, recursos duplicados, Room…): `item_hoje.xml`, `item_medicamento.xml`, `dialog_medicamento.xml`, `item_horario.xml`, `Models.kt`, `Fragments.kt`, `MainActivity.kt`.

## Compilação e lint no servidor

Ainda não verificado. No servidor de build, corre `bash verificar.sh`: confirma a integridade, compila (`assembleDebug`), corre o lint e os testes unitários e escreve o resultado em `verificacao.txt`. Na VoltaireAI, ⋮ → Compilar no servidor faz isto sozinho.

## Integridade

Somas SHA-256 de todos os ficheiros em `.voltaire/sha256.txt` (confirma com `sha256sum -c .voltaire/sha256.txt`).

Impressão digital do projeto: `88384f881aef6b9fd117d424e62fa1fcc06a043fb272a83e908c78cca088df8c`

| Ficheiro do modelo | SHA-256 |
|---|---|
| `java/pt/softelabs/medicacao/Adapters.kt` | `4a4418cbc7b8b9c6…` |
| `java/pt/softelabs/medicacao/Database.kt` | `cc56aa9710cab1ea…` |
| `java/pt/softelabs/medicacao/Fragments.kt` | `ff96568ae4685918…` |
| `java/pt/softelabs/medicacao/MainActivity.kt` | `b175f0f71e15e656…` |
| `java/pt/softelabs/medicacao/Models.kt` | `c752f552c37aeb96…` |
| `java/pt/softelabs/medicacao/Notifications.kt` | `e2ad9f65da3367a9…` |
| `java/pt/softelabs/medicacao/ViewModel.kt` | `cc61a3b6d141be2b…` |
| `res/layout/activity_main.xml` | `49af4f0f908dc52f…` |
| `res/layout/dialog_medicamento.xml` | `b47743b6681132bf…` |
| `res/layout/fragment_definicoes.xml` | `d2ab1e656768ba78…` |
| `res/layout/fragment_historico.xml` | `63cdd95878de21cf…` |
| `res/layout/fragment_hoje.xml` | `c7f6468090bcecf0…` |
| `res/layout/fragment_medicamentos.xml` | `4f8e71eea26ad781…` |
| `res/layout/item_historico.xml` | `2870f57676c673d5…` |
| `res/layout/item_hoje.xml` | `fa7602d88502359c…` |
| `res/layout/item_horario.xml` | `a1fe2a3bfd6a52b5…` |
| `res/layout/item_medicamento.xml` | `b906407c8e5b8fa6…` |
| `res/values/colors.xml` | `b214ae351539501f…` |
| `res/values/strings.xml` | `319ba22fc319c6e7…` |
| `res/values/themes.xml` | `827af686c74f119a…` |
