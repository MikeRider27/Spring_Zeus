package com.zeus.springboot.app.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class CompraRequest {

	@NotNull
	private Long proveedorId;

	@NotEmpty
	@Valid
	private List<DetalleItemRequest> detalles;

	public Long getProveedorId() {
		return proveedorId;
	}

	public void setProveedorId(Long proveedorId) {
		this.proveedorId = proveedorId;
	}

	public List<DetalleItemRequest> getDetalles() {
		return detalles;
	}

	public void setDetalles(List<DetalleItemRequest> detalles) {
		this.detalles = detalles;
	}
}
