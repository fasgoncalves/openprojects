# Certificado do código · Monitora 1.0.5

Gerado pelo VoltaireAI 1.9.1 em 2026-12-21 03:14 UTC.

| | |
|---|---|
| Pacote | `pt.softelabs.monitora` |
| Linguagem | Kotlin |
| Design | Material 2 |
| Modelo | qwen3.8:27b-q4_K_M |
| Ficheiros do modelo | 23 (96 667 caracteres) |
| Internet | sim |

## Pedidos e versões

- **v1** · 2026-12-20 21:14 UTC: Não é possível implementar o pedido tal como especificado. O pedido exige Jetpack Compose, Material Design 3, uma biblioteca SSH (JSch/SSHJ), Android Keystore/AES-GCM, WorkManager e um pacote diferente (pt.softelabs.voltairepulse), mas o ambiente de execução fixo desta sessão impõe: Kotlin + View Sy
- **v2** · 2026-12-21 02:28 UTC: Voltaire Pulse implementado com Views + Material Design 2 (substituição de Compose/M3), pacote pt.softelabs.monitora e JSch para SSH. Inclui: gestão de servidores (adicionar/editar/eliminar/duplicar/testar), credenciais cifradas com AES-GCM + Android Keystore, fingerprints SSH com confirmação e bloq
- **v3** · 2026-12-21 02:41 UTC: Correção automática do build (1): Corrigi o erro de compilação do XML: a linha 67 usava o prefixo app: sem declarar o namespace app no elemento raiz. Adicionei xmlns:app ao ScrollView (mínima alteração).
- **v4** · 2026-12-21 02:58 UTC: Correção automática do build (2): Corrigi o erro de compilação do XML em fragment_detail.xml: a raiz ScrollView não declarava o namespace app, pelo que os atributos app:cardCornerRadius e app:cardElevation falhavam. Adicionei xmlns:app à raiz (mínima alteração, sem tocar em outros ficheiros).
- **v5** · 2026-12-21 03:14 UTC: Correção automática do build (3): Corrigi o erro de compilação do XML: o atributo app:cardCornerRadius e app:cardElevation usavam o namespace app sem o declarar na raiz do fragment_settings.xml. Adicionei xmlns:app ao ScrollView (mínima alteração, sem tocar em outros ficheiros).

## Arquitetura

**Atividades**

- `java/pt/softelabs/monitora/MainActivity.kt` · 62 linhas · MainActivity

**Fragmentos**

- `java/pt/softelabs/monitora/DashboardFragment.kt` · 165 linhas · DashboardFragment, ServerCardAdapter, VH
- `java/pt/softelabs/monitora/DetailFragment.kt` · 148 linhas · DetailFragment, DiskAdapter, VH, SvcAdapter
- `java/pt/softelabs/monitora/ServersFragment.kt` · 183 linhas · ServersFragment, ServerListAdapter, VH
- `java/pt/softelabs/monitora/SettingsFragment.kt` · 70 linhas · SettingsFragment

**ViewModels**

- `java/pt/softelabs/monitora/MonitorViewModel.kt` · 273 linhas · MonitorViewModel

**Lógica e utilitários**

- `java/pt/softelabs/monitora/MetricsParser.kt` · 101 linhas · MetricsParser
- `java/pt/softelabs/monitora/Models.kt` · 60 linhas · ServerConfig, Metrics, DiskInfo, SvcState, AlertLimits
- `java/pt/softelabs/monitora/Security.kt` · 56 linhas · Security
- `java/pt/softelabs/monitora/SshClient.kt` · 89 linhas · SshClient, Result
- `java/pt/softelabs/monitora/Storage.kt` · 92 linhas · Storage

**Ecrãs (layouts)**

- `res/layout/activity_main.xml` · 27 linhas
- `res/layout/dialog_server_edit.xml` · 146 linhas
- `res/layout/fragment_dashboard.xml` · 94 linhas
- `res/layout/fragment_detail.xml` · 103 linhas
- `res/layout/fragment_servers.xml` · 20 linhas
- `res/layout/fragment_settings.xml` · 86 linhas
- `res/layout/item_disk.xml` · 21 linhas
- `res/layout/item_server_card.xml` · 101 linhas
- `res/layout/item_service.xml` · 29 linhas

