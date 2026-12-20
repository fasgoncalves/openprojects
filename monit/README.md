# Monitora

Monitora é uma aplicação web simples para registar e gerir tarefas. Permite adicionar, listar, concluir e apagar tarefas, com persistência em SQLite.

## Funcionalidades

- Adição de tarefas com título e descrição
- Listagem de todas as tarefas ou apenas as pendentes
- Marcação de tarefas como concluídas
- Apagamento de tarefas
- Interface web construída com NiceGUI
- Configuração por variáveis de ambiente

## Como executar

### Com o script de arranque

```bash
bash executar.sh
```

Este script cria um ambiente virtual, instala as dependências e inicia a aplicação.

### Para executar os testes

```bash
bash executar.sh testes
```

### Manualmente

```bash
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
python -m monit
```

A aplicação fica disponível em `http://localhost:8080`.

## Configuração

| Variável | Descrição | Valor por omissão |
|----------|-----------|-------------------|
| `MONIT_DB_PATH` | Caminho para a base de dados SQLite | `data/monit.db` |
| `MONIT_PORT` | Porta HTTP do servidor | `8080` |
| `MONIT_LOG_LEVEL` | Nível de registo (DEBUG, INFO, WARNING, ERROR) | `INFO` |

Exemplo de ficheiro `.env`:

```env
MONIT_DB_PATH=data/monit.db
MONIT_PORT=8080
MONIT_LOG_LEVEL=INFO
```

## Estrutura do projecto

```
src/monit/
    __init__.py
    __main__.py
    config.py
    dados.py
    ui.py
tests/
    test_config.py
    test_dados.py
```

## Requisitos

- Python 3.10 ou superior
- NiceGUI (instalado automaticamente)
