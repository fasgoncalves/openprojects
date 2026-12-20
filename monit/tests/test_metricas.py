"""Testes para o módulo de recolha de métricas."""

from unittest.mock import MagicMock, patch

import pytest

from monit.metricas import Recolhedor


@pytest.fixture
def mock_psutil(monkeypatch: "pytest.MonkeyPatch") -> MagicMock:
    """Cria um mock de psutil para os testes."""
    mock = MagicMock()
    mock.cpu_percent.return_value = 42.5
    mock.virtual_memory.return_value = MagicMock(
        total=16 * 1024 ** 3,
        used=8 * 1024 ** 3,
        available=6 * 1024 ** 3,
        free=4 * 1024 ** 3,
        cached=2 * 1024 ** 3,
        buffers=1 * 1024 ** 3,
        percent=50.0,
    )
    mock.swap_memory.return_value = MagicMock(
        total=4 * 1024 ** 3,
        used=1 * 1024 ** 3,
        free=3 * 1024 ** 3,
        percent=25.0,
    )
    mock.net_io_counters.return_value = {
        "eth0": MagicMock(bytes_sent=1000, bytes_recv=2000),
    }
    mock.boot_time.return_value = 0
    mock.process_iter.return_value = iter([MagicMock(pid=1)])
    monkeypatch.setattr("monit.metricas.psutil", mock)
    return mock


def test_recolher_amostra(mock_psutil: MagicMock) -> None:
    """Verifica que a recolha devolve uma amostra válida."""
    recolhedor = Recolhedor(max_amostras=10)
    amostra = recolhedor.recolher()
    assert amostra.cpu_global == 42.5
    assert amostra.mem_percent == 50.0
    assert amostra.swap_percent == 25.0
    assert "eth0" in amostra.rede


def test_historico_limitado(mock_psutil: MagicMock) -> None:
    """Verifica que o histórico não excede o limite."""
    recolhedor = Recolhedor(max_amostras=5)
    for _ in range(10):
        recolhedor.recolher()
    assert len(recolhedor.historico()) == 5


def test_info_sistema(mock_psutil: MagicMock) -> None:
    """Verifica que a informação do sistema é devolvida."""
    recolhedor = Recolhedor()
    info = recolhedor.info_sistema()
    assert "hostname" in info
    assert "uptime" in info
    assert "processos" in info
