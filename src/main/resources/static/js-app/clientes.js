document.addEventListener('gz:ready', (e) => {
	const esAdmin = e.detail.rol === 'ADMIN';
	const tbody = document.querySelector('#tablaClientes tbody');
	const modalEl = document.getElementById('modalCliente');
	const modal = new bootstrap.Modal(modalEl);
	const form = document.getElementById('formCliente');

	async function cargar() {
		let clientes;
		try {
			clientes = await GZ.api('/clientes');
		} catch (err) {
			GZ.toast(err.message, 'danger');
			return;
		}
		tbody.innerHTML = '';
		clientes.forEach((c) => {
			const tr = document.createElement('tr');
			tr.innerHTML =
				'<td>' + GZ.esc(c.nombre) + '</td>' +
				'<td>' + GZ.esc(c.documento || '') + '</td>' +
				'<td>' + GZ.esc(c.telefono || '') + '</td>' +
				'<td>' + GZ.esc(c.email || '') + '</td>' +
				'<td>' + (c.activo ? '<span class="badge bg-success">Activo</span>' : '<span class="badge bg-secondary">Inactivo</span>') + '</td>' +
				'<td class="text-end">' +
				'<button class="btn btn-sm btn-outline-secondary btn-editar" data-id="' + c.id + '"><i class="fas fa-edit"></i></button> ' +
				(esAdmin ? '<button class="btn btn-sm btn-outline-danger btn-eliminar" data-id="' + c.id + '"><i class="fas fa-trash"></i></button>' : '') +
				'</td>';
			tbody.appendChild(tr);
		});
	}

	document.getElementById('btnNuevoCliente').addEventListener('click', () => {
		form.reset();
		document.getElementById('clienteId').value = '';
		document.getElementById('clienteActivo').checked = true;
	});

	tbody.addEventListener('click', async (ev) => {
		const btnEditar = ev.target.closest('.btn-editar');
		const btnEliminar = ev.target.closest('.btn-eliminar');
		if (btnEditar) {
			const id = btnEditar.dataset.id;
			try {
				const cliente = await GZ.api('/clientes/' + id);
				document.getElementById('clienteId').value = cliente.id;
				document.getElementById('clienteNombre').value = cliente.nombre;
				document.getElementById('clienteDocumento').value = cliente.documento || '';
				document.getElementById('clienteTelefono').value = cliente.telefono || '';
				document.getElementById('clienteEmail').value = cliente.email || '';
				document.getElementById('clienteDireccion').value = cliente.direccion || '';
				document.getElementById('clienteActivo').checked = cliente.activo;
				modal.show();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		} else if (btnEliminar) {
			const id = btnEliminar.dataset.id;
			if (!confirm('¿Eliminar este cliente?')) return;
			try {
				await GZ.api('/clientes/' + id, { method: 'DELETE' });
				GZ.toast('Cliente eliminado');
				cargar();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		}
	});

	form.addEventListener('submit', async (ev) => {
		ev.preventDefault();
		const id = document.getElementById('clienteId').value;
		const payload = {
			nombre: document.getElementById('clienteNombre').value,
			documento: document.getElementById('clienteDocumento').value,
			telefono: document.getElementById('clienteTelefono').value,
			email: document.getElementById('clienteEmail').value,
			direccion: document.getElementById('clienteDireccion').value,
			activo: document.getElementById('clienteActivo').checked,
		};
		try {
			if (id) {
				await GZ.api('/clientes/' + id, { method: 'PUT', body: payload });
			} else {
				await GZ.api('/clientes', { method: 'POST', body: payload });
			}
			modal.hide();
			GZ.toast('Cliente guardado');
			cargar();
		} catch (err) {
			GZ.toast(err.message, 'danger');
		}
	});

	cargar();
});
