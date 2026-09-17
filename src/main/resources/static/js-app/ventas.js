document.addEventListener('gz:ready', () => {
	const tbody = document.querySelector('#tablaVentas tbody');
	const modalEl = document.getElementById('modalVenta');
	const modal = new bootstrap.Modal(modalEl);
	const detalleModal = new bootstrap.Modal(document.getElementById('modalDetalleVenta'));
	const form = document.getElementById('formVenta');
	const selectCliente = document.getElementById('ventaCliente');
	const lineasBody = document.querySelector('#tablaDetalleVenta tbody');

	let productos = [];

	function estadoBadge(estado) {
		return estado === 'ANULADA' ? '<span class="badge bg-secondary">Anulada</span>' : '<span class="badge bg-success">Completada</span>';
	}

	async function cargar() {
		let ventas;
		try {
			ventas = await GZ.api('/ventas');
		} catch (err) {
			GZ.toast(err.message, 'danger');
			return;
		}
		tbody.innerHTML = '';
		ventas.forEach((v) => {
			const tr = document.createElement('tr');
			tr.innerHTML =
				'<td>' + v.id + '</td>' +
				'<td>' + new Date(v.fecha).toLocaleString('es-PY') + '</td>' +
				'<td>' + GZ.esc(v.cliente ? v.cliente.nombre : '') + '</td>' +
				'<td>' + GZ.esc(v.usuario ? v.usuario.nombreCompleto : '') + '</td>' +
				'<td class="text-end">Gs. ' + GZ.money(v.total) + '</td>' +
				'<td>' + estadoBadge(v.estado) + '</td>' +
				'<td class="text-end">' +
				'<button class="btn btn-sm btn-outline-secondary btn-ver" data-id="' + v.id + '"><i class="fas fa-eye"></i></button> ' +
				(v.estado !== 'ANULADA' ? '<button class="btn btn-sm btn-outline-danger btn-anular" data-id="' + v.id + '"><i class="fas fa-ban"></i></button>' : '') +
				'</td>';
			tbody.appendChild(tr);
		});
	}

	function opcionesProducto(seleccionadoId) {
		return productos
			.map((p) => `<option value="${p.id}" data-precio="${p.precioVenta}" data-stock="${p.stock}" ${p.id == seleccionadoId ? 'selected' : ''}>${GZ.esc(p.nombre)} (stock: ${p.stock})</option>`)
			.join('');
	}

	function agregarLinea() {
		const tr = document.createElement('tr');
		tr.innerHTML =
			'<td><select class="form-select form-select-sm select-producto">' + opcionesProducto() + '</select></td>' +
			'<td><input type="number" min="1" value="1" class="form-control form-control-sm input-cantidad"></td>' +
			'<td class="text-end precio-unitario">0,00</td>' +
			'<td class="text-end subtotal-linea">0,00</td>' +
			'<td><button type="button" class="btn btn-sm btn-outline-danger btn-quitar-linea"><i class="fas fa-times"></i></button></td>';
		lineasBody.appendChild(tr);
		recalcularLinea(tr);
	}

	function recalcularLinea(tr) {
		const select = tr.querySelector('.select-producto');
		const cantidad = Number(tr.querySelector('.input-cantidad').value || 0);
		const opcion = select.options[select.selectedIndex];
		const precio = opcion ? Number(opcion.dataset.precio || 0) : 0;
		tr.querySelector('.precio-unitario').textContent = GZ.money(precio);
		tr.querySelector('.subtotal-linea').textContent = GZ.money(precio * cantidad);
		recalcularTotal();
	}

	function recalcularTotal() {
		let total = 0;
		lineasBody.querySelectorAll('tr').forEach((tr) => {
			const select = tr.querySelector('.select-producto');
			const cantidad = Number(tr.querySelector('.input-cantidad').value || 0);
			const opcion = select.options[select.selectedIndex];
			const precio = opcion ? Number(opcion.dataset.precio || 0) : 0;
			total += precio * cantidad;
		});
		document.getElementById('ventaTotal').textContent = GZ.money(total);
	}

	lineasBody.addEventListener('input', (ev) => {
		const tr = ev.target.closest('tr');
		if (tr) recalcularLinea(tr);
	});
	lineasBody.addEventListener('change', (ev) => {
		const tr = ev.target.closest('tr');
		if (tr) recalcularLinea(tr);
	});
	lineasBody.addEventListener('click', (ev) => {
		const btn = ev.target.closest('.btn-quitar-linea');
		if (btn) {
			btn.closest('tr').remove();
			recalcularTotal();
		}
	});

	document.getElementById('btnAgregarLineaVenta').addEventListener('click', agregarLinea);

	document.getElementById('btnNuevaVenta').addEventListener('click', async () => {
		form.reset();
		lineasBody.innerHTML = '';
		try {
			const [clientes, prods] = await Promise.all([GZ.api('/clientes'), GZ.api('/productos')]);
			selectCliente.innerHTML = clientes
				.filter((c) => c.activo)
				.map((c) => `<option value="${c.id}">${GZ.esc(c.nombre)}</option>`)
				.join('');
			productos = prods.filter((p) => p.activo && p.stock > 0);
			agregarLinea();
		} catch (err) {
			GZ.toast(err.message, 'danger');
		}
	});

	tbody.addEventListener('click', async (ev) => {
		const btnVer = ev.target.closest('.btn-ver');
		const btnAnular = ev.target.closest('.btn-anular');
		if (btnVer) {
			try {
				const venta = await GZ.api('/ventas/' + btnVer.dataset.id);
				const body = document.getElementById('detalleVentaBody');
				body.innerHTML = venta.detalles
					.map(
						(d) =>
							'<tr><td>' + GZ.esc(d.producto.nombre) + '</td><td class="text-end">' + d.cantidad + '</td><td class="text-end">Gs. ' +
							GZ.money(d.precioUnitario) + '</td><td class="text-end">Gs. ' + GZ.money(d.subtotal) + '</td></tr>'
					)
					.join('');
				detalleModal.show();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		} else if (btnAnular) {
			if (!confirm('¿Anular esta venta? Se repondrá el stock de los productos.')) return;
			try {
				await GZ.api('/ventas/' + btnAnular.dataset.id + '/anular', { method: 'POST' });
				GZ.toast('Venta anulada');
				cargar();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		}
	});

	form.addEventListener('submit', async (ev) => {
		ev.preventDefault();
		const detalles = [...lineasBody.querySelectorAll('tr')].map((tr) => ({
			productoId: Number(tr.querySelector('.select-producto').value),
			cantidad: Number(tr.querySelector('.input-cantidad').value),
		}));
		if (detalles.length === 0) {
			GZ.toast('Agregue al menos un producto', 'danger');
			return;
		}
		const payload = { clienteId: Number(selectCliente.value), detalles };
		try {
			await GZ.api('/ventas', { method: 'POST', body: payload });
			modal.hide();
			GZ.toast('Venta registrada');
			cargar();
		} catch (err) {
			GZ.toast(err.message, 'danger');
		}
	});

	cargar();
});
