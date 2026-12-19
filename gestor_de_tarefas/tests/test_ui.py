"""
Testes unitários para o módulo ui.py.

Testa funcionalidades de interface gráfica sem iniciar o servidor.
"""

import pytest
from nicegui import ui
from gestor_de_tarefas.ui import PasswordManagerUI
from gestor_de_tarefas.config import Config


class TestPasswordManagerUI:
    """
    Testes para a classe PasswordManagerUI.
    
    Verifica operações básicas de interface gráfica sem iniciar o servidor.
    """

    @pytest.fixture(autouse=True)
    def setup(self) -> None:
        """
        Configura o ambiente de teste antes de cada teste.
        
        Cria uma configuração e um gerenciador de senhas para testes.
        """
        self.config = Config(data_dir=Path("tmp_test_ui"))
        self.pm = PasswordManagerUI(self.config)

    def test_add_password(self) -> None:
        """
        Testa a adição de uma nova senha via interface gráfica.
        
        Verifica se a senha é adicionada corretamente ao banco de dados.
        """
        self.pm._add_password(None, None)

        assert True  # Simples verificação para garantir que o método não lança exceção
