"""Ponto de entrada da aplicação Monitora."""

import logging
import os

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
