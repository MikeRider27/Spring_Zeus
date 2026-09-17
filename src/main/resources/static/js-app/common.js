window.GZ = window.GZ || {};

GZ.api = async function (path, options = {}) {
	const opts = Object.assign({ credentials: 'include', headers: { 'Content-Type': 'application/json' } }, options);
	if (opts.body && typeof opts.body !== 'string') {
		opts.body = JSON.stringify(opts.body);
	}
	const res = await fetch('/api' + path, opts);
	if (res.status === 401) {
		window.location.href = '/production/login.html';
		throw new Error('No autenticado');
	}
	const text = await res.text();
	let data = null;
	if (text) {
		try {
			data = JSON.parse(text);
		} catch (e) {
			data = text;
		}
	}
	if (!res.ok) {
		const message = (data && data.message) ? data.message : 'Ocurrió un error inesperado';
		throw new Error(message);
	}
	return data;
};

GZ.money = function (n) {
	const value = Number(n || 0);
	return new Intl.NumberFormat('es-PY', { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(value);
};

GZ.toast = function (message, type) {
	type = type || 'success';
	let container = document.getElementById('gzToastContainer');
	if (!container) {
		container = document.createElement('div');
		container.id = 'gzToastContainer';
		container.style.position = 'fixed';
		container.style.top = '20px';
		container.style.right = '20px';
		container.style.zIndex = '9999';
		document.body.appendChild(container);
	}
	const alert = document.createElement('div');
	alert.className = 'alert alert-' + type + ' shadow-sm';
	alert.style.minWidth = '260px';
	alert.textContent = message;
	container.appendChild(alert);
	setTimeout(() => alert.remove(), 4000);
};

GZ.esc = function (value) {
	const div = document.createElement('div');
	div.textContent = value === null || value === undefined ? '' : String(value);
	return div.innerHTML;
};

GZ.currentUser = null;

GZ.initShell = async function () {
	try {
		const me = await GZ.api('/auth/me');
		GZ.currentUser = me;
		const sidebarName = document.getElementById('sidebarUserName');
		if (sidebarName) sidebarName.textContent = me.nombreCompleto;
		const topName = document.getElementById('topNavUserName');
		if (topName) topName.textContent = me.nombreCompleto;
		const topRol = document.getElementById('topNavUserRol');
		if (topRol) topRol.textContent = 'Rol: ' + me.rol;
		if (me.rol === 'ADMIN') {
			document.querySelectorAll('.admin-only').forEach((el) => (el.style.display = ''));
			const menuUsuarios = document.getElementById('menuUsuariosItem');
			if (menuUsuarios) menuUsuarios.style.display = '';
		}
		document.dispatchEvent(new CustomEvent('gz:ready', { detail: me }));
	} catch (e) {
		// GZ.api ya redirige a login en 401
	}

	const logoutHandler = async (e) => {
		e.preventDefault();
		try {
			await GZ.api('/auth/logout', { method: 'POST' });
		} catch (e) {
			// ignorar
		}
		window.location.href = '/production/login.html';
	};
	const sidebarLogout = document.getElementById('sidebarLogoutBtn');
	if (sidebarLogout) sidebarLogout.addEventListener('click', logoutHandler);
	const topNavLogout = document.getElementById('topNavLogoutBtn');
	if (topNavLogout) topNavLogout.addEventListener('click', logoutHandler);
};

document.addEventListener('DOMContentLoaded', GZ.initShell);
