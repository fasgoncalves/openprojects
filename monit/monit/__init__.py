"""Pacote Monitora: registo de tarefas com interface web."""

import sys
from pathlib import Path

# Garante que o diretório src/ está no path para importar monit corretamente
_src = Path(__file__).resolve().parent.parent
if str(_src) not in sys.path:
    sys.path.insert(0, str(_src))

__version__ = "1.0.0"
