package com.zeus.springboot.app.repository;

import com.zeus.springboot.app.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Long> {

	List<Venta> findAllByOrderByFechaDesc();

	@Query("SELECT COALESCE(SUM(v.total),0) FROM Venta v WHERE v.estado = 'COMPLETADA' AND v.fecha >= :inicio AND v.fecha < :fin")
	BigDecimal sumTotalEntre(LocalDateTime inicio, LocalDateTime fin);

	List<Venta> findByEstadoAndFechaGreaterThanEqual(String estado, LocalDateTime desde);
}
