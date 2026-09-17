package com.zeus.springboot.app.service;

import com.zeus.springboot.app.model.Usuario;

import java.util.List;

public interface UsuarioService {
	List<Usuario> listar();
	Usuario obtener(Long id);
	Usuario crear(Usuario usuario);
	Usuario actualizar(Long id, Usuario usuario);
	void eliminar(Long id);
}
