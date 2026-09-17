package com.zeus.springboot.app.repository;

import com.zeus.springboot.app.model.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface CompraRepository extends JpaRepository<Compra, Long> {

	List<Compra> findAllByOrderByFechaDesc();

	@Query("SELECT COALESCE(SUM(c.total),0) FROM Compra c WHERE c.estado = 'COMPLETADA' AND c.fecha >= :inicio AND c.fecha < :fin")
	BigDecimal sumTotalEntre(LocalDateTime inicio, LocalDateTime fin);
}
