"""Configuração lida do ficheiro .config na raiz do projeto (escrito pelo PyForja).

Formato: uma chave=valor por linha, # para comentários. As variáveis de ambiente HOST, PORT e INTERVAL
ganham ao ficheiro.
"""
from __future__ import annotations

import os
from pathlib import Path

FICHEIRO = Path(__file__).resolve().parent.parent / ".config"
PADRAO = {"host": "0.0.0.0", "port": "8080", "interval": "1.0"}


def carregar(caminho: Path = FICHEIRO) -> dict[str, str]:
    """Devolve os valores do .config, com os valores por omissão e as variáveis de ambiente."""
    valores = dict(PADRAO)
    if caminho.is_file():
        for linha in caminho.read_text(encoding="utf-8").splitlines():
            linha = linha.split("#", 1)[0].strip()
            if "=" in linha:
                chave, valor = linha.split("=", 1)
                valores[chave.strip().lower()] = valor.strip()
    for chave in list(valores):
        if os.environ.get(chave.upper()):
            valores[chave] = os.environ[chave.upper()]
    return valores


def _numero(valores: dict[str, str], chave: str, tipo: type) -> float:
    try:
        return tipo(valores[chave])
    except ValueError:
        raise SystemExit(f"Valor inválido em .config: {chave}={valores[chave]!r}") from None


VALORES = carregar()
HOST: str = VALORES["host"]
PORT: int = int(_numero(VALORES, "port", int))
INTERVAL: float = float(_numero(VALORES, "interval", float))
