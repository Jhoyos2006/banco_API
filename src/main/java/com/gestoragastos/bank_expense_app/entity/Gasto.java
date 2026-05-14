package com.gestoragastos.bank_expense_app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "gastos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Gasto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private BigDecimal monto;

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    private String descripcion;

    @Column(name = "tamalbit_ganados", columnDefinition = "INT DEFAULT 0")
    private Integer tamalbitGanados = 0;

    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean sincronizado = false;

    @Column(name = "fecha_gasto")
    private LocalDateTime fechaGasto;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        fechaGasto = LocalDateTime.now();
    }
}