#!/usr/bin/env bash
# Verificação do projeto Medicacao 1.0.3 gerado pelo VoltaireAI.
# Uso: bash verificar.sh   ->  resultado em verificacao.txt (código de saída 0 = aprovado)
cd "$(dirname "$0")" || exit 2
OUT=verificacao.txt
falhas=0
echo "Verificação de Medicacao 1.0.3 · $(date -u '+%Y-%m-%d %H:%M UTC')" > "$OUT"
echo >> "$OUT"
passo() { echo "[$1] $2" | tee -a "$OUT"; }

if command -v sha256sum >/dev/null 2>&1 && [ -f .voltaire/sha256.txt ]; then
  if sha256sum --quiet -c .voltaire/sha256.txt > .voltaire/integridade.log 2>&1; then
    passo OK "Integridade: ficheiros iguais aos do certificado"
  else
    passo AVISO "Integridade: há ficheiros alterados desde a exportação"
    head -20 .voltaire/integridade.log | sed 's/^/    /' >> "$OUT"
  fi
fi

chmod +x gradlew
if ./gradlew --console=plain -q :app:assembleDebug > .voltaire/build.log 2>&1; then
  passo OK "Compilação: assembleDebug"
else
  passo FALHOU "Compilação: assembleDebug (registo em .voltaire/build.log)"
  grep -E '^e: |error:|ERROR:' .voltaire/build.log | head -20 | sed 's/^/    /' >> "$OUT"
  falhas=$((falhas+1))
fi

if [ $falhas -eq 0 ]; then
  ./gradlew --console=plain :app:lintDebug > .voltaire/lint.log 2>&1
  rel=app/build/reports/lint-results-debug.txt
  if grep -q "No issues found" .voltaire/lint.log "$rel" 2>/dev/null; then
    resumo="0 errors, 0 warnings"
  else
    resumo=$(grep -hEo '[0-9]+ errors?, [0-9]+ warnings?' .voltaire/lint.log "$rel" 2>/dev/null | tail -1)
  fi
  erros=$(echo "$resumo" | grep -Eo '^[0-9]+')
  if [ "$erros" = "0" ]; then
    passo OK "Lint: $resumo"
  else
    passo AVISO "Lint: ${resumo:-sem resumo} (relatório em app/build/reports/lint-results-debug.html)"
    grep -E ': Error: ' "$rel" 2>/dev/null | head -10 | sed 's/^/    /' >> "$OUT"
  fi
  if [ -d app/src/test ]; then
    if ./gradlew --console=plain -q :app:testDebugUnitTest > .voltaire/testes.log 2>&1; then
      passo OK "Testes unitários"
    else
      passo FALHOU "Testes unitários (registo em .voltaire/testes.log)"
      falhas=$((falhas+1))
    fi
  else
    passo INFO "Testes unitários: o projeto não tem testes"
  fi
  apk=app/build/outputs/apk/debug/app-debug.apk
  [ -f "$apk" ] && passo INFO "APK debug SHA-256: $(sha256sum "$apk" | cut -d' ' -f1)"
fi

echo >> "$OUT"
if [ $falhas -eq 0 ]; then echo "RESULTADO: APROVADO" | tee -a "$OUT"; else echo "RESULTADO: REPROVADO ($falhas falha(s))" | tee -a "$OUT"; fi
exit $falhas
