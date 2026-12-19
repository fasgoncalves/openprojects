"""
Ponto de entrada do Gestor de Senhas.

Executa a aplicação web com NiceGUI.
"""

import os
from gestor_de_tarefas.ui import app


def main() -> None:
    """
    Inicia a aplicação da interface gráfica.
    
    Configura o servidor NiceGUI com título e porta.
    """
    port = int(os.environ.get("PORT", "8080"))
    app.run(
        title="Gestor de Senhas Seguro",
        port=port,
        reload=False,
        show=False
    )


if __name__ in {"__main__", "__mp_main__"}:
    main()
