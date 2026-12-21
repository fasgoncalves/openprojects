# Certificado do código · Personal 1.0.4

Gerado pelo VoltaireAI 1.14.1 em 2026-12-21 23:30 UTC.

| | |
|---|---|
| Pacote | `pt.softelabs.personal` |
| Linguagem | Kotlin |
| Design | Material You |
| Modelo | glm-5.3 |
| Ficheiros do modelo | 18 (44 639 caracteres) |
| Internet | sim |

## Pedidos e versões

- **v1** · 2026-12-21 23:08 UTC: Concluí a app: substituí o AskFragment.kt, que tinha ficado cortado com código de placeholder (getter recyclerView inválido e showScore incompleto), por uma versão completa e funcional com o adapter de resultados, pontuação opcional, modos híbrida/palavras-chave e abertura da nota a partir do result
- **v2** · 2026-12-21 23:08 UTC: Correção automática do build (1): O erro de compilação do Room devia-se ao campo createdAt do tipo java.util.Date, que não tem conversor. Adicionei um TypeConverter para Date (Long) e registei-o em @TypeConverters na AppDatabase, mantendo todas as funcionalidades.
- **v3** · 2026-12-21 23:08 UTC: Correção automática do build (2): Os IDs detailCard, detailTitle, detailText, detailEmpty, btnPlay e btnEdit não existem no layout fragment_notes.xml, pelo que as chamadas findViewById correspondentes não compilavam. Removi essas seis linhas; os detalhes da nota passam a ser sempre mostrados no diál
- **v4** · 2026-12-21 23:29 UTC: Interface mais elaborada: barra de pesquisa instantânea nas notas, cartões com pré-visualização e data formatada, diálogo de detalhe com botão para ouvir o áudio e editar, ecrãs com melhor espaçamento e hierarquia visual Material 3, tudo com cores dinâmicas do tema.

## Arquitetura

**Atividades**

- `java/pt/softelabs/personal/MainActivity.kt` · 40 linhas · MainActivity

**ViewModels**

- `java/pt/softelabs/personal/NoteEditDialog.kt` · 42 linhas · NoteEditDialog
- `java/pt/softelabs/personal/NotesViewModel.kt` · 96 linhas · NotesViewModel

**Listas (adapters)**

- `java/pt/softelabs/personal/AskFragment.kt` · 112 linhas · ResultDiff, ResultAdapter, Holder, AskFragment
- `java/pt/softelabs/personal/NotesFragment.kt` · 177 linhas · NoteDiff, NoteAdapter, Holder, NotesFragment

**Dados (Room)**

- `java/pt/softelabs/personal/AppDatabase.kt` · 66 linhas · NoteDao, Converters, AppDatabase
- `java/pt/softelabs/personal/Model.kt` · 28 linhas · Note, Chunk, SearchResult

**Lógica e utilitários**

- `java/pt/softelabs/personal/Recorder.kt` · 108 linhas · Segment, VoiceRecorder
- `java/pt/softelabs/personal/Semantic.kt` · 57 linhas · Semantic

**Ecrãs (layouts)**

- `res/layout/activity_main.xml` · 34 linhas
- `res/layout/dialog_detail.xml` · 55 linhas
- `res/layout/dialog_note.xml` · 42 linhas
- `res/layout/fragment_ask.xml` · 92 linhas
- `res/layout/fragment_notes.xml` · 73 linhas
- `res/layout/item_note.xml` · 55 linhas
- `res/layout/item_result.xml` · 56 linhas

**Recursos**

- `res/values/strings.xml` · 26 linhas
- `res/values/voice.xml` · 7 linhas

Bibliotecas detetadas no código: `appcompat`, `material`, `recyclerview`, `activity-ktx`, `fragment-ktx`, `lifecycle-runtime-ktx`, `lifecycle-viewmodel-ktx`, `lifecycle-livedata-ktx`, `kotlinx-coroutines-android`, `room-runtime`, `room-ktx` (Room com KSP).

## Verificações estáticas (antes do Gradle)

- ✓ Delimitadores equilibrados em todos os ficheiros (nenhum ficheiro cortado).
- ✓ Todos os tipos usados estão declarados no projeto ou importados.
- ✓ Regras do Room: entidades com @Entity e @PrimaryKey, tabelas e colunas das queries existentes.
- Correções automáticas aplicadas na exportação (estilos, atributos de tema, recursos duplicados, Room…): `activity_main.xml`, `item_result.xml`.

## Compilação e lint no servidor

```
Verificação de Personal 1.0.4 · 2026-12-21 23:29 UTC

[OK] Integridade: ficheiros iguais aos do certificado
[OK] Compilação: assembleDebug
[OK] Lint: 0 errors, 19 warnings
[INFO] Testes unitários: o projeto não tem testes
[INFO] APK debug SHA-256: ec1109e6aa64933cc717b5c651585600108bafa0f704992eee299361a08e6973

RESULTADO: APROVADO
```

## Integridade

Somas SHA-256 de todos os ficheiros em `.voltaire/sha256.txt` (confirma com `sha256sum -c .voltaire/sha256.txt`).

Impressão digital do projeto: `6e2abf84e6bfffbd8ec78789c68871c05a8440f76f382462ff10774d70d021ea`

| Ficheiro do modelo | SHA-256 |
|---|---|
| `java/pt/softelabs/personal/AppDatabase.kt` | `e05f0411bd4358bf…` |
| `java/pt/softelabs/personal/AskFragment.kt` | `e5a3d52e753c9203…` |
| `java/pt/softelabs/personal/MainActivity.kt` | `c5d42aca15dd893a…` |
| `java/pt/softelabs/personal/Model.kt` | `48ce1eb5b6f90f55…` |
| `java/pt/softelabs/personal/NoteEditDialog.kt` | `5cf78884277c8a31…` |
| `java/pt/softelabs/personal/NotesFragment.kt` | `2ed753d5293cc5a2…` |
| `java/pt/softelabs/personal/NotesViewModel.kt` | `86a80dd02df924a4…` |
| `java/pt/softelabs/personal/Recorder.kt` | `a740fe3b5b9f4f7b…` |
| `java/pt/softelabs/personal/Semantic.kt` | `5a0428548bbbe4f1…` |
| `res/layout/activity_main.xml` | `1d46f85b2daa329f…` |
| `res/layout/dialog_detail.xml` | `be818ae471a92068…` |
| `res/layout/dialog_note.xml` | `f5b92901ecf1b834…` |
| `res/layout/fragment_ask.xml` | `7a00492148a59714…` |
| `res/layout/fragment_notes.xml` | `6dcdd1f9dd99a037…` |
| `res/layout/item_note.xml` | `b65c07ddfdca4743…` |
| `res/layout/item_result.xml` | `c0efe49906663545…` |
| `res/values/strings.xml` | `402a1ae82589e07e…` |
| `res/values/voice.xml` | `07d245abe3a2e264…` |
