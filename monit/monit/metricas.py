"""Recolha de métricas do sistema com histórico circular em memória."""

import logging
import os
import platform
import time
from collections import deque
from dataclasses import dataclass, field
from typing import Any, Deque

import psutil

logger = logging.getLogger(__name__)

MAX_AMOSTRAS = 300


@dataclass
class Amostra:
    """Uma amostra de métricas num instante."""

    instante: float
    cpu_global: float
    cpu_por_nucleo: list[float]
    load_1: float
    load_5: float
    load_15: float
    mem_total: int
    mem_utilizada: int
    mem_disponivel: int
    mem_livre: int
    mem_cache: int
    mem_buffers: int
    mem_percent: float
    swap_total: int
    swap_utilizada: int
    swap_livre: int
    swap_percent: float
    rede: dict[str, dict[str, Any]] = field(default_factory=dict)


class Recolhedor:
    """Recolhe métricas do sistema e mantém um histórico circular."""

    def __init__(self, max_amostras: int = MAX_AMOSTRAS) -> None:
        self._max_amostras = max_amostras
        self._historico: Deque[Amostra] = deque(maxlen=max_amostras)
        self._ultima_rede: dict[str, tuple[float, int, int]] = {}
        self._ultima_leitura: float = 0.0
        self._cpu_prima = psutil.cpu_percent(interval=None)
        self._mem_prima = psutil.virtual_memory()
        self._swap_prima = psutil.swap_memory()
        self._rede_prima = self._ler_rede()
        self._ultima_leitura = time.monotonic()

    def _ler_rede(self) -> dict[str, dict[str, int]]:
        """Lê os contadores de tráfego de todas as interfaces."""
        resultado: dict[str, dict[str, int]] = {}
        for nome, dados in psutil.net_io_counters(pernic=True).items():
            resultado[nome] = {
                "bytes_enviados": dados.bytes_sent,
                "bytes_recebidos": dados.bytes_recv,
            }
        return resultado

    def _calcular_velocidades(
        self, atual: dict[str, dict[str, int]], anterior: dict[str, dict[str, int]], dt: float
    ) -> dict[str, dict[str, Any]]:
        """Calcula as velocidades instantâneas por interface."""
        velocidades: dict[str, dict[str, Any]] = {}
        for nome, dados in atual.items():
            anterior_dados = anterior.get(nome)
            if anterior_dados is None or dt <= 0:
                velocidades[nome] = {"vel_rececao": 0.0, "vel_transmissao": 0.0}
                continue
            delta_env = max(0, dados["bytes_enviados"] - anterior_dados["bytes_enviados"])
            delta_rec = max(0, dados["bytes_recebidos"] - anterior_dados["bytes_recebidos"])
            velocidades[nome] = {
                "vel_rececao": delta_rec / dt,
                "vel_transmissao": delta_env / dt,
            }
        return velocidades

    def recolher(self) -> Amostra:
        """Recolhe uma nova amostra de métricas e atualiza o histórico."""
        agora = time.monotonic()
        dt = agora - self._ultima_leitura
        if dt <= 0:
            dt = 0.001

        cpu_global = psutil.cpu_percent(interval=None)
        cpu_por_nucleo = psutil.cpu_percent(percpu=True)
        try:
            load_1, load_5, load_15 = os.getloadavg()
        except OSError:
            load_1 = load_5 = load_15 = 0.0

        mem = psutil.virtual_memory()
        swap = psutil.swap_memory()
        rede_atual = self._ler_rede()
        velocidades = self._calcular_velocidades(rede_atual, self._rede_prima, dt)

        amostra = Amostra(
            instante=agora,
            cpu_global=cpu_global,
            cpu_por_nucleo=cpu_por_nucleo,
            load_1=load_1,
            load_5=load_5,
            load_15=load_15,
            mem_total=mem.total,
            mem_utilizada=mem.used,
            mem_disponivel=mem.available,
            mem_livre=mem.free,
            mem_cache=mem.cached,
            mem_buffers=mem.buffers,
            mem_percent=mem.percent,
            swap_total=swap.total,
            swap_utilizada=swap.used,
            swap_livre=swap.free,
            swap_percent=swap.percent,
            rede=velocidades,
        )

        self._historico.append(amostra)
        self._rede_prima = rede_atual
        self._ultima_leitura = agora
        return amostra

    def historico(self) -> list[Amostra]:
        """Devolve o histórico de amostras (mais antigas primeiro)."""
        return list(self._historico)

    def info_sistema(self) -> dict[str, Any]:
        """Devolve informação estática do sistema."""
        return {
            "hostname": platform.node(),
            "sistema_operativo": platform.system(),
            "kernel": platform.release(),
            "uptime": time.time() - psutil.boot_time(),
            "processos": len(list(psutil.process_iter(["pid"]))),
        }


_recolhedor: Recolhedor | None = None


def obter_recolhedor() -> Recolhedor:
    """Devolve o recolhedor partilhado (singleton)."""
    global _recolhedor
    if _recolhedor is None:
        _recolhedor = Recolhedor()
    return _recolhedor
