"""Testes para o módulo de configuração."""

import os
from pathlib import Path

import pytest


def test_configuracao_valores_por_omissao(monkeypatch: "pytest.MonkeyPatch") -> None:
    """Verifica os valores por omissão da configuração."""
    monkeypatch.delenv("MONIT_HOST", raising=False)
    monkeypatch.delenv("MONIT_PORT", raising=False)
    monkeypatch.delenv("MONIT_INTERVAL", raising=False)

    import importlib
    import monit.configuracao as cfg

    importlib.reload(cfg)
    assert cfg.HOST == "127.0.0.1"
    assert cfg.PORT == 8095
    assert cfg.INTERVAL == 1.0


def test_configuracao_variaveis_ambiente(monkeypatch: "pytest.MonkeyPatch") -> None:
    """Verifica a configuração via variáveis de ambiente."""
    monkeypatch.setenv("MONIT_HOST", "0.0.0.0")
    monkeypatch.setenv("MONIT_PORT", "9090")
    monkeypatch.setenv("MONIT_INTERVAL", "2.5")

    import importlib
    import monit.configuracao as cfg

    importlib.reload(cfg)
    assert cfg.HOST == "0.0.0.0"
    assert cfg.PORT == 9090
    assert cfg.INTERVAL == 2.5
