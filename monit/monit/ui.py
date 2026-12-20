"""Interface web do Monit construída com NiceGUI."""

import logging
from typing import Any

from nicegui import ui

from monit.configuracao import INTERVAL
from monit.metricas import obter_recolhedor

logger = logging.getLogger(__name__)


@ui.page("/")
def pagina_principal() -> None:
    """Dashboard principal com métricas em tempo real."""
    ui.label("Monit — Monitor de Sistema").classes("text-h4 text-white")

    recolhedor = obter_recolhedor()
    recolhedor.recolher()

    with ui.row().classes("w-full gap-4 flex-wrap"):
        with ui.card().classes("flex-1 min-w-[280px] bg-gray-800 text-white"):
            ui.label("CPU").classes("text-h6")
            cpu_global_label = ui.label("0%")
            ui.linear_progress(value=0).classes("w-full")
            ui.label("Load average: 0.00 / 0.00 / 0.00").classes("text-sm text-gray-300")

        with ui.card().classes("flex-1 min-w-[280px] bg-gray-800 text-white"):
            ui.label("Memória RAM").classes("text-h6")
            mem_label = ui.label("0%")
            ui.linear_progress(value=0).classes("w-full")
            ui.label("0 / 0 GB").classes("text-sm text-gray-300")

        with ui.card().classes("flex-1 min-w-[280px] bg-gray-800 text-white"):
            ui.label("Swap").classes("text-h6")
            swap_label = ui.label("0%")
            ui.linear_progress(value=0).classes("w-full")
            ui.label("0 / 0 GB").classes("text-sm text-gray-300")

    with ui.card().classes("w-full bg-gray-800 text-white"):
        ui.label("Utilização de CPU ao longo do tempo").classes("text-h6")
        cpu_chart = ui.echart({
            "xAxis": {"type": "category", "data": []},
            "yAxis": {"type": "value", "max": 100},
            "series": [{"type": "line", "data": [], "smooth": True}],
        }).classes("w-full h-64")

    with ui.card().classes("w-full bg-gray-800 text-white"):
        ui.label("Memória ao longo do tempo").classes("text-h6")
        mem_chart = ui.echart({
            "xAxis": {"type": "category", "data": []},
            "yAxis": {"type": "value", "max": 100},
            "series": [{"type": "line", "data": [], "smooth": True}],
        }).classes("w-full h-64")

    with ui.card().classes("w-full bg-gray-800 text-white"):
        ui.label("Rede").classes("text-h6")
        rede_table = ui.table(
            columns=[
                {"name": "interface", "label": "Interface", "field": "interface"},
                {"name": "rececao", "label": "Receção (KB/s)", "field": "rececao"},
                {"name": "transmissao", "label": "Transmissão (KB/s)", "field": "transmissao"},
            ],
            rows=[],
            row_key="interface",
        ).classes("w-full")

    with ui.card().classes("w-full bg-gray-800 text-white"):
        ui.label("Informação do Sistema").classes("text-h6")
        info_label = ui.label("").classes("text-sm text-gray-300")

    def _atualizar() -> None:
        """Atualiza os widgets com as métricas mais recentes."""
        try:
            amostra = recolhedor.recolher()
            historico = recolhedor.historico()
            info = recolhedor.info_sistema()

            cpu_global_label.text = f"{amostra.cpu_global:.1f}%"
            cpu_global_label.parent.children[1].value = amostra.cpu_global / 100
            cpu_global_label.parent.children[2].text = (
                f"Load average: {amostra.load_1:.2f} / {amostra.load_5:.2f} / {amostra.load_15:.2f}"
            )

            mem_gb = amostra.mem_total / (1024 ** 3)
            mem_util_gb = amostra.mem_utilizada / (1024 ** 3)
            mem_label.text = f"{amostra.mem_percent:.1f}%"
            mem_label.parent.children[1].value = amostra.mem_percent / 100
            mem_label.parent.children[2].text = f"{mem_util_gb:.1f} / {mem_gb:.1f} GB"

            swap_gb = amostra.swap_total / (1024 ** 3)
            swap_util_gb = amostra.swap_utilizada / (1024 ** 3)
            swap_label.text = f"{amostra.swap_percent:.1f}%"
            swap_label.parent.children[1].value = amostra.swap_percent / 100
            swap_label.parent.children[2].text = f"{swap_util_gb:.1f} / {swap_gb:.1f} GB"

            timestamps = [f"{a.instante:.0f}" for a in historico]
            cpu_dados = [a.cpu_global for a in historico]
            mem_dados = [a.mem_percent for a in historico]

            cpu_chart.options["xAxis"]["data"] = timestamps
            cpu_chart.options["series"][0]["data"] = cpu_dados
            cpu_chart.update()

            mem_chart.options["xAxis"]["data"] = timestamps
            mem_chart.options["series"][0]["data"] = mem_dados
            mem_chart.update()

            linhas_rede = []
            for nome, dados in amostra.rede.items():
                linhas_rede.append({
                    "interface": nome,
                    "rececao": f"{dados['vel_rececao'] / 1024:.1f}",
                    "transmissao": f"{dados['vel_transmissao'] / 1024:.1f}",
                })
            rede_table.rows = linhas_rede
            rede_table.update()

            uptime_min = info["uptime"] / 60
            info_label.text = (
                f"Hostname: {info['hostname']}\n"
                f"SO: {info['sistema_operativo']} {info['kernel']}\n"
                f"Uptime: {uptime_min:.0f} min\n"
                f"Processos: {info['processos']}"
            )
        except Exception as exc:
            logger.exception("Erro ao atualizar métricas")
            ui.notify(f"Erro ao atualizar: {exc}", type="negative")

    ui.timer(INTERVAL, _atualizar)
    _atualizar()
