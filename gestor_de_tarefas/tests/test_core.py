"""
Testes unitários para o módulo core.py.

Testa funcionalidades de criptografia e persistência sem interface gráfica.
"""

import pytest
from gestor_de_tarefas.core import PasswordManager
from gestor_de_tarefas.config import Config


class TestPasswordManager:
    """
    Testes para a classe PasswordManager.
    
    Verifica operações básicas de adição, recuperação e exclusão de senhas.
    """

    @pytest.fixture(autouse=True)
    def setup(self) -> None:
        """
        Configura o ambiente de teste antes de cada teste.
        
        Cria um banco de dados temporário para testes.
        """
        self.config = Config(data_dir=Path("tmp_test_db"))
        self.pm = PasswordManager(self.config)

    def test_add_password(self) -> None:
        """
        Testa a adição de uma nova senha.
        
        Verifica se a senha é adicionada corretamente ao banco de dados.
        """
        password_id = self.pm.add_password("test_user", "test_pass")

        assert password_id > 0
        assert password_id == 1

    def test_get_password(self) -> None:
        """
        Testa a recuperação de uma senha.
        
        Verifica se a senha é descriptografada corretamente.
        """
        self.pm.add_password("test_user", "secret_pass")

        retrieved_password = self.pm.get_password("test_user")

        assert retrieved_password == "secret_pass"

    def test_delete_password(self) -> None:
        """
        Testa a exclusão de uma senha.
        
        Verifica se a senha é removida do banco de dados.
        """
        self.pm.add_password("test_user", "secret_pass")

        password_id = self.pm.get_password("test_user")
        assert self.pm.delete_password(password_id)

        retrieved_password = self.pm.get_password("test_user")
        assert retrieved_password is None
