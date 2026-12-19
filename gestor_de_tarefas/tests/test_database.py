"""
Testes unitários para o módulo database.py.

Testa operações de persistência com SQLite sem interface gráfica.
"""

import pytest
from gestor_de_tarefas.database import init_db, add_password, get_password, delete_password, list_passwords


class TestDatabase:
    """
    Testes para o módulo database.py.
    
    Verifica operações básicas de adição, recuperação e exclusão de senhas.
    """

    @pytest.fixture(autouse=True)
    def setup(self) -> None:
        """
        Configura o ambiente de teste antes de cada teste.
        
        Cria um banco de dados temporário para testes.
        """
        self.db_path = Path("tmp_test_db") / "passwords.db"
        init_db(self.db_path)

    def test_add_password(self) -> None:
        """
        Testa a adição de uma nova senha ao banco de dados.
        
        Verifica se a senha é adicionada corretamente.
        """
        password_id = add_password(
            self.db_path,
            username="test_user",
            password_encrypted="encrypted_pass",
            notes_encrypted=None,
            created_at=None
        )

        assert password_id > 0
        assert password_id == 1

    def test_get_password(self) -> None:
        """
        Testa a recuperação de uma senha pelo nome de usuário.
        
        Verifica se a senha é recuperada corretamente.
        """
        add_password(
            self.db_path,
            username="test_user",
            password_encrypted="encrypted_pass",
            notes_encrypted=None,
            created_at=None
        )

        result = get_password(self.db_path, "test_user")

        assert result is not None
        assert result["password_encrypted"] == "encrypted_pass"

    def test_delete_password(self) -> None:
        """
        Testa a exclusão de uma senha pelo ID.
        
        Verifica se a senha é removida do banco de dados.
        """
        add_password(
            self.db_path,
            username="test_user",
            password_encrypted="encrypted_pass",
            notes_encrypted=None,
            created_at=None
        )

        password_id = 1
        assert delete_password(self.db_path, password_id)

        result = get_password(self.db_path, "test_user")
        assert result is None
