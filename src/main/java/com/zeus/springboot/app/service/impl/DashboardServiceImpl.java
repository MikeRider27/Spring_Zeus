package com.zeus.springboot.app.service.impl;

import com.zeus.springboot.app.dto.DashboardResumen;
import com.zeus.springboot.app.model.Producto;
import com.zeus.springboot.app.model.Venta;
import com.zeus.springboot.app.repository.CompraRepository;
import com.zeus.springboot.app.repository.ProductoRepository;
import com.zeus.springboot.app.repository.VentaRepository;
import com.zeus.springboot.app.service.DashboardService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

	private static final DateTimeFormatter MES_FORMATO = DateTimeFormatter.ofPattern("yyyy-MM");

	private final VentaRepository ventaRepository;
	private final CompraRepository compraRepository;
	private final ProductoRepository productoRepository;

	public DashboardServiceImpl(VentaRepository ventaRepository, CompraRepository compraRepository,
			ProductoRepository productoRepository) {
		this.ventaRepository = ventaRepository;
		this.compraRepository = compraRepository;
		this.productoRepository = productoRepository;
	}

	@Override
	public DashboardResumen resumen() {
		LocalDateTime inicioHoy = LocalDate.now().atStartOfDay();
		LocalDateTime finHoy = inicioHoy.plusDays(1);

		DashboardResumen resumen = new DashboardResumen();
		resumen.setVentasHoy(ventaRepository.sumTotalEntre(inicioHoy, finHoy));
		resumen.setComprasHoy(compraRepository.sumTotalEntre(inicioHoy, finHoy));
		resumen.setCantidadProductos(productoRepository.count());
		List<Producto> stockBajo = productoRepository.findConStockBajo();
		resumen.setProductosStockBajo(stockBajo);

		LocalDateTime desde = LocalDate.now().minusMonths(5).withDayOfMonth(1).atStartOfDay();
		List<Venta> ventasRecientes = ventaRepository.findByEstadoAndFechaGreaterThanEqual("COMPLETADA", desde);

		Map<String, java.math.BigDecimal> agrupado = new LinkedHashMap<>();
		YearMonth mesActual = YearMonth.from(desde);
		YearMonth mesFinal = YearMonth.now();
		while (!mesActual.isAfter(mesFinal)) {
			agrupado.put(mesActual.format(MES_FORMATO), java.math.BigDecimal.ZERO);
			mesActual = mesActual.plusMonths(1);
		}
		for (Venta venta : ventasRecientes) {
			String clave = venta.getFecha().format(MES_FORMATO);
			agrupado.merge(clave, venta.getTotal(), java.math.BigDecimal::add);
		}

		resumen.setVentasPorMes(agrupado.entrySet().stream()
				.map(e -> {
					Map<String, Object> punto = new LinkedHashMap<>();
					punto.put("mes", e.getKey());
					punto.put("total", e.getValue());
					return punto;
				})
				.collect(Collectors.toList()));

		return resumen;
	}
}
