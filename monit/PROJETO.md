# Monitora: documentação do projeto

Gerado pelo PyForja ao exportar a versão 0.1.3 · Interface web (NiceGUI) · Python 3.10 ou mais recente.

## Pedidos efetuados

- **v1** (2026-12-20 14:59): Criei o projecto Monitora: um registo de tarefas com interface web NiceGUI, persistência em SQLite, configuração por variáveis de ambiente e testes pytest para a lógica de negócio.
- **v2** (2026-12-20 15:40): Corrige estes erros sem perder o comportamento pedido. Atualiza os testes se estiverem errados. _(incompleta)_
- **v3** (2026-12-20 17:15): Monit — System Monitor v1.0.0 Desenvolver uma aplicação web denominada Monit, utilizando Python, NiceGUI e psutil, destinada à monitorização em tempo real dos recursos de um servidor Ubuntu Linux. Requisitos funcionais 1. CPU Utilização global do processador. Utilização individual de cada CPU lógico. Deteção automática do número de CPUs. Load average de 1, 5 e 15 minutos. Gráfico temporal de utilização. 2. Memória Memória RAM total, utilizada, disponível e livre. Cache e buffers. Memória Swap total, utilizada e livre. Percentagens de utilização. Gráficos temporais. 3. Rede Deteção automática …
  Resultado: Substituí a aplicação de tarefas por um monitor de sistema em tempo real (Monit) com NiceGUI e psutil: recolha centralizada de métricas (CPU, memória, rede, sistema) com histórico circular de 300 amostras, dashboard escuro responsivo com gráficos ECharts e atualização automática. Mantive a configura

## Arquitetura

Interface web com NiceGUI: as páginas são funções @ui.page e a lógica fica em módulos sem NiceGUI, testados com pytest.

- Arranque: `bash executar.sh` (ou `python -m monit`), que corre `monit/__main__.py`.
- O pacote `monit/` está na raiz do projeto; não é preciso instalar o projeto (nem `pip install -e`).
- Configuração: o ficheiro `.config` é lido por `monit/configuracao.py`, que define HOST, PORT e INTERVAL; as variáveis de ambiente com os mesmos nomes ganham ao ficheiro.
- Dependências: `nicegui>=3.0`, `psutil>=5.9`.
- Desenvolvimento: `pytest>=8.0`.
- Verificação: `bash executar.sh verificar` corre `compileall`, `pytest -q` e `pip check` e guarda tudo em `verificacao.txt`.

Ligações entre módulos (quem importa quem):

```
monit.__main__ → monit.configuracao, monit.ui
monit.ui → monit.configuracao, monit.metricas
tests.test_configuracao → monit.configuracao
tests.test_metricas → monit.metricas
```

Estrutura:

```
.config
.env.example
.gitignore
PROJETO.md
README.md
executar.bat
executar.sh
pyproject.toml
requirements-dev.txt
requirements.txt
monit/
    __init__.py
    __main__.py
    configuracao.py
    metricas.py
    ui.py
tests/
    test_configuracao.py
    test_metricas.py
```

## Ficheiros

| Ficheiro | O que faz | Linhas |
|---|---|---:|
| `PROJETO.md` | Este documento: pedidos, arquitetura e ficheiros (gerado pelo PyForja ao exportar). |  |
| `README.md` | Apresentação do projeto e instruções de uso (escrito pelo modelo). | 89 |
| `monit/__init__.py` | Pacote Monit: monitorização de recursos do sistema em tempo real. | 3 |
| `monit/__main__.py` | Ponto de entrada da aplicação Monit. Define: main. | 28 |
| `monit/configuracao.py` | Lê o .config e as variáveis de ambiente; define HOST, PORT e INTERVAL (escrito pelo PyForja). | 40 |
| `monit/metricas.py` | Recolha de métricas do sistema com histórico circular em memória. Define: classe Amostra, classe Recolhedor, obter_recolhedor. | 152 |
| `monit/ui.py` | Interface web do Monit construída com NiceGUI. Define: pagina_principal. | 132 |
| `tests/test_configuracao.py` | Testes para o módulo de configuração. 2 testes: test_configuracao_valores_por_omissao, test_configuracao_variaveis_ambiente. | 36 |
| `tests/test_metricas.py` | Testes para o módulo de recolha de métricas. 3 testes: test_recolher_amostra, test_historico_limitado, test_info_sistema. | 63 |
| `.config` | Configuração editável: host=, port= e, quando há atualizações periódicas, interval=. | 9 |
| `.env.example` | Exemplo das variáveis de ambiente (copiar para .env). | 4 |
| `.gitignore` | Ficheiros que o Git ignora (.venv, caches, bases de dados, verificacao.txt). | 17 |
| `executar.bat` | Windows: o mesmo que o executar.sh. | 56 |
| `executar.sh` | Linux/macOS: cria o .venv, instala as dependências e arranca; também testes, verificar e reinstalar. | 80 |
| `pyproject.toml` | Metadados do projeto, dependências e configuração das ferramentas (pytest e outras). | 35 |
| `requirements-dev.txt` | Dependências de desenvolvimento (pytest e afins) para testes e verificação. | 2 |
| `requirements.txt` | Dependências de execução, instaladas pelo executar.sh. | 3 |
