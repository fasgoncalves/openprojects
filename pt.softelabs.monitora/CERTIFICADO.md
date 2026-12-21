# Certificado do código · Monitora 1.0.1

Gerado pelo VoltaireAI 1.9.1 em 2026-12-21 01:14 UTC.

| | |
|---|---|
| Pacote | `pt.softelabs.monitora` |
| Linguagem | Kotlin |
| Design | Material 2 |
| Modelo | qwen3.8:27b-q4_K_M |
| Ficheiros do modelo | 1 (1 309 caracteres) |
| Internet | sim |

## Pedidos e versões

- **v1** · 2026-12-20 21:14 UTC: Não é possível implementar o pedido tal como especificado. O pedido exige Jetpack Compose, Material Design 3, uma biblioteca SSH (JSch/SSHJ), Android Keystore/AES-GCM, WorkManager e um pacote diferente (pt.softelabs.voltairepulse), mas o ambiente de execução fixo desta sessão impõe: Kotlin + View Sy

## Arquitetura

**Atividades**

- `java/pt/softelabs/monitora/MainActivity.kt` · 29 linhas · MainActivity

Bibliotecas detetadas no código: `core-ktx`, `appcompat`.

## Verificações estáticas (antes do Gradle)

- ✓ Delimitadores equilibrados em todos os ficheiros (nenhum ficheiro cortado).
- ✓ Todos os tipos usados estão declarados no projeto ou importados.
- ✓ Regras do Room: entidades com @Entity e @PrimaryKey, tabelas e colunas das queries existentes.
- ✓ Nenhuma correção automática foi necessária na exportação.

## Compilação e lint no servidor

Ainda não verificado. No servidor de build, corre `bash verificar.sh`: confirma a integridade, compila (`assembleDebug`), corre o lint e os testes unitários e escreve o resultado em `verificacao.txt`. Na VoltaireAI, ⋮ → Compilar no servidor faz isto sozinho.

## Integridade

Somas SHA-256 de todos os ficheiros em `.voltaire/sha256.txt` (confirma com `sha256sum -c .voltaire/sha256.txt`).

Impressão digital do projeto: `d93e6a94fd2c782a905aa9de41d99a514dd53b6aaf93a1a5cb30e3b4b0870dbe`

| Ficheiro do modelo | SHA-256 |
|---|---|
| `java/pt/softelabs/monitora/MainActivity.kt` | `af7dc795cdefea90…` |
