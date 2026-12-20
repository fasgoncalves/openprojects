"""Testes para a configuração."""

import os
from pathlib import Path

from monit.config import carregar_config


def test_config_valores_por_omissao(monkeypatch: "pytest.MonkeyPatch") -> None:
    monkeypatch.delenv("MONIT_DB_PATH", raising=False)
    monkeypatch.delenv("MONIT_PORT", raising=False)
    monkeypatch.delenv("MONIT_LOG_LEVEL", raising=False)
    cfg = carregar_config()
    assert cfg.db_path == Path("data/monit.db")
    assert cfg.port == 8080
    assert cfg.log_level == "INFO"


def test_config_variaveis_ambiente(monkeypatch: "pytest.MonkeyPatch") -> None:
    monkeypatch.setenv("MONIT_DB_PATH", "/tmp/outra.db")
    monkeypatch.setenv("MONIT_PORT", "9090")
    monkeypatch.setenv("MONIT_LOG_LEVEL", "DEBUG")
    cfg = carregar_config()
    assert cfg.db_path == Path("/tmp/outra.db")
    assert cfg.port == 9090
    assert cfg.log_level == "DEBUG"
