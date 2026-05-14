package com.gestoragastos.bank_expense_app.controller;

import com.gestoragastos.bank_expense_app.dto.GastoRequestDTO;
import com.gestoragastos.bank_expense_app.dto.GastoResponseDTO;
import com.gestoragastos.bank_expense_app.dto.SaldoResponseDTO;
import com.gestoragastos.bank_expense_app.entity.Categoria;
import com.gestoragastos.bank_expense_app.entity.Usuario;
import com.gestoragastos.bank_expense_app.service.GastoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class GastoController {

    private final GastoService gastoService;

    /**
     * GET /api/saldo/{usuarioId}
     * Consulta el saldo actual del usuario
     */
    @GetMapping("/saldo/{usuarioId}")
    public ResponseEntity<SaldoResponseDTO> getSaldo(@PathVariable Integer usuarioId) {
        try {
            SaldoResponseDTO saldo = gastoService.getSaldo(usuarioId);
            return ResponseEntity.ok(saldo);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * POST /api/gastos
     * Registra un nuevo gasto
     */
    @PostMapping("/gastos")
    public ResponseEntity<?> registrarGasto(@RequestBody GastoRequestDTO request) {
        try {
            GastoResponseDTO gasto = gastoService.registrarGasto(request);
            return ResponseEntity.ok(gasto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * GET /api/gastos/{usuarioId}
     * Lista todos los gastos de un usuario
     */
    @GetMapping("/gastos/{usuarioId}")
    public ResponseEntity<List<GastoResponseDTO>> listarGastos(@PathVariable Integer usuarioId) {
        try {
            List<GastoResponseDTO> gastos = gastoService.listarGastos(usuarioId);
            return ResponseEntity.ok(gastos);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * GET /api/categorias
     * Lista todas las categorías disponibles
     */
    @GetMapping("/categorias")
    public ResponseEntity<List<Categoria>> listarCategorias() {
        List<Categoria> categorias = gastoService.listarCategorias();
        return ResponseEntity.ok(categorias);
    }

    /**
     * GET /api/usuarios
     * Lista todos los usuarios
     */
    @GetMapping("/usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        List<Usuario> usuarios = gastoService.listarUsuarios();
        return ResponseEntity.ok(usuarios);
    }
}