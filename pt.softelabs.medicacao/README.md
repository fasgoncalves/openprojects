# Medicacao

Projeto Android criado pelo VoltaireAI (Kotlin · Material You).

Pacote: `pt.softelabs.medicacao` · minSdk 26 · targetSdk 36 · JDK 17

## Certificação

`CERTIFICADO.md` descreve os pedidos, a arquitetura, as verificações feitas e as somas SHA-256.
Para verificar num Linux com o Android SDK: `bash verificar.sh` (resultado em `verificacao.txt`).

## Compilar

```bash
chmod +x gradlew
./gradlew assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/`. Também podes abrir a pasta no Android Studio
ou enviá-la para o Voltaire Build Studio.
