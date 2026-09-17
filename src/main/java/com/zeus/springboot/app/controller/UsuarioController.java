package com.zeus.springboot.app.controller;

import com.zeus.springboot.app.model.Usuario;
import com.zeus.springboot.app.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

	private final UsuarioService usuarioService;

	public UsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@GetMapping
	public List<Usuario> listar() {
		return usuarioService.listar();
	}

	@GetMapping("/{id}")
	public Usuario obtener(@PathVariable Long id) {
		return usuarioService.obtener(id);
	}

	@PostMapping
	public ResponseEntity<Usuario> crear(@Valid @RequestBody Usuario usuario) {
		return ResponseEntity.ok(usuarioService.crear(usuario));
	}

	@PutMapping("/{id}")
	public Usuario actualizar(@PathVariable Long id, @Valid @RequestBody Usuario usuario) {
		return usuarioService.actualizar(id, usuario);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		usuarioService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
