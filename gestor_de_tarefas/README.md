# Gestor de Senhas Seguro

Uma aplicação web em Python para gestão segura de senhas, desenvolvida com NiceGUI e criptografia AES-256-GCM.

## Funcionalidades

- Adicionar novas senhas com observações opcionais
- Visualizar senhas armazenadas em tabela
- Exibir senha individualmente ao clicar no botão "Mostrar Senha"
- Excluir senhas do sistema
- Criptografia de ponta a ponta para todas as senhas
- Persistência de dados em SQLite
- Autenticação básica via sessão

## Instalação

1. Crie um ambiente virtual:
   ```bash
   python -m venv .venv
   source .venv/bin/activate  # Windows: .venv\Scripts\activate
   ```

2. Instale as dependências:
   ```bash
   pip install -e ".[dev]"
   ```

3. Configure variáveis de ambiente (opcional):
   - `PORT`: Porta do servidor (padrão: 8080)
   - `MASTER_KEY`: Chave mestra para criptografia (opcional)

## Uso

### Iniciar a Aplicação

```bash
python -m gestor_de_tarefas
```

A aplicação abrirá automaticamente no navegador na porta configurada.

### Adicionar Senha

1. Acesse a página inicial
2. Preencha o nome de usuário e senha
3. Opcionalmente, adicione observações
4. Clique em "Adicionar Senha"

### Visualizar Senhas

- A tabela exibe todas as senhas armazenadas
- Clique no botão "Mostrar Senha" para visualizar a senha
- Clique no botão "Excluir Senha" para remover a senha do sistema

## Configuração

### Variáveis de Ambiente

| Variável | Descrição | Padrão |
|----------|-----------|--------|
| PORT | Porta do servidor | 8080 |
| MASTER_KEY | Chave mestra para criptografia | N/A |

### Exemplo de .env

```bash
PORT=8080
MASTER_KEY=my_secure_key_here
```

## Testes

Para rodar os testes unitários:

```bash
pytest tests/
```

Os testes verificam funcionalidades de criptografia, persistência e interface gráfica sem iniciar o servidor.

## Estrutura do Projeto

```
gestor_de_tarefas/
├── __init__.py          # Versão e metadados
├── __main__.py          # Ponto de entrada
├── config.py            # Configurações do sistema
├── core.py              # Lógica central (criptografia)
├── database.py          # Persistência em SQLite
└── ui.py                # Interface gráfica com NiceGUI
tests/
├── test_core.py         # Testes para core.py
├── test_database.py     # Testes para database.py
└── test_ui.py           # Testes para ui.py
```
