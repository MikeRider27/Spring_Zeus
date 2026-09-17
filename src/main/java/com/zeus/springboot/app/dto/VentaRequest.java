package com.zeus.springboot.app.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class VentaRequest {

	@NotNull
	private Long clienteId;

	@NotEmpty
	@Valid
	private List<DetalleItemRequest> detalles;

	public Long getClienteId() {
		return clienteId;
	}

	public void setClienteId(Long clienteId) {
		this.clienteId = clienteId;
	}

	public List<DetalleItemRequest> getDetalles() {
		return detalles;
	}

	public void setDetalles(List<DetalleItemRequest> detalles) {
		this.detalles = detalles;
	}
}
