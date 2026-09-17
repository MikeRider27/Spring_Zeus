package com.zeus.springboot.app.service.impl;

import com.zeus.springboot.app.exception.RecursoNoEncontradoException;
import com.zeus.springboot.app.model.Usuario;
import com.zeus.springboot.app.repository.UsuarioRepository;
import com.zeus.springboot.app.service.UsuarioService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public List<Usuario> listar() {
		return usuarioRepository.findAll();
	}

	@Override
	public Usuario obtener(Long id) {
		return usuarioRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
	}

	@Override
	public Usuario crear(Usuario usuario) {
		usuario.setId(null);
		usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
		return usuarioRepository.save(usuario);
	}

	@Override
	public Usuario actualizar(Long id, Usuario usuario) {
		Usuario existente = obtener(id);
		existente.setUsername(usuario.getUsername());
		existente.setNombreCompleto(usuario.getNombreCompleto());
		existente.setRol(usuario.getRol());
		existente.setActivo(usuario.isActivo());
		if (usuario.getPassword() != null && !usuario.getPassword().isBlank()) {
			existente.setPassword(passwordEncoder.encode(usuario.getPassword()));
		}
		return usuarioRepository.save(existente);
	}

	@Override
	public void eliminar(Long id) {
		Usuario existente = obtener(id);
		usuarioRepository.delete(existente);
	}
}
