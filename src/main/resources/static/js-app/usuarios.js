document.addEventListener('gz:ready', (e) => {
	if (e.detail.rol !== 'ADMIN') {
		GZ.toast('Acceso restringido a administradores', 'danger');
		window.location.href = 'index.html';
		return;
	}

	const tbody = document.querySelector('#tablaUsuarios tbody');
	const modalEl = document.getElementById('modalUsuario');
	const modal = new bootstrap.Modal(modalEl);
	const form = document.getElementById('formUsuario');

	async function cargar() {
		let usuarios;
		try {
			usuarios = await GZ.api('/usuarios');
		} catch (err) {
			GZ.toast(err.message, 'danger');
			return;
		}
		tbody.innerHTML = '';
		usuarios.forEach((u) => {
			const tr = document.createElement('tr');
			tr.innerHTML =
				'<td>' + GZ.esc(u.username) + '</td>' +
				'<td>' + GZ.esc(u.nombreCompleto) + '</td>' +
				'<td>' + GZ.esc(u.rol) + '</td>' +
				'<td>' + (u.activo ? '<span class="badge bg-success">Activo</span>' : '<span class="badge bg-secondary">Inactivo</span>') + '</td>' +
				'<td class="text-end">' +
				'<button class="btn btn-sm btn-outline-secondary btn-editar" data-id="' + u.id + '"><i class="fas fa-edit"></i></button> ' +
				'<button class="btn btn-sm btn-outline-danger btn-eliminar" data-id="' + u.id + '"><i class="fas fa-trash"></i></button>' +
				'</td>';
			tbody.appendChild(tr);
		});
	}

	document.getElementById('btnNuevoUsuario').addEventListener('click', () => {
		form.reset();
		document.getElementById('usuarioId').value = '';
		document.getElementById('usuarioActivo').checked = true;
		document.getElementById('usuarioPassword').required = true;
		document.getElementById('passwordHint').textContent = '';
	});

	tbody.addEventListener('click', async (ev) => {
		const btnEditar = ev.target.closest('.btn-editar');
		const btnEliminar = ev.target.closest('.btn-eliminar');
		if (btnEditar) {
			const id = btnEditar.dataset.id;
			try {
				const usuario = await GZ.api('/usuarios/' + id);
				document.getElementById('usuarioId').value = usuario.id;
				document.getElementById('usuarioUsername').value = usuario.username;
				document.getElementById('usuarioNombreCompleto').value = usuario.nombreCompleto;
				document.getElementById('usuarioPassword').value = '';
				document.getElementById('usuarioPassword').required = false;
				document.getElementById('passwordHint').textContent = '(dejar en blanco para no cambiarla)';
				document.getElementById('usuarioRol').value = usuario.rol;
				document.getElementById('usuarioActivo').checked = usuario.activo;
				modal.show();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		} else if (btnEliminar) {
			const id = btnEliminar.dataset.id;
			if (!confirm('¿Eliminar este usuario?')) return;
			try {
				await GZ.api('/usuarios/' + id, { method: 'DELETE' });
				GZ.toast('Usuario eliminado');
				cargar();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		}
	});

	form.addEventListener('submit', async (ev) => {
		ev.preventDefault();
		const id = document.getElementById('usuarioId').value;
		const payload = {
			username: document.getElementById('usuarioUsername').value,
			nombreCompleto: document.getElementById('usuarioNombreCompleto').value,
			rol: document.getElementById('usuarioRol').value,
			activo: document.getElementById('usuarioActivo').checked,
		};
		const password = document.getElementById('usuarioPassword').value;
		if (password) payload.password = password;
		try {
			if (id) {
				await GZ.api('/usuarios/' + id, { method: 'PUT', body: payload });
			} else {
				await GZ.api('/usuarios', { method: 'POST', body: payload });
			}
			modal.hide();
			GZ.toast('Usuario guardado');
			cargar();
		} catch (err) {
			GZ.toast(err.message, 'danger');
		}
	});

	cargar();
});
