"""
Persistência de dados do Gestor de Senhas.

Gerencia operações com SQLite para armazenamento de senhas.
"""

import sqlite3
from datetime import datetime
from pathlib import Path
from typing import Any, Dict, List, Optional


def init_db(db_path: Path) -> None:
    """
        Inicializa o banco de dados.
        
        Args:
            db_path: Caminho para o arquivo do banco de dados.
        """
    conn = sqlite3.connect(str(db_path))
    cursor = conn.cursor()
    cursor.execute("""
        CREATE TABLE IF NOT EXISTS passwords (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            username TEXT NOT NULL UNIQUE,
            password_encrypted TEXT NOT NULL,
            notes_encrypted TEXT,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        )
    """)
    conn.commit()
    conn.close()


def add_password(
    db_path: Path,
    username: str,
    password_encrypted: str,
    notes_encrypted: Optional[str],
    created_at: Optional[datetime]
) -> int:
    """
        Adiciona uma nova senha ao banco de dados.
        
        Args:
            db_path: Caminho para o arquivo do banco de dados.
            username: Nome de usuário da senha.
            password_encrypted: Senha criptografada em base64.
            notes_encrypted: Observações criptografadas em base64.
            created_at: Data de criação.
        
        Returns:
            ID da senha criada.
        """
    conn = sqlite3.connect(str(db_path))
    cursor = conn.cursor()
    cursor.execute(
        "INSERT INTO passwords (username, password_encrypted, notes_encrypted, created_at) VALUES (?, ?, ?, ?)",
        (username, password_encrypted, notes_encrypted, created_at)
    )
    conn.commit()
    password_id = cursor.lastrowid
    conn.close()
    return password_id


def get_password(db_path: Path, username: str) -> Optional[Dict[str, Any]]:
    """
        Recupera uma senha pelo nome de usuário.
        
        Args:
            db_path: Caminho para o arquivo do banco de dados.
            username: Nome de usuário da senha.
        
        Returns:
            Dicionário com informações da senha ou None.
        """
    conn = sqlite3.connect(str(db_path))
    cursor = conn.cursor()
    cursor.execute(
        "SELECT id, username, password_encrypted, notes_encrypted, created_at FROM passwords WHERE username = ?",
        (username,)
    )
    row = cursor.fetchone()
    conn.close()
    if row:
        return {
            "id": row[0],
            "username": row[1],
            "password_encrypted": row[2],
            "notes_encrypted": row[3],
            "created_at": row[4]
        }
    return None


def delete_password(db_path: Path, password_id: int) -> bool:
    """
        Exclui uma senha pelo ID.
        
        Args:
            db_path: Caminho para o arquivo do banco de dados.
            password_id: ID da senha a excluir.
        
        Returns:
            True se sucesso, False se erro.
        """
    conn = sqlite3.connect(str(db_path))
    cursor = conn.cursor()
    cursor.execute("DELETE FROM passwords WHERE id = ?", (password_id,))
    rows_affected = cursor.rowcount
    conn.commit()
    conn.close()
    return rows_affected > 0


def list_passwords(db_path: Path) -> List[Dict[str, Any]]:
    """
        Lista todas as senhas armazenadas.
        
        Args:
            db_path: Caminho para o arquivo do banco de dados.
        
        Returns:
            Lista de dicionários com informações das senhas.
        """
    conn = sqlite3.connect(str(db_path))
    cursor = conn.cursor()
    cursor.execute(
        "SELECT id, username, password_encrypted, notes_encrypted, created_at FROM passwords ORDER BY created_at DESC"
    )
    rows = cursor.fetchall()
    conn.close()
    return [
        {
            "id": row[0],
            "username": row[1],
            "password_encrypted": row[2],
            "notes_encrypted": row[3],
            "created_at": row[4]
        }
        for row in rows
    ]
