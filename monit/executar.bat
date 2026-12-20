@echo off
rem Monitora: cria o ambiente, instala as dependencias e arranca.
rem   executar.bat           arranca
rem   executar.bat testes    corre os testes (pytest)
setlocal
cd /d "%~dp0"
set "PY=python"
where py >nul 2>nul && set "PY=py -3"
%PY% -c "import sys; sys.exit(0 if sys.version_info >= (3, 10) else 1)"
if errorlevel 1 (
    echo ERRO: este projeto precisa do Python 3.10 ou mais recente. Instala-o de https://www.python.org/downloads/
    exit /b 1
)
if not exist .venv\Scripts\python.exe (
    echo A criar o ambiente virtual .venv...
    %PY% -m venv .venv
    if errorlevel 1 (
        echo ERRO: nao foi possivel criar o ambiente virtual.
        exit /b 1
    )
)
fc /b requirements.txt .venv\requisitos.txt >nul 2>nul
if errorlevel 1 (
    echo A instalar as dependencias...
    .venv\Scripts\python.exe -m pip install --disable-pip-version-check -r requirements.txt
    if errorlevel 1 (
        echo ERRO: o pip nao conseguiu instalar as dependencias. Confirma a ligacao a https://pypi.org
        exit /b 1
    )
    copy /y requirements.txt .venv\requisitos.txt >nul
)
if /i "%~1"=="testes" (
    .venv\Scripts\python.exe -m pip install --disable-pip-version-check -q -r requirements-dev.txt
    .venv\Scripts\python.exe -m pytest
    exit /b %errorlevel%
)
.venv\Scripts\python.exe -m monit %*
