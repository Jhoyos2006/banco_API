package com.gestoragastos.bank_expense_app.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GastoResponseDTO {
    private Integer id;
    private String usuarioNombre;
    private BigDecimal monto;
    private String categoriaNombre;
    private String descripcion;
    private Integer tamalbitGanados;
    private LocalDateTime fechaGasto;
}