**Recursos**

- `res/menu/bottom_nav_menu.xml` · 6 linhas
- `res/values/colors.xml` · 9 linhas
- `res/values/strings.xml` · 89 linhas

Bibliotecas detetadas no código: `core-ktx`, `appcompat`, `material`, `recyclerview`, `constraintlayout`, `fragment-ktx`, `lifecycle-runtime-ktx`, `lifecycle-viewmodel-ktx`, `lifecycle-livedata-ktx`, `activity-ktx`, `kotlinx-coroutines-android`, `jsch`.

## Verificações estáticas (antes do Gradle)

- ✓ Delimitadores equilibrados em todos os ficheiros (nenhum ficheiro cortado).
- ✓ Todos os tipos usados estão declarados no projeto ou importados.
- ✓ Regras do Room: entidades com @Entity e @PrimaryKey, tabelas e colunas das queries existentes.
- ✓ Nenhuma correção automática foi necessária na exportação.

## Compilação e lint no servidor

Ainda não verificado. No servidor de build, corre `bash verificar.sh`: confirma a integridade, compila (`assembleDebug`), corre o lint e os testes unitários e escreve o resultado em `verificacao.txt`. Na VoltaireAI, ⋮ → Compilar no servidor faz isto sozinho.

## Integridade

Somas SHA-256 de todos os ficheiros em `.voltaire/sha256.txt` (confirma com `sha256sum -c .voltaire/sha256.txt`).

Impressão digital do projeto: `adb196822e61f410a4eb446470a5f62b5cf47e0c9976e0ba65da49844c179d2f`

| Ficheiro do modelo | SHA-256 |
|---|---|
| `java/pt/softelabs/monitora/DashboardFragment.kt` | `9c7c22ec61a844ed…` |
| `java/pt/softelabs/monitora/DetailFragment.kt` | `5b522e2e0e2cfc37…` |
| `java/pt/softelabs/monitora/MainActivity.kt` | `036f855f6a365a5c…` |
| `java/pt/softelabs/monitora/MetricsParser.kt` | `7b8c4f6d1b117644…` |
| `java/pt/softelabs/monitora/Models.kt` | `6d2d1b68e2b6c326…` |
| `java/pt/softelabs/monitora/MonitorViewModel.kt` | `72709eb5788bba5c…` |
| `java/pt/softelabs/monitora/Security.kt` | `cff12b93b061e224…` |
| `java/pt/softelabs/monitora/ServersFragment.kt` | `1be4fccbac9e7ec0…` |
| `java/pt/softelabs/monitora/SettingsFragment.kt` | `950674ae9c204caa…` |
| `java/pt/softelabs/monitora/SshClient.kt` | `55c0aead2df353c4…` |
| `java/pt/softelabs/monitora/Storage.kt` | `3d50d74b241cf962…` |
| `res/layout/activity_main.xml` | `bb9f363d4d123e35…` |
| `res/layout/dialog_server_edit.xml` | `e4e5f13f6a586bbc…` |
| `res/layout/fragment_dashboard.xml` | `aa418599e965e542…` |
| `res/layout/fragment_detail.xml` | `9ee7f8b6440a0688…` |
| `res/layout/fragment_servers.xml` | `a378d7620ac06871…` |
| `res/layout/fragment_settings.xml` | `561569fc023162d8…` |
| `res/layout/item_disk.xml` | `25f0dae832c568dd…` |
| `res/layout/item_server_card.xml` | `4d912b15c8c8c7bc…` |
| `res/layout/item_service.xml` | `f93eb974b22059b1…` |
| `res/menu/bottom_nav_menu.xml` | `0db1004c8b1b9510…` |
| `res/values/colors.xml` | `26745956ff3bc4cd…` |
| `res/values/strings.xml` | `c759a904ccfbd9d3…` |
