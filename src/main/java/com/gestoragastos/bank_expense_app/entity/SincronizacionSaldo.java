package com.gestoragastos.bank_expense_app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sincronizacion_saldo")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SincronizacionSaldo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "saldo_local", nullable = false)
    private BigDecimal saldoLocal;

    @Column(name = "saldo_api", nullable = false)
    private BigDecimal saldoApi;

    private BigDecimal diferencia;

    @Column(name = "en_proceso", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean enProceso = false;

    @Column(name = "ultima_sync")
    private LocalDateTime ultimaSync;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        ultimaSync = LocalDateTime.now();
        if (saldoLocal != null && saldoApi != null) {
            diferencia = saldoLocal.subtract(saldoApi);
        }
    }
}