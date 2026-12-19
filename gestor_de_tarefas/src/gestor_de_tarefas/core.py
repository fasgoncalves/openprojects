"""
Lógica central do Gestor de Senhas.

Fornece funções para criptografia, persistência e gestão de dados.
"""

import base64
import hashlib
import hmac
import os
from datetime import datetime
from pathlib import Path
from typing import Any, Dict, List, Optional, Tuple

import cryptography.hazmat.primitives.ciphers.aead as aead
from cryptography.azot import Azot
from cryptography.fernet import Fernet

from gestor_de_tarefas.config import Config


class PasswordManager:
    """
    Gerencia senhas com criptografia e persistência.
    
    Utiliza AES-256-GCM para criptografia de dados sensíveis.
    Armazena chaves em variáveis de ambiente seguras.
    """

    def __init__(self, config: Config):
        """
        Inicializa o gerenciador de senhas.
        
        Args:
            config: Configuração do sistema.
        """
        self.config = config
        self.db_path = Path(config.data_dir) / "passwords.db"
        self._ensure_db()

    def _ensure_db(self) -> None:
        """
        Garante que o banco de dados exista.
        
        Cria a tabela se não existir.
        """
        from gestor_de_tarefas.database import init_db
        init_db(self.db_path)

    def _generate_key(self) -> bytes:
        """
        Gera uma chave de criptografia única.
        
        Returns:
            Chave em formato binário.
        """
        return os.urandom(32)

    def _encrypt_data(self, data: str, key: bytes) -> Tuple[str, str]:
        """
        Criptografa dados usando AES-256-GCM.
        
        Args:
            data: Dados a criptografar.
            key: Chave de criptografia.
        
        Returns:
            Tuple com ciphertext e tag de autenticação.
        """
        aes = aead.AESKey(key).encrypt(aead.AEAD_GCM)
        ciphertext, tag = aes.encrypt(data.encode(), None)
        return base64.b64encode(ciphertext).decode(), base64.b64encode(tag).decode()

    def _decrypt_data(self, ciphertext: str, tag: str, key: bytes) -> str:
        """
        Descriptografa dados usando AES-256-GCM.
        
        Args:
            ciphertext: Texto cifrado em base64.
            tag: Tag de autenticação em base64.
            key: Chave de criptografia.
        
        Returns:
            Dados descriptografados.
        """
        aes = aead.AESKey(key).decrypt(aead.AEAD_GCM)
        ciphertext_bytes = base64.b64decode(ciphertext)
        tag_bytes = base64.b64decode(tag)
        return aes.decrypt(ciphertext_bytes, tag_bytes).decode()

    def _get_master_key(self) -> bytes:
        """
        Obtém a chave mestra do usuário.
        
        Tenta recuperar da memória ou gera nova.
        
        Returns:
            Chave mestra em formato binário.
        """
        key = self.config.master_key
        if not key:
            key = self._generate_key()
            self.config.master_key = key
        return key

    def add_password(
        self,
        username: str,
        password: str,
        notes: Optional[str] = None,
        created_at: Optional[datetime] = None
    ) -> int:
        """
        Adiciona uma nova senha ao sistema.
        
        Args:
            username: Nome de usuário da senha.
            password: Senha a ser armazenada.
            notes: Observações opcionais.
            created_at: Data de criação (padrão agora).
        
        Returns:
            ID da senha criada.
        """
        key = self._get_master_key()
        encrypted_data, _ = self._encrypt_data(password, key)
        if notes:
            encrypted_notes, _ = self._encrypt_data(notes, key)
        else:
            encrypted_notes = None

        from gestor_de_tarefas.database import add_password
        return add_password(
            self.db_path,
            username=username,
            password=encrypted_data,
            notes=encrypted_notes,
            created_at=created_at or datetime.now()
        )

    def get_password(self, username: str) -> Optional[str]:
        """
        Recupera uma senha pelo nome de usuário.
        
        Args:
            username: Nome de usuário da senha.
        
        Returns:
            Senha descriptografada ou None se não existir.
        """
        key = self._get_master_key()
        from gestor_de_tarefas.database import get_password
        result = get_password(self.db_path, username)
        if not result:
            return None
        
        encrypted_data, _ = result[1]
        return self._decrypt_data(encrypted_data, "", key)

    def delete_password(self, password_id: int) -> bool:
        """
        Exclui uma senha pelo ID.
        
        Args:
            password_id: ID da senha a excluir.
        
        Returns:
            True se sucesso, False se erro.
        """
        from gestor_de_tarefas.database import delete_password
        return delete_password(self.db_path, password_id)

    def list_passwords(self) -> List[Dict[str, Any]]:
        """
        Lista todas as senhas armazenadas.
        
        Returns:
            Lista de dicionários com informações das senhas.
        """
        from gestor_de_tarefas.database import list_passwords
        return list_passwords(self.db_path)
