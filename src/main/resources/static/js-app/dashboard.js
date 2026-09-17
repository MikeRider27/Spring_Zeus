document.addEventListener('DOMContentLoaded', async () => {
	let resumen;
	try {
		resumen = await GZ.api('/dashboard/resumen');
	} catch (e) {
		GZ.toast(e.message, 'danger');
		return;
	}

	document.getElementById('statVentasHoy').textContent = 'Gs. ' + GZ.money(resumen.ventasHoy);
	document.getElementById('statComprasHoy').textContent = 'Gs. ' + GZ.money(resumen.comprasHoy);
	document.getElementById('statProductos').textContent = resumen.cantidadProductos;
	document.getElementById('statStockBajo').textContent = resumen.productosStockBajo.length;

	const tbody = document.getElementById('tablaStockBajo');
	tbody.innerHTML = '';
	if (resumen.productosStockBajo.length === 0) {
		tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted">Sin alertas de stock</td></tr>';
	} else {
		resumen.productosStockBajo.forEach((p) => {
			const tr = document.createElement('tr');
			tr.innerHTML = `<td>${p.codigo}</td><td>${p.nombre}</td><td class="text-end">${p.stock}</td>`;
			tbody.appendChild(tr);
		});
	}

	function waitForChart() {
		if (typeof window.Chart !== 'undefined') {
			const ctx = document.getElementById('chartVentasMes');
			new window.Chart(ctx, {
				type: 'line',
				data: {
					labels: resumen.ventasPorMes.map((p) => p.mes),
					datasets: [
						{
							label: 'Ventas',
							data: resumen.ventasPorMes.map((p) => p.total),
							borderColor: '#1ABB9C',
							backgroundColor: 'rgba(26,187,156,0.15)',
							tension: 0.3,
							fill: true,
						},
					],
				},
				options: {
					responsive: true,
					plugins: { legend: { display: false } },
					scales: { y: { beginAtZero: true } },
				},
			});
		} else {
			setTimeout(waitForChart, 50);
		}
	}
	waitForChart();
});
