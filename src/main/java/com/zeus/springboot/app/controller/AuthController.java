package com.zeus.springboot.app.controller;

import com.zeus.springboot.app.dto.LoginRequest;
import com.zeus.springboot.app.exception.RecursoNoEncontradoException;
import com.zeus.springboot.app.model.Usuario;
import com.zeus.springboot.app.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final UsuarioRepository usuarioRepository;
	private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

	public AuthController(AuthenticationManager authenticationManager, UsuarioRepository usuarioRepository) {
		this.authenticationManager = authenticationManager;
		this.usuarioRepository = usuarioRepository;
	}

	private Map<String, Object> datosUsuario(Usuario usuario) {
		Map<String, Object> datos = new LinkedHashMap<>();
		datos.put("username", usuario.getUsername());
		datos.put("nombreCompleto", usuario.getNombreCompleto());
		datos.put("rol", usuario.getRol());
		return datos;
	}

	@PostMapping("/login")
	public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest request,
			HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

		SecurityContext context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(authentication);
		SecurityContextHolder.setContext(context);
		securityContextRepository.saveContext(context, httpRequest, httpResponse);

		Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
				.orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
		return ResponseEntity.ok(datosUsuario(usuario));
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(HttpServletRequest request) {
		SecurityContextHolder.clearContext();
		var session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		return ResponseEntity.ok().build();
	}

	@GetMapping("/me")
	public ResponseEntity<Map<String, Object>> me(Authentication authentication) {
		if (authentication == null) {
			return ResponseEntity.status(401).build();
		}
		Usuario usuario = usuarioRepository.findByUsername(authentication.getName())
				.orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
		return ResponseEntity.ok(datosUsuario(usuario));
	}
}
