package com.gestoragastos.bank_expense_app.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.math.BigDecimal;
import java.util.Map;

@Component
@Slf4j
public class BankApiClient {

    @Value("${bank.api.url}")
    private String bankApiUrl;

    private final RestTemplate restTemplate;

    public BankApiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Obtiene el saldo actual - GET /api/account/{personId}
     */
    public BigDecimal getBalance() {
        try {
            String url = bankApiUrl + "/api/account/240420241051";
            log.info("Consultando saldo en: {}", url);

            Map response = restTemplate.getForObject(url, Map.class);
            log.info("Respuesta completa de la API: {}", response);

            if (response != null) {
                Object balance = response.get("balance");
                if (balance != null) {
                    return new BigDecimal(balance.toString());
                }
            }
        } catch (Exception e) {
            log.error("Error al consultar saldo: {}", e.getMessage());
            throw new RuntimeException("No se pudo consultar el saldo: " + e.getMessage());
        }
        throw new RuntimeException("Respuesta inválida de la API");
    }

    /**
     * Descuenta saldo - POST /api/account/{personId}/deduct
     */
    public BigDecimal deductBalance(BigDecimal amount) {
        try {
            String url = bankApiUrl + "/api/account/240420241051/deduct";
            log.info("Descontando {} en: {}", amount, url);

            Map<String, Object> request = Map.of(
                    "amount", amount,
                    "reason", "Gasto registrado en GastApp");
            Map response = restTemplate.postForObject(url, request, Map.class);
            log.info("Respuesta del deduct: {}", response);

            if (response != null) {
                Object balance = response.get("newBalance");
                if (balance != null) {
                    return new BigDecimal(balance.toString());
                }
            }
        } catch (Exception e) {
            log.error("Error al descontar: {}", e.getMessage());
            throw new RuntimeException("No se pudo descontar: " + e.getMessage());
        }
        throw new RuntimeException("Respuesta inválida al descontar");
    }
}