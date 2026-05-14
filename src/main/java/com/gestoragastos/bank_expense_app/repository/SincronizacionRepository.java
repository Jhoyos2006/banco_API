package com.gestoragastos.bank_expense_app.repository;

import com.gestoragastos.bank_expense_app.entity.SincronizacionSaldo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface SincronizacionRepository extends JpaRepository<SincronizacionSaldo, Integer> {
    Optional<SincronizacionSaldo> findByUsuarioId(Integer usuarioId);
}