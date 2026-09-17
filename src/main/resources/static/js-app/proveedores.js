document.addEventListener('gz:ready', (e) => {
	const esAdmin = e.detail.rol === 'ADMIN';
	const tbody = document.querySelector('#tablaProveedores tbody');
	const modalEl = document.getElementById('modalProveedor');
	const modal = new bootstrap.Modal(modalEl);
	const form = document.getElementById('formProveedor');

	async function cargar() {
		let proveedores;
		try {
			proveedores = await GZ.api('/proveedores');
		} catch (err) {
			GZ.toast(err.message, 'danger');
			return;
		}
		tbody.innerHTML = '';
		proveedores.forEach((p) => {
			const tr = document.createElement('tr');
			tr.innerHTML =
				'<td>' + GZ.esc(p.nombre) + '</td>' +
				'<td>' + GZ.esc(p.documento || '') + '</td>' +
				'<td>' + GZ.esc(p.telefono || '') + '</td>' +
				'<td>' + GZ.esc(p.email || '') + '</td>' +
				'<td>' + (p.activo ? '<span class="badge bg-success">Activo</span>' : '<span class="badge bg-secondary">Inactivo</span>') + '</td>' +
				'<td class="text-end">' +
				'<button class="btn btn-sm btn-outline-secondary btn-editar" data-id="' + p.id + '"><i class="fas fa-edit"></i></button> ' +
				(esAdmin ? '<button class="btn btn-sm btn-outline-danger btn-eliminar" data-id="' + p.id + '"><i class="fas fa-trash"></i></button>' : '') +
				'</td>';
			tbody.appendChild(tr);
		});
	}

	document.getElementById('btnNuevoProveedor').addEventListener('click', () => {
		form.reset();
		document.getElementById('proveedorId').value = '';
		document.getElementById('proveedorActivo').checked = true;
	});

	tbody.addEventListener('click', async (ev) => {
		const btnEditar = ev.target.closest('.btn-editar');
		const btnEliminar = ev.target.closest('.btn-eliminar');
		if (btnEditar) {
			const id = btnEditar.dataset.id;
			try {
				const proveedor = await GZ.api('/proveedores/' + id);
				document.getElementById('proveedorId').value = proveedor.id;
				document.getElementById('proveedorNombre').value = proveedor.nombre;
				document.getElementById('proveedorDocumento').value = proveedor.documento || '';
				document.getElementById('proveedorTelefono').value = proveedor.telefono || '';
				document.getElementById('proveedorEmail').value = proveedor.email || '';
				document.getElementById('proveedorDireccion').value = proveedor.direccion || '';
				document.getElementById('proveedorActivo').checked = proveedor.activo;
				modal.show();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		} else if (btnEliminar) {
			const id = btnEliminar.dataset.id;
			if (!confirm('¿Eliminar este proveedor?')) return;
			try {
				await GZ.api('/proveedores/' + id, { method: 'DELETE' });
				GZ.toast('Proveedor eliminado');
				cargar();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		}
	});

	form.addEventListener('submit', async (ev) => {
		ev.preventDefault();
		const id = document.getElementById('proveedorId').value;
		const payload = {
			nombre: document.getElementById('proveedorNombre').value,
			documento: document.getElementById('proveedorDocumento').value,
			telefono: document.getElementById('proveedorTelefono').value,
			email: document.getElementById('proveedorEmail').value,
			direccion: document.getElementById('proveedorDireccion').value,
			activo: document.getElementById('proveedorActivo').checked,
		};
		try {
			if (id) {
				await GZ.api('/proveedores/' + id, { method: 'PUT', body: payload });
			} else {
				await GZ.api('/proveedores', { method: 'POST', body: payload });
			}
			modal.hide();
			GZ.toast('Proveedor guardado');
			cargar();
		} catch (err) {
			GZ.toast(err.message, 'danger');
		}
	});

	cargar();
});
