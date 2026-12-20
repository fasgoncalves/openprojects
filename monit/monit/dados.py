"""Camada de dados: operações sobre a base de dados SQLite."""

import sqlite3
from dataclasses import dataclass
from datetime import datetime
from pathlib import Path
from typing import List, Optional


@dataclass
class Tarefa:
    """Representa uma tarefa registada."""

    id: int
    titulo: str
    descricao: str
    concluida: bool
    criada_em: str


def _criar_lixo(conexao: sqlite3.Connection) -> None:
    """Cria as tabelas se ainda não existirem."""
    conexao.execute(
        """
        CREATE TABLE IF NOT EXISTS tarefas (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            titulo TEXT NOT NULL,
            descricao TEXT NOT NULL DEFAULT '',
            concluida INTEGER NOT NULL DEFAULT 0,
            criada_em TEXT NOT NULL
        )
        """
    )
    conexao.commit()


def abrir_base(caminho: Path) -> sqlite3.Connection:
    """Abre a base de dados e garante o esquema."""
    caminho.parent.mkdir(parents=True, exist_ok=True)
    conexao = sqlite3.connect(str(caminho))
    conexao.row_factory = sqlite3.Row
    _criar_lixo(conexao)
    return conexao


def adicionar_tarefa(conexao: sqlite3.Connection, titulo: str, descricao: str = "") -> Tarefa:
    """Insere uma nova tarefa e devolve o objecto criado."""
    if not titulo.strip():
        raise ValueError("O título não pode estar vazio.")
    agora = datetime.now().isoformat()
    cursor = conexao.execute(
        "INSERT INTO tarefas (titulo, descricao, concluida, criada_em) VALUES (?, ?, 0, ?)",
        (titulo.strip(), descricao.strip(), agora),
    )
    conexao.commit()
    return Tarefa(
        id=cursor.lastrowid,
        titulo=titulo.strip(),
        descricao=descricao.strip(),
        concluida=False,
        criada_em=agora,
    )


def listar_tarefas(conexao: sqlite3.Connection, apenas_pendentes: bool = False) -> List[Tarefa]:
    """Devolve a lista de tarefas, opcionalmente apenas as pendentes."""
    if apenas_pendentes:
        linhas = conexao.execute(
            "SELECT * FROM tarefas WHERE concluida = 0 ORDER BY criada_em DESC"
        ).fetchall()
    else:
        linhas = conexao.execute("SELECT * FROM tarefas ORDER BY criada_em DESC").fetchall()
    return [
        Tarefa(
            id=linha["id"],
            titulo=linha["titulo"],
            descricao=linha["descricao"],
            concluida=bool(linha["concluida"]),
            criada_em=linha["criada_em"],
        )
        for linha in linhas
    ]


def marcar_concluida(conexao: sqlite3.Connection, tarefa_id: int) -> bool:
    """Marca uma tarefa como concluída. Devolve True se a linha foi afectada."""
    cursor = conexao.execute("UPDATE tarefas SET concluida = 1 WHERE id = ?", (tarefa_id,))
    conexao.commit()
    return cursor.rowcount > 0


def apagar_tarefa(conexao: sqlite3.Connection, tarefa_id: int) -> bool:
    """Apaga uma tarefa. Devolve True se a linha foi afectada."""
    cursor = conexao.execute("DELETE FROM tarefas WHERE id = ?", (tarefa_id,))
    conexao.commit()
    return cursor.rowcount > 0


def contar_tarefas(conexao: sqlite3.Connection) -> int:
    """Devolve o número total de tarefas."""
    linha = conexao.execute("SELECT COUNT(*) AS n FROM tarefas").fetchone()
    return int(linha["n"])
