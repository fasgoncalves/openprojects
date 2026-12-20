# Monit

Monit é uma aplicação web de monitorização de recursos do sistema em tempo real, construída com Python, NiceGUI e psutil. Destina-se a servidores Ubuntu Linux e apresenta métricas de CPU, memória, rede e informação do sistema num dashboard moderno com tema escuro.

## Funcionalidades

- **CPU**: utilização global e por núcleo, load average, gráfico temporal
- **Memória**: RAM total, utilizada, disponível, livre, cache, buffers, swap, percentagens, gráficos temporais
- **Rede**: interfaces de rede, endereços IP, velocidades instantâneas, contadores acumulados, gráficos por interface
- **Sistema**: hostname, sistema operativo, kernel, uptime, número de processos
- Dashboard responsivo com tema escuro, cartões informativos, indicadores de utilização e gráficos dinâmicos
- Atualização automática a cada segundo (configurável)
- Histórico circular em memória de 300 amostras
- Sem base de dados, sem dados simulados, sem privilégios root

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

### Para verificar o projeto

```bash
bash executar.sh verificar
```

### Manualmente

```bash
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
python -m monit
```

A aplicação fica disponível em `http://127.0.0.1:8095`.

## Configuração

A configuração é lida do ficheiro `.config` e de variáveis de ambiente.

| Variável | Descrição | Valor por omissão |
|----------|-----------|-------------------|
| `MONIT_HOST` | Endereço de escuta | `127.0.0.1` |
| `MONIT_PORT` | Porta HTTP | `8095` |
| `MONIT_INTERVAL` | Intervalo de atualização (segundos) | `1` |

Exemplo de ficheiro `.config`:

```
host=127.0.0.1
port=8095
interval=1
```

Para permitir acesso pela rede local, defina `host=0.0.0.0`.

## Estrutura do projeto

```
src/monit/
    __init__.py
    __main__.py
    configuracao.py
    metricas.py
    ui.py
tests/
    test_configuracao.py
    test_metricas.py
```

## Requisitos

- Python 3.10 ou superior
- NiceGUI (instalado automaticamente)
- psutil (instalado automaticamente)

Documentação técnica (pedidos, arquitetura e ficheiros): [PROJETO.md](PROJETO.md).
