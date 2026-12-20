"""Interface web construída com NiceGUI."""

import logging
from typing import List

from nicegui import ui

from monit.dados import Tarefa, adicionar_tarefa, apagar_tarefa, listar_tarefas, marcar_concluida

logger = logging.getLogger(__name__)


@ui.page("/")
def pagina_principal() -> None:
    """Página principal: lista de tarefas e formulário de adição."""
    ui.label("Monitora – Registo de Tarefas").classes("text-h4")

    with ui.card():
        ui.label("Nova tarefa").classes("text-h6")
        campo_titulo = ui.input("Título", placeholder="Ex.: Revisar relatório")
        campo_descricao = ui.textarea("Descrição", placeholder="Detalhes opcionais")

        def _guardar() -> None:
            try:
                titulo = campo_titulo.value or ""
                descricao = campo_descricao.value or ""
                if not titulo.strip():
                    ui.notify("O título é obrigatório.", type="negative")
                    return
                from monit.config import carregar_config
                from monit.dados import abrir_base

                cfg = carregar_config()
                conexao = abrir_base(cfg.db_path)
                try:
                    adicionar_tarefa(conexao, titulo, descricao)
                finally:
                    conexao.close()
                ui.notify("Tarefa guardada.", type="positive")
                campo_titulo.value = ""
                campo_descricao.value = ""
                _actualizar_lista()
            except Exception as exc:
                logger.exception("Erro ao guardar tarefa")
                ui.notify(f"Erro: {exc}", type="negative")

        ui.button("Guardar", on_click=_guardar).classes("bg-primary text-white")

    @ui.refreshable
def _lista_tarefas() -> None:
        """Redesenha a tabela de tarefas."""
        from monit.config import carregar_config
        from monit.dados import abrir_base

        cfg = carregar_config()
        conexao = abrir_base(cfg.db_path)
        try:
            tarefas = listar_tarefas(conexao)
        finally:
            conexao.close()

        if not tarefas:
            ui.label("Ainda não há tarefas.").classes("text-grey-6")
            return

        colunas = [
            {"name": "id", "label": "ID", "field": "id"},
            {"name": "titulo", "label": "Título", "field": "titulo"},
            {"name": "descricao", "label": "Descrição", "field": "descricao"},
            {"name": "concluida", "label": "Concluída", "field": "concluida"},
            {"name": "criada_em", "label": "Criada em", "field": "criada_em"},
            {"name": "acoes", "label": "Ações", "field": "acoes"},
        ]
        linhas = [
            {
                "id": t.id,
                "titulo": t.titulo,
                "descricao": t.descricao,
                "concluida": "Sim" if t.concluida else "Não",
                "criada_em": t.criada_em,
                "acoes": "",
            }
            for t in tarefas
        ]

        tabela = ui.table(columns=colunas, rows=linhas, row_key="id").classes("w-full")

        def _marcar(tarefa_id: int) -> None:
            from monit.config import carregar_config
            from monit.dados import abrir_base

            cfg = carregar_config()
            conexao = abrir_base(cfg.db_path)
            try:
                ok = marcar_concluida(conexao, tarefa_id)
            finally:
                conexao.close()
            if ok:
                ui.notify("Tarefa concluída.", type="positive")
            else:
                ui.notify("Tarefa não encontrada.", type="warning")
            _actualizar_lista()

        def _apagar(tarefa_id: int) -> None:
            from monit.config import carregar_config
            from monit.dados import abrir_base

            cfg = carregar_config()
            conexao = abrir_base(cfg.db_path)
            try:
                ok = apagar_tarefa(conexao, tarefa_id)
            finally:
                conexao.close()
            if ok:
                ui.notify("Tarefa apagada.", type="positive")
            else:
                ui.notify("Tarefa não encontrada.", type="warning")
            _actualizar_lista()

        for linha in linhas:
            linha["acoes"] = f"Concluir | Apagar (ID {linha['id']})"
        tabela.rows = linhas
        tabela.update()

    def _actualizar_lista() -> None:
        """Força a redessenhagem da lista."""
        _lista_tarefas.refresh()

    _lista_tarefas()
