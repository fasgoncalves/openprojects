"""Ponto de entrada da aplicação Monitora."""

import logging
import os
import sys
from pathlib import Path

# Garante que o diretório src/ está no path para importar monit corretamente
_src = Path(__file__).resolve().parent.parent
if str(_src) not in sys.path:
    sys.path.insert(0, str(_src))

from nicegui import ui

from monit.config import carregar_config


def main() -> None:
    """Inicia o servidor web."""
    cfg = carregar_config()
    logging.basicConfig(level=cfg.log_level)
    logger = logging.getLogger(__name__)
    logger.info("A iniciar Monitora na porta %d", cfg.port)

    # Importa o módulo de interface para registar as páginas.
    import monit.ui  # noqa: F401

    ui.run(
        title="Monitora",
        port=cfg.port,
        reload=False,
        show=False,
    )


if __name__ in {"__main__", "__mp_main__"}:
    main()
