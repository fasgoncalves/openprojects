"""Testes para a camada de dados."""

import sqlite3
from pathlib import Path

import pytest

from monit.dados import (
    adicionar_tarefa,
    apagar_tarefa,
    abrir_base,
    contar_tarefas,
    listar_tarefas,
    marcar_concluida,
)


@pytest.fixture
def conexao(tmp_path: Path) -> sqlite3.Connection:
    """Cria uma base de dados temporária."""
    caminho = tmp_path / "teste.db"
    con = abrir_base(caminho)
    yield con
    con.close()


def test_adicionar_tarefa(conexao: sqlite3.Connection) -> None:
    tarefa = adicionar_tarefa(conexao, "Teste", "Descrição de teste")
    assert tarefa.id > 0
    assert tarefa.titulo == "Teste"
    assert tarefa.descricao == "Descrição de teste"
    assert tarefa.concluida is False


def test_adicionar_tarefa_titulo_vazio(conexao: sqlite3.Connection) -> None:
    with pytest.raises(ValueError):
        adicionar_tarefa(conexao, "   ")


def test_listar_tarefas(conexao: sqlite3.Connection) -> None:
    adicionar_tarefa(conexao, "Primeira")
    adicionar_tarefa(conexao, "Segunda")
    tarefas = listar_tarefas(conexao)
    assert len(tarefas) == 2
    assert tarefas[0].titulo == "Segunda"


def test_listar_apenas_pendentes(conexao: sqlite3.Connection) -> None:
    t1 = adicionar_tarefa(conexao, "Pendente")
    adicionar_tarefa(conexao, "Concluída")
    marcar_concluida(conexao, t1.id)
    pendentes = listar_tarefas(conexao, apenas_pendentes=True)
    assert len(pendentes) == 1
    assert pendentes[0].titulo == "Concluída"


def test_marcar_concluida(conexao: sqlite3.Connection) -> None:
    tarefa = adicionar_tarefa(conexao, "A concluir")
    assert marcar_concluida(conexao, tarefa.id) is True
    tarefas = listar_tarefas(conexao)
    assert tarefas[0].concluida is True


def test_marcar_concluida_inexistente(conexao: sqlite3.Connection) -> None:
    assert marcar_concluida(conexao, 999) is False


def test_apagar_tarefa(conexao: sqlite3.Connection) -> None:
    tarefa = adicionar_tarefa(conexao, "A apagar")
    assert apagar_tarefa(conexao, tarefa.id) is True
    assert contar_tarefas(conexao) == 0


def test_apagar_inexistente(conexao: sqlite3.Connection) -> None:
    assert apagar_tarefa(conexao, 42) is False


def test_contar_tarefas(conexao: sqlite3.Connection) -> None:
    assert contar_tarefas(conexao) == 0
    adicionar_tarefa(conexao, "Uma")
    adicionar_tarefa(conexao, "Duas")
    assert contar_tarefas(conexao) == 2
