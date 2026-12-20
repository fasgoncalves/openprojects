#!/usr/bin/env bash
# Monitora: cria o ambiente, instala as dependências e arranca.
#   bash executar.sh            arranca a app (python -m monit)
#   bash executar.sh testes     corre os testes (pytest)
#   bash executar.sh reinstalar apaga o .venv e instala tudo de novo
# Não precisa de pip install -e nem de build: só do requirements.txt.
set -u
cd "$(dirname "$0")" || exit 1

erro() { echo; echo "ERRO: $*" >&2; exit 1; }

PY="${PYTHON:-python3}"
command -v "$PY" >/dev/null 2>&1 || erro "não encontrei o $PY. No Ubuntu/Debian: sudo apt install python3 python3-venv"
"$PY" -c 'import sys; sys.exit(0 if sys.version_info >= (3, 10) else 1)' ||
    erro "este projeto precisa do Python 3.10 ou mais recente; tens $("$PY" -V 2>&1). Usa outro com: PYTHON=python3.12 bash executar.sh"

ACAO="${1:-app}"
if [ "$ACAO" = "reinstalar" ]; then rm -rf .venv; shift; ACAO="${1:-app}"; fi
case "$ACAO" in app|testes) [ $# -gt 0 ] && shift ;; *) ACAO=app ;; esac

# Um .venv estragado (por exemplo criado sem o python3-venv) é apagado e criado de novo.
if [ -d .venv ] && ! .venv/bin/python -m pip --version >/dev/null 2>&1; then
    echo "» O .venv existente está incompleto; a criar de novo…"
    rm -rf .venv
fi
if [ ! -d .venv ]; then
    echo "» A criar o ambiente virtual (.venv) com $("$PY" -V 2>&1)…"
    if ! "$PY" -m venv .venv; then
        rm -rf .venv
        V="$("$PY" -c 'import sys; print("%d.%d" % sys.version_info[:2])')"
        erro "não foi possível criar o ambiente virtual. No Ubuntu/Debian instala: sudo apt install python3-venv python$V-venv"
    fi
fi
VPY=.venv/bin/python

instalar() { # ficheiro de requisitos, marca
    if [ -f ".venv/$2" ] && cmp -s "$1" ".venv/$2"; then return 0; fi
    echo "» A instalar as dependências de $1…"
    if ! "$VPY" -m pip install --disable-pip-version-check --retries 2 --timeout 20 -r "$1"; then
        if ! "$VPY" -c 'import urllib.request; urllib.request.urlopen("https://pypi.org/simple/pip/", timeout=8)' >/dev/null 2>&1; then
            erro "sem ligação a https://pypi.org (rede, proxy ou firewall). O pip precisa dela para descarregar as dependências."
        fi
        erro "o pip não conseguiu instalar as dependências (vê as mensagens acima). Para repetir do zero: bash executar.sh reinstalar"
    fi
    cp "$1" ".venv/$2"
}

instalar requirements.txt .requisitos
if [ "$ACAO" = "testes" ]; then
    instalar requirements-dev.txt .requisitos-dev
    exec "$VPY" -m pytest "$@"
fi
echo "» A arrancar Monitora…"
exec "$VPY" -m monit "$@"
