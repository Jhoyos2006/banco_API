package com.gestoragastos.bank_expense_app.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class GastoRequestDTO {
    private Integer usuarioId;
    private BigDecimal monto;
    private Integer categoriaId;
    private String descripcion;
}