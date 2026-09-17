package com.zeus.springboot.app.exception;

public class StockInsuficienteException extends RuntimeException {
	public StockInsuficienteException(String mensaje) {
		super(mensaje);
	}
}
