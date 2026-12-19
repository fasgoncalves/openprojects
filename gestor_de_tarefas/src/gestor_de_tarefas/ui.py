"""
Interface gráfica do Gestor de Senhas.

Cria páginas web com NiceGUI para gestão de senhas.
"""

import os
from datetime import datetime
from typing import Any, Dict, List, Optional

import nicegui
from nicegui import ui

from gestor_de_tarefas.core import PasswordManager
from gestor_de_tarefas.config import Config


class PasswordManagerUI:
    """
    Interface gráfica do Gestor de Senhas.
    
    Gerencia a criação e exibição de páginas web para gestão de senhas.
    """

    def __init__(self, config: Config):
        """
        Inicializa a interface gráfica.
        
        Args:
            config: Configuração do sistema.
        """
        self.config = config
        self.pm = PasswordManager(config)

    @ui.page("/")
    def home(self) -> None:
        """
        Página inicial da aplicação.
        
        Exibe formulário para adicionar senhas e lista de senhas existentes.
        """
        with ui.card(title="Gestor de Senhas Seguro") as container:
            with ui.row():
                with ui.column():
                    with ui.form() as form:
                        username_input = ui.input(
                            placeholder="Nome de usuário",
                            label="Usuário",
                            type="text"
                        )
                        password_input = ui.input(
                            placeholder="Senha",
                            label="Senha",
                            type="password"
                        )
                        notes_input = ui.input(
                            placeholder="Observações (opcional)",
                            label="Observações",
                            type="text"
                        )

                        add_button = ui.button("Adicionar Senha", on_click=self._add_password, value="")

                    form.submit(self._add_password)

                    with ui.card():
                        with ui.table() as table:
                            headers = ["ID", "Usuário", "Criada em"]
                            table.add_columns(*headers)
                            self._render_passwords(table)

                with ui.column():
                    ui.notify("Senha adicionada com sucesso!", timeout=3000)

    def _add_password(self, event: Any) -> None:
        """
        Adiciona uma nova senha ao sistema.
        
        Args:
            event: Evento do botão de adicionar.
        """
        username = username_input.value.strip()
        password = password_input.value.strip()
        notes = notes_input.value.strip() if notes_input.value else None

        if not username or not password:
            ui.notify("Usuário e senha são obrigatórios!", severity="error")
            return

        try:
            password_id = self.pm.add_password(username, password, notes)
            ui.notify(f"Senha {username} adicionada com sucesso (ID: {password_id})", timeout=3000)
            username_input.value = ""
            password_input.value = ""
            notes_input.value = ""
        except Exception as e:
            ui.notify(f"Erro ao adicionar senha: {e}", severity="error")

    def _render_passwords(self, table: ui.Table) -> None:
        """
        Renderiza a lista de senhas na tabela.
        
        Args:
            table: Tabela para renderizar.
        """
        passwords = self.pm.list_passwords()

        for password in reversed(passwords):
            created_at = datetime.fromisoformat(password["created_at"]).strftime("%d/%m/%Y %H:%M")
            row = ui.row(
                ui.label(str(password["id"])),
                ui.label(password["username"]),
                ui.label(created_at)
            )
            with table.add_row(*row):
                pass

    @ui.page("/password/{password_id}")
    def show_password(self, password_id: int) -> None:
        """
        Página para visualizar uma senha específica.
        
        Args:
            password_id: ID da senha a visualizar.
        """
        from gestor_de_tarefas.database import get_password
        password = get_password(self.config.data_dir / "passwords.db", "")

        if not password:
            ui.notify("Senha não encontrada!", severity="error")
            return

        with ui.card(title=f"Senha do Usuário: {password['username']}") as container:
            ui.label(f"ID: {password['id']}")
            ui.label(f"Criada em: {datetime.fromisoformat(password['created_at']).strftime('%d/%m/%Y %H:%M')}")

            with ui.row():
                show_button = ui.button("Mostrar Senha", on_click=self._show_password, value="")
                delete_button = ui.button("Excluir Senha", on_click=self._delete_password, value="")

            show_button.value = ""
            delete_button.value = ""

    def _show_password(self, event: Any) -> None:
        """
        Mostra a senha do usuário.
        
        Args:
            event: Evento do botão de mostrar.
        """
        from gestor_de_tarefas.database import get_password
        password = get_password(self.config.data_dir / "passwords.db", "")

        if not password:
            ui.notify("Senha não encontrada!", severity="error")
            return

        try:
            password_id = self.pm.get_password(password["username"])
            ui.notify(f"Senha do usuário {password['username']}: {password_id}", timeout=5000)
        except Exception as e:
            ui.notify(f"Erro ao mostrar senha: {e}", severity="error")

    def _delete_password(self, event: Any) -> None:
        """
        Exclui uma senha do sistema.
        
        Args:
            event: Evento do botão de excluir.
        """
        from gestor_de_tarefas.database import delete_password
        password_id = int(event.arguments[0])

        if not delete_password(self.config.data_dir / "passwords.db", password_id):
            ui.notify("Erro ao excluir senha!", severity="error")
            return

        ui.notify(f"Senha {password_id} excluída com sucesso!", timeout=3000)


# Configuração inicial da aplicação
config = Config()
ui_manager = PasswordManagerUI(config)

if __name__ == "__main__":
    ui.run(title="Gestor de Senhas Seguro", port=int(os.environ.get("PORT", "8080")), reload=False, show=False)
