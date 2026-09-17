package com.zeus.springboot.app.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private Map<String, Object> body(HttpStatus status, String message) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("timestamp", LocalDateTime.now());
		map.put("status", status.value());
		map.put("message", message);
		return map;
	}

	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ResponseEntity<Map<String, Object>> handleNoEncontrado(RecursoNoEncontradoException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(HttpStatus.NOT_FOUND, ex.getMessage()));
	}

	@ExceptionHandler({ StockInsuficienteException.class, OperacionInvalidaException.class })
	public ResponseEntity<Map<String, Object>> handleBadRequest(RuntimeException ex) {
		return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<Map<String, Object>> handleCredenciales(BadCredentialsException ex) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(body(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos"));
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, Object>> handleIntegridad(DataIntegrityViolationException ex) {
		return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST,
				"El registro no se pudo guardar: viola una restricción de datos (duplicado o referencia inválida)"));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidacion(MethodArgumentNotValidException ex) {
		String mensaje = ex.getBindingResult().getFieldErrors().stream()
				.map(err -> err.getField() + ": " + err.getDefaultMessage())
				.reduce((a, b) -> a + "; " + b)
				.orElse("Datos inválidos");
		return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, mensaje));
	}
}
