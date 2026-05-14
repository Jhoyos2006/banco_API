package com.gestoragastos.bank_expense_app.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SaldoResponseDTO {
    private BigDecimal saldoApi;
    private BigDecimal saldoLocal;
    private Integer tamalbitsTotales;
    private Boolean sincronizado;
}