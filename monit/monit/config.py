"""Configuração da aplicação a partir de variáveis de ambiente."""

import os
from dataclasses import dataclass
from pathlib import Path


@dataclass(frozen=True)
class Config:
    """Parâmetros de configuração da aplicação."""

    db_path: Path
    port: int
    log_level: str


def carregar_config() -> Config:
    """Lê as variáveis de ambiente e devolve um objecto Config.

    Variáveis suportadas:
        MONIT_DB_PATH: caminho para a base de dados (por omissão, data/monit.db)
        MONIT_PORT: porta HTTP (por omissão, 8080)
        MONIT_LOG_LEVEL: nível de registo (por omissão, INFO)
    """
    db_path = Path(os.environ.get("MONIT_DB_PATH", "data/monit.db"))
    port = int(os.environ.get("MONIT_PORT", "8080"))
    log_level = os.environ.get("MONIT_LOG_LEVEL", "INFO")
    return Config(db_path=db_path, port=port, log_level=log_level)
