document.addEventListener('gz:ready', (e) => {
	const esAdmin = e.detail.rol === 'ADMIN';
	const tbody = document.querySelector('#tablaProductos tbody');
	const modalEl = document.getElementById('modalProducto');
	const modal = new bootstrap.Modal(modalEl);
	const form = document.getElementById('formProducto');
	const selectCategoria = document.getElementById('productoCategoria');

	let categorias = [];

	async function cargarCategorias() {
		try {
			categorias = await GZ.api('/categorias');
		} catch (err) {
			GZ.toast(err.message, 'danger');
			return;
		}
		selectCategoria.innerHTML = categorias.map((c) => `<option value="${c.id}">${GZ.esc(c.nombre)}</option>`).join('');
	}

	async function cargar() {
		let productos;
		try {
			productos = await GZ.api('/productos');
		} catch (err) {
			GZ.toast(err.message, 'danger');
			return;
		}
		tbody.innerHTML = '';
		productos.forEach((p) => {
			const tr = document.createElement('tr');
			const stockBadge = p.stock <= p.stockMinimo ? 'bg-danger' : 'bg-light text-dark';
			tr.innerHTML =
				'<td>' + GZ.esc(p.codigo) + '</td>' +
				'<td>' + GZ.esc(p.nombre) + '</td>' +
				'<td>' + GZ.esc(p.categoria ? p.categoria.nombre : '') + '</td>' +
				'<td class="text-end">Gs. ' + GZ.money(p.precioCompra) + '</td>' +
				'<td class="text-end">Gs. ' + GZ.money(p.precioVenta) + '</td>' +
				'<td class="text-end"><span class="badge ' + stockBadge + '">' + p.stock + '</span></td>' +
				'<td>' + (p.activo ? '<span class="badge bg-success">Activo</span>' : '<span class="badge bg-secondary">Inactivo</span>') + '</td>' +
				'<td class="text-end">' +
				'<button class="btn btn-sm btn-outline-secondary btn-editar" data-id="' + p.id + '"><i class="fas fa-edit"></i></button> ' +
				(esAdmin ? '<button class="btn btn-sm btn-outline-danger btn-eliminar" data-id="' + p.id + '"><i class="fas fa-trash"></i></button>' : '') +
				'</td>';
			tbody.appendChild(tr);
		});
	}

	document.getElementById('btnNuevoProducto').addEventListener('click', () => {
		form.reset();
		document.getElementById('productoId').value = '';
		document.getElementById('productoActivo').checked = true;
	});

	tbody.addEventListener('click', async (ev) => {
		const btnEditar = ev.target.closest('.btn-editar');
		const btnEliminar = ev.target.closest('.btn-eliminar');
		if (btnEditar) {
			const id = btnEditar.dataset.id;
			try {
				const producto = await GZ.api('/productos/' + id);
				document.getElementById('productoId').value = producto.id;
				document.getElementById('productoCodigo').value = producto.codigo;
				document.getElementById('productoNombre').value = producto.nombre;
				document.getElementById('productoDescripcion').value = producto.descripcion || '';
				selectCategoria.value = producto.categoria ? producto.categoria.id : '';
				document.getElementById('productoPrecioCompra').value = producto.precioCompra;
				document.getElementById('productoPrecioVenta').value = producto.precioVenta;
				document.getElementById('productoStock').value = producto.stock;
				document.getElementById('productoStockMinimo').value = producto.stockMinimo;
				document.getElementById('productoActivo').checked = producto.activo;
				modal.show();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		} else if (btnEliminar) {
			const id = btnEliminar.dataset.id;
			if (!confirm('¿Eliminar este producto?')) return;
			try {
				await GZ.api('/productos/' + id, { method: 'DELETE' });
				GZ.toast('Producto eliminado');
				cargar();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		}
	});

	form.addEventListener('submit', async (ev) => {
		ev.preventDefault();
		const id = document.getElementById('productoId').value;
		const payload = {
			codigo: document.getElementById('productoCodigo').value,
			nombre: document.getElementById('productoNombre').value,
			descripcion: document.getElementById('productoDescripcion').value,
			categoria: selectCategoria.value ? { id: Number(selectCategoria.value) } : null,
			precioCompra: Number(document.getElementById('productoPrecioCompra').value),
			precioVenta: Number(document.getElementById('productoPrecioVenta').value),
			stock: Number(document.getElementById('productoStock').value),
			stockMinimo: Number(document.getElementById('productoStockMinimo').value),
			activo: document.getElementById('productoActivo').checked,
		};
		try {
			if (id) {
				await GZ.api('/productos/' + id, { method: 'PUT', body: payload });
			} else {
				await GZ.api('/productos', { method: 'POST', body: payload });
			}
			modal.hide();
			GZ.toast('Producto guardado');
			cargar();
		} catch (err) {
			GZ.toast(err.message, 'danger');
		}
	});

	cargarCategorias().then(cargar);
});
