# Certificado do código · Monitora 1.0.9

Gerado pelo VoltaireAI 1.11.0 em 2026-12-21 13:46 UTC.

| | |
|---|---|
| Pacote | `pt.softelabs.monitora` |
| Linguagem | Kotlin |
| Design | Material 2 |
| Modelo | qwen3.8:27b-q4_K_M |
| Ficheiros do modelo | 23 (96 674 caracteres) |
| Internet | sim |

## Pedidos e versões

- **v1** · 2026-12-20 21:14 UTC: Não é possível implementar o pedido tal como especificado. O pedido exige Jetpack Compose, Material Design 3, uma biblioteca SSH (JSch/SSHJ), Android Keystore/AES-GCM, WorkManager e um pacote diferente (pt.softelabs.voltairepulse), mas o ambiente de execução fixo desta sessão impõe: Kotlin + View Sy
- **v2** · 2026-12-21 02:28 UTC: Voltaire Pulse implementado com Views + Material Design 2 (substituição de Compose/M3), pacote pt.softelabs.monitora e JSch para SSH. Inclui: gestão de servidores (adicionar/editar/eliminar/duplicar/testar), credenciais cifradas com AES-GCM + Android Keystore, fingerprints SSH com confirmação e bloq
- **v3** · 2026-12-21 02:41 UTC: Correção automática do build (1): Corrigi o erro de compilação do XML: a linha 67 usava o prefixo app: sem declarar o namespace app no elemento raiz. Adicionei xmlns:app ao ScrollView (mínima alteração).
- **v4** · 2026-12-21 02:58 UTC: Correção automática do build (2): Corrigi o erro de compilação do XML em fragment_detail.xml: a raiz ScrollView não declarava o namespace app, pelo que os atributos app:cardCornerRadius e app:cardElevation falhavam. Adicionei xmlns:app à raiz (mínima alteração, sem tocar em outros ficheiros).
- **v5** · 2026-12-21 03:14 UTC: Correção automática do build (3): Corrigi o erro de compilação do XML: o atributo app:cardCornerRadius e app:cardElevation usavam o namespace app sem o declarar na raiz do fragment_settings.xml. Adicionei xmlns:app ao ScrollView (mínima alteração, sem tocar em outros ficheiros).
- **v6** · 2026-12-21 11:12 UTC: Correção automática do build (1): 60 erro(s)
- **v7** · 2026-12-21 11:49 UTC: Correção automática do build (1): 52 erro(s)
- **v8** · 2026-12-21 12:47 UTC: Correção automática do build (1): Corrigidos os erros de compilação: escape inválido em MetricsParser, withPermit suspenso em MonitorViewModel, tipos de argumentos em ssh.execute e setKeySizes em Security.
- **v9** · 2026-12-21 13:20 UTC: Correção automática do build (2): 41 erro(s)

## Arquitetura

**Atividades**

- `java/pt/softelabs/monitora/MainActivity.kt` · 62 linhas · MainActivity

**Fragmentos**

- `java/pt/softelabs/monitora/DashboardFragment.kt` · 167 linhas · DashboardFragment, ServerCardAdapter, VH
- `java/pt/softelabs/monitora/DetailFragment.kt` · 150 linhas · DetailFragment, DiskAdapter, VH, SvcAdapter
- `java/pt/softelabs/monitora/ServersFragment.kt` · 184 linhas · ServersFragment, ServerListAdapter, VH
- `java/pt/softelabs/monitora/SettingsFragment.kt` · 70 linhas · SettingsFragment

**ViewModels**

- `java/pt/softelabs/monitora/MonitorViewModel.kt` · 280 linhas · MonitorViewModel

**Lógica e utilitários**

- `java/pt/softelabs/monitora/MetricsParser.kt` · 101 linhas · MetricsParser
- `java/pt/softelabs/monitora/Models.kt` · 60 linhas · ServerConfig, Metrics, DiskInfo, SvcState, AlertLimits
- `java/pt/softelabs/monitora/Security.kt` · 54 linhas · Security
- `java/pt/softelabs/monitora/SshClient.kt` · 75 linhas · SshClient, Result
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

Bibliotecas detetadas no código: `core-ktx`, `appcompat`, `material`, `recyclerview`, `constraintlayout`, `activity-ktx`, `fragment-ktx`, `lifecycle-runtime-ktx`, `lifecycle-viewmodel-ktx`, `lifecycle-livedata-ktx`, `kotlinx-coroutines-android`, `jsch`.

## Verificações estáticas (antes do Gradle)

