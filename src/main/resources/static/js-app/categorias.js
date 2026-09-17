document.addEventListener('gz:ready', (e) => {
	const esAdmin = e.detail.rol === 'ADMIN';
	const tbody = document.querySelector('#tablaCategorias tbody');
	const modalEl = document.getElementById('modalCategoria');
	const modal = new bootstrap.Modal(modalEl);
	const form = document.getElementById('formCategoria');

	async function cargar() {
		let categorias;
		try {
			categorias = await GZ.api('/categorias');
		} catch (err) {
			GZ.toast(err.message, 'danger');
			return;
		}
		tbody.innerHTML = '';
		categorias.forEach((c) => {
			const tr = document.createElement('tr');
			tr.innerHTML =
				'<td>' + GZ.esc(c.nombre) + '</td>' +
				'<td>' + GZ.esc(c.descripcion || '') + '</td>' +
				'<td class="text-end">' +
				'<button class="btn btn-sm btn-outline-secondary btn-editar" data-id="' + c.id + '"><i class="fas fa-edit"></i></button> ' +
				(esAdmin ? '<button class="btn btn-sm btn-outline-danger btn-eliminar" data-id="' + c.id + '"><i class="fas fa-trash"></i></button>' : '') +
				'</td>';
			tbody.appendChild(tr);
		});
	}

	document.getElementById('btnNuevaCategoria').addEventListener('click', () => {
		form.reset();
		document.getElementById('categoriaId').value = '';
	});

	tbody.addEventListener('click', async (ev) => {
		const btnEditar = ev.target.closest('.btn-editar');
		const btnEliminar = ev.target.closest('.btn-eliminar');
		if (btnEditar) {
			const id = btnEditar.dataset.id;
			try {
				const categoria = await GZ.api('/categorias/' + id);
				document.getElementById('categoriaId').value = categoria.id;
				document.getElementById('categoriaNombre').value = categoria.nombre;
				document.getElementById('categoriaDescripcion').value = categoria.descripcion || '';
				modal.show();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		} else if (btnEliminar) {
			const id = btnEliminar.dataset.id;
			if (!confirm('¿Eliminar esta categoría?')) return;
			try {
				await GZ.api('/categorias/' + id, { method: 'DELETE' });
				GZ.toast('Categoría eliminada');
				cargar();
			} catch (err) {
				GZ.toast(err.message, 'danger');
			}
		}
	});

	form.addEventListener('submit', async (ev) => {
		ev.preventDefault();
		const id = document.getElementById('categoriaId').value;
		const payload = {
			nombre: document.getElementById('categoriaNombre').value,
			descripcion: document.getElementById('categoriaDescripcion').value,
		};
		try {
			if (id) {
				await GZ.api('/categorias/' + id, { method: 'PUT', body: payload });
			} else {
				await GZ.api('/categorias', { method: 'POST', body: payload });
			}
			modal.hide();
			GZ.toast('Categoría guardada');
			cargar();
		} catch (err) {
			GZ.toast(err.message, 'danger');
		}
	});

	cargar();
});
