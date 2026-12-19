"""
Configuração do Gestor de Senhas.

Gerencia variáveis de ambiente e configurações do sistema.
"""

import os
from dataclasses import dataclass
from pathlib import Path


@dataclass
class Config:
    """
    Configuração do sistema.
    
    Contém parâmetros essenciais para o funcionamento da aplicação.
    """

    app_name: str = "Gestor de Senhas Seguro"
    data_dir: Path = Path("data")
    master_key: Optional[bytes] = None

    def __post_init__(self) -> None:
        """
        Valida e ajusta configurações após inicialização.
        
        Garante que o diretório de dados exista.
        """
        self.data_dir.mkdir(parents=True, exist_ok=True)


def get_config() -> Config:
    """
    Obtém a configuração do sistema.
    
    Returns:
        Objeto Config com valores padrão ou personalizados.
    """
    return Config()