- ✓ Delimitadores equilibrados em todos os ficheiros (nenhum ficheiro cortado).
- ✓ Todos os tipos usados estão declarados no projeto ou importados.
- ✓ Regras do Room: entidades com @Entity e @PrimaryKey, tabelas e colunas das queries existentes.
- Correções automáticas aplicadas na exportação (estilos, atributos de tema, recursos duplicados, Room…): `MainActivity.kt`, `activity_main.xml`, `bottom_nav_menu.xml`, `fragment_dashboard.xml`, `item_server_card.xml`, `fragment_servers.xml`, `dialog_server_edit.xml`, `fragment_detail.xml`, `item_disk.xml`, `item_service.xml`, `fragment_settings.xml`, `Security.kt`, `SshClient.kt`, `MetricsParser.kt`, `MonitorViewModel.kt`, `DashboardFragment.kt`, `ServersFragment.kt`, `DetailFragment.kt`, `SettingsFragment.kt`.

## Compilação e lint no servidor

```
Verificação de Monitora 1.0.9 · 2026-12-21 13:46 UTC

[OK] Integridade: ficheiros iguais aos do certificado
[OK] Compilação: assembleDebug
[AVISO] Lint: 2 errors, 95 warnings (relatório em app/build/reports/lint-results-debug.html)
    /root/voltaire-apk-builds/voltaire/pt.softelabs.monitora/source/app/src/main/java/pt/softelabs/monitora/SshClient.kt:51: Error: Call requires API level 33 (current min is 26): java.io.ByteArrayOutputStream#toString [NewApi]
    /root/voltaire-apk-builds/voltaire/pt.softelabs.monitora/source/app/src/main/java/pt/softelabs/monitora/SshClient.kt:52: Error: Call requires API level 33 (current min is 26): java.io.ByteArrayOutputStream#toString [NewApi]
[INFO] Testes unitários: o projeto não tem testes
[INFO] APK debug SHA-256: b33bc445145177a0637010719c1bd0f8519cfa6aad6b0153c3ad08cfd582b529

RESULTADO: APROVADO
```

## Integridade

Somas SHA-256 de todos os ficheiros em `.voltaire/sha256.txt` (confirma com `sha256sum -c .voltaire/sha256.txt`).

Impressão digital do projeto: `13c7214a35cb4aa3a0dba1530a3ab9e29c02bed4b8ba033c55560a9187c7da9e`

| Ficheiro do modelo | SHA-256 |
|---|---|
| `java/pt/softelabs/monitora/DashboardFragment.kt` | `b79957cbd5e7e349…` |
| `java/pt/softelabs/monitora/DetailFragment.kt` | `3aab3d0e1de682d9…` |
| `java/pt/softelabs/monitora/MainActivity.kt` | `6bcf20f5ec3ca948…` |
| `java/pt/softelabs/monitora/MetricsParser.kt` | `6003af3e435cb4bb…` |
| `java/pt/softelabs/monitora/Models.kt` | `6d2d1b68e2b6c326…` |
| `java/pt/softelabs/monitora/MonitorViewModel.kt` | `1d18ed2a8a6066ca…` |
| `java/pt/softelabs/monitora/Security.kt` | `e23a177a6294b0a6…` |
| `java/pt/softelabs/monitora/ServersFragment.kt` | `0b727c480b06d0a9…` |
| `java/pt/softelabs/monitora/SettingsFragment.kt` | `23605fb5d9363853…` |
| `java/pt/softelabs/monitora/SshClient.kt` | `851e8c8fde7ab15a…` |
| `java/pt/softelabs/monitora/Storage.kt` | `3d50d74b241cf962…` |
| `res/layout/activity_main.xml` | `0f905205c13c0cf1…` |
| `res/layout/dialog_server_edit.xml` | `175b21b5a41d8640…` |
| `res/layout/fragment_dashboard.xml` | `492795d16cd119e8…` |
| `res/layout/fragment_detail.xml` | `c003738fa6952893…` |
| `res/layout/fragment_servers.xml` | `dfc9ff1ed47a25e5…` |
| `res/layout/fragment_settings.xml` | `baedc216c33c143e…` |
| `res/layout/item_disk.xml` | `8dd4b97491dfb747…` |
| `res/layout/item_server_card.xml` | `eee53e3a7295ce1b…` |
| `res/layout/item_service.xml` | `937bc32859c20b5f…` |
| `res/menu/bottom_nav_menu.xml` | `eb95231e94315c05…` |
| `res/values/colors.xml` | `26745956ff3bc4cd…` |
| `res/values/strings.xml` | `c759a904ccfbd9d3…` |
