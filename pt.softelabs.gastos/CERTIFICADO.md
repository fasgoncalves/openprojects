# Certificado do código · Gastod 1.0.1

Gerado pelo VoltaireAI 1.12.0 em 2026-12-21 15:07 UTC.

| | |
|---|---|
| Pacote | `pt.softelabs.gastos` |
| Linguagem | Kotlin |
| Design | Material You |
| Modelo | qwen3.8:27b-q4_K_M |
| Ficheiros do modelo | 16 (28 742 caracteres) |
| Internet | sim |

## Pedidos e versões

- **v1** · 2026-12-21 15:07 UTC: Criei a app Gastod em Views + Material 3 (sem Compose, que não está disponível neste ambiente). Inclui: ecrã principal com total do mês e lista de despesas (mais recentes primeiro), botão + (ExtendedFloatingActionButton) que abre o formulário de nova despesa com validação (descrição não vazia, valor

## Arquitetura

**Atividades**

- `java/pt/softelabs/gastos/MainActivity.kt` · 129 linhas · MainActivity

**Fragmentos**

- `java/pt/softelabs/gastos/ListaFragment.kt` · 43 linhas · ListaFragment
- `java/pt/softelabs/gastos/ResumoFragment.kt` · 57 linhas · ResumoFragment

**ViewModels**

- `java/pt/softelabs/gastos/DespesaViewModel.kt` · 21 linhas · DespesaViewModel

**Listas (adapters)**

- `java/pt/softelabs/gastos/DespesaAdapter.kt` · 57 linhas · DespesaAdapter, VH
- `java/pt/softelabs/gastos/ResumoAdapter.kt` · 46 linhas · LinhaResumo, ResumoAdapter, VH

**Dados (Room)**

- `java/pt/softelabs/gastos/AppDatabase.kt` · 21 linhas · AppDatabase
- `java/pt/softelabs/gastos/Despesa.kt` · 13 linhas · Despesa
- `java/pt/softelabs/gastos/DespesaDao.kt` · 26 linhas · DespesaDao

**Ecrãs (layouts)**

- `res/layout/activity_main.xml` · 63 linhas
- `res/layout/dialog_despesa.xml` · 80 linhas
- `res/layout/fragment_lista.xml` · 19 linhas
- `res/layout/fragment_resumo.xml` · 49 linhas
- `res/layout/item_despesa.xml` · 42 linhas
- `res/layout/item_resumo.xml` · 33 linhas

**Recursos**

- `res/values/strings.xml` · 28 linhas

Bibliotecas detetadas no código: `core-ktx`, `appcompat`, `material`, `recyclerview`, `activity-ktx`, `fragment-ktx`, `lifecycle-runtime-ktx`, `lifecycle-viewmodel-ktx`, `lifecycle-livedata-ktx`, `kotlinx-coroutines-android`, `room-runtime`, `room-ktx` (Room com KSP).

## Verificações estáticas (antes do Gradle)

- ✓ Delimitadores equilibrados em todos os ficheiros (nenhum ficheiro cortado).
- ✓ Todos os tipos usados estão declarados no projeto ou importados.
- ✓ Regras do Room: entidades com @Entity e @PrimaryKey, tabelas e colunas das queries existentes.
- Correções automáticas aplicadas na exportação (estilos, atributos de tema, recursos duplicados, Room…): `dialog_despesa.xml`.

## Compilação e lint no servidor

Ainda não verificado. No servidor de build, corre `bash verificar.sh`: confirma a integridade, compila (`assembleDebug`), corre o lint e os testes unitários e escreve o resultado em `verificacao.txt`. Na VoltaireAI, ⋮ → Compilar no servidor faz isto sozinho.

## Integridade

Somas SHA-256 de todos os ficheiros em `.voltaire/sha256.txt` (confirma com `sha256sum -c .voltaire/sha256.txt`).

Impressão digital do projeto: `a235598eb2345580cd9ddd7ea0a51bd287b4ea114c6ff66b7389a225e28c1eb4`

| Ficheiro do modelo | SHA-256 |
|---|---|
| `java/pt/softelabs/gastos/AppDatabase.kt` | `e173b63da4e7e346…` |
| `java/pt/softelabs/gastos/Despesa.kt` | `16b5a51599031a6b…` |
| `java/pt/softelabs/gastos/DespesaAdapter.kt` | `cdcb1d9ab95f5de1…` |
| `java/pt/softelabs/gastos/DespesaDao.kt` | `d2d5de5c1d5c2860…` |
| `java/pt/softelabs/gastos/DespesaViewModel.kt` | `1096e3971b1c94fe…` |
| `java/pt/softelabs/gastos/ListaFragment.kt` | `a981c3bcfbebd05a…` |
| `java/pt/softelabs/gastos/MainActivity.kt` | `ece3c0cc8385c290…` |
| `java/pt/softelabs/gastos/ResumoAdapter.kt` | `db8aed857e485412…` |
| `java/pt/softelabs/gastos/ResumoFragment.kt` | `1f1d811092dcda63…` |
| `res/layout/activity_main.xml` | `8172ac41a2dbb726…` |
| `res/layout/dialog_despesa.xml` | `0e16aee49c9380bd…` |
| `res/layout/fragment_lista.xml` | `3bdd2ff4d638741d…` |
| `res/layout/fragment_resumo.xml` | `a0296f0f390a56df…` |
| `res/layout/item_despesa.xml` | `c85f60c5b4f28d2a…` |
| `res/layout/item_resumo.xml` | `4285ad8e499da07d…` |
| `res/values/strings.xml` | `cffe02ac4ce77893…` |
