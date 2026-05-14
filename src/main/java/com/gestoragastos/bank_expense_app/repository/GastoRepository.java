package com.gestoragastos.bank_expense_app.repository;

import com.gestoragastos.bank_expense_app.entity.Gasto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface GastoRepository extends JpaRepository<Gasto, Integer> {

    List<Gasto> findByUsuarioId(Integer usuarioId);

    @Query("SELECT COALESCE(SUM(g.monto), 0) FROM Gasto g WHERE g.usuario.id = :usuarioId")
    BigDecimal sumMontoByUsuarioId(@Param("usuarioId") Integer usuarioId);

    @Query("SELECT COALESCE(SUM(g.tamalbitGanados), 0) FROM Gasto g WHERE g.usuario.id = :usuarioId AND g.sincronizado = true")
    Integer sumTamalbitsByUsuarioId(@Param("usuarioId") Integer usuarioId);
}