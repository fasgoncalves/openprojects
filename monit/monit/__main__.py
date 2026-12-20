"""Ponto de entrada da aplicação Monit."""

import logging

from nicegui import ui

from monit.configuracao import HOST, PORT


def main() -> None:
    """Inicia o servidor web."""
    logging.basicConfig(level=logging.INFO)
    logger = logging.getLogger(__name__)
    logger.info("A iniciar Monit em %s:%d", HOST, PORT)

    import monit.ui  # noqa: F401

    ui.run(
        title="Monit",
        host=HOST,
        port=PORT,
        reload=False,
        show=False,
    )


if __name__ in {"__main__", "__mp_main__"}:
    main()
