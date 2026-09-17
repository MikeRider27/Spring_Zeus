package com.zeus.springboot.app.dto;

import com.zeus.springboot.app.model.Producto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardResumen {

	private BigDecimal ventasHoy;
	private BigDecimal comprasHoy;
	private long cantidadProductos;
	private List<Producto> productosStockBajo;
	private List<Map<String, Object>> ventasPorMes;

	public BigDecimal getVentasHoy() {
		return ventasHoy;
	}

	public void setVentasHoy(BigDecimal ventasHoy) {
		this.ventasHoy = ventasHoy;
	}

	public BigDecimal getComprasHoy() {
		return comprasHoy;
	}

	public void setComprasHoy(BigDecimal comprasHoy) {
		this.comprasHoy = comprasHoy;
	}

	public long getCantidadProductos() {
		return cantidadProductos;
	}

	public void setCantidadProductos(long cantidadProductos) {
		this.cantidadProductos = cantidadProductos;
	}

	public List<Producto> getProductosStockBajo() {
		return productosStockBajo;
	}

	public void setProductosStockBajo(List<Producto> productosStockBajo) {
		this.productosStockBajo = productosStockBajo;
	}

	public List<Map<String, Object>> getVentasPorMes() {
		return ventasPorMes;
	}

	public void setVentasPorMes(List<Map<String, Object>> ventasPorMes) {
		this.ventasPorMes = ventasPorMes;
	}
}
