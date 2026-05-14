package com.gestoragastos.bank_expense_app.service;

import com.gestoragastos.bank_expense_app.client.BankApiClient;
import com.gestoragastos.bank_expense_app.dto.GastoRequestDTO;
import com.gestoragastos.bank_expense_app.dto.GastoResponseDTO;
import com.gestoragastos.bank_expense_app.dto.SaldoResponseDTO;
import com.gestoragastos.bank_expense_app.entity.Categoria;
import com.gestoragastos.bank_expense_app.entity.Gasto;
import com.gestoragastos.bank_expense_app.entity.SincronizacionSaldo;
import com.gestoragastos.bank_expense_app.entity.Usuario;
import com.gestoragastos.bank_expense_app.repository.CategoriaRepository;
import com.gestoragastos.bank_expense_app.repository.GastoRepository;
import com.gestoragastos.bank_expense_app.repository.SincronizacionRepository;
import com.gestoragastos.bank_expense_app.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GastoService {

    private final BankApiClient bankApiClient;
    private final GastoRepository gastoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final SincronizacionRepository sincronizacionRepository;

    // Nombre exacto de la categoría especial
    private static final String CATEGORIA_ESPECIAL = "Orejas de Pollo";
    private static final BigDecimal MONTO_POR_TAMALBIT = new BigDecimal("10");

    /**
     * Obtiene el saldo actual desde la API del banco
     */
    public SaldoResponseDTO getSaldo(Integer usuarioId) {
        // Consultar saldo real a la API
        BigDecimal saldoApi = bankApiClient.getBalance();

        // Buscar sincronización local
        SincronizacionSaldo sync = sincronizacionRepository
                .findByUsuarioId(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Actualizar saldo local con el de la API
        sync.setSaldoApi(saldoApi);
        sync.setSaldoLocal(saldoApi);
        sincronizacionRepository.save(sync);

        // Calcular tamalbits totales
        Integer tamalbits = gastoRepository.sumTamalbitsByUsuarioId(usuarioId);

        SaldoResponseDTO response = new SaldoResponseDTO();
        response.setSaldoApi(saldoApi);
        response.setSaldoLocal(saldoApi);
        response.setTamalbitsTotales(tamalbits != null ? tamalbits : 0);
        response.setSincronizado(true);

        return response;
    }

    /**
     * Registra un gasto:
     * 1. Verifica saldo suficiente
     * 2. Descuenta en la API
     * 3. Guarda en BD
     * 4. Calcula Tamalbits si aplica
     */
    @Transactional
    public GastoResponseDTO registrarGasto(GastoRequestDTO request) {
        // 1. Buscar usuario y categoría
        Usuario usuario = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        // 2. Verificar saldo actual en la API
        BigDecimal saldoActual = bankApiClient.getBalance();
        if (saldoActual.compareTo(request.getMonto()) < 0) {
            throw new RuntimeException("Saldo insuficiente. Saldo actual: " + saldoActual);
        }

        // 3. Descontar saldo en la API
        BigDecimal nuevoSaldo = bankApiClient.deductBalance(request.getMonto());
        log.info("Saldo descontado exitosamente. Nuevo saldo: {}", nuevoSaldo);

        // 4. Calcular Tamalbits si la categoría es "Orejas de Pollo"
        int tamalbitsGanados = 0;
        if (CATEGORIA_ESPECIAL.equalsIgnoreCase(categoria.getNombre())) {
            tamalbitsGanados = request.getMonto()
                    .divide(MONTO_POR_TAMALBIT, 0, RoundingMode.FLOOR)
                    .intValue();
            log.info("Tamalbits ganados: {}", tamalbitsGanados);
        }

        // 5. Guardar gasto en BD
        Gasto gasto = new Gasto();
        gasto.setUsuario(usuario);
        gasto.setMonto(request.getMonto());
        gasto.setCategoria(categoria);
        gasto.setDescripcion(request.getDescripcion());
        gasto.setTamalbitGanados(tamalbitsGanados);
        gasto.setSincronizado(true);
        gastoRepository.save(gasto);

        // 6. Actualizar sincronización de saldo
        SincronizacionSaldo sync = sincronizacionRepository
                .findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new RuntimeException("Sincronización no encontrada"));
        sync.setSaldoApi(nuevoSaldo);
        sync.setSaldoLocal(nuevoSaldo);
        sincronizacionRepository.save(sync);

        // 7. Construir respuesta
        GastoResponseDTO response = new GastoResponseDTO();
        response.setId(gasto.getId());
        response.setUsuarioNombre(usuario.getNombre());
        response.setMonto(gasto.getMonto());
        response.setCategoriaNombre(categoria.getNombre());
        response.setDescripcion(gasto.getDescripcion());
        response.setTamalbitGanados(tamalbitsGanados);
        response.setFechaGasto(gasto.getFechaGasto());

        return response;
    }

    /**
     * Lista todos los gastos de un usuario
     */
    public List<GastoResponseDTO> listarGastos(Integer usuarioId) {
        return gastoRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(gasto -> {
                    GastoResponseDTO dto = new GastoResponseDTO();
                    dto.setId(gasto.getId());
                    dto.setUsuarioNombre(gasto.getUsuario().getNombre());
                    dto.setMonto(gasto.getMonto());
                    dto.setCategoriaNombre(gasto.getCategoria().getNombre());
                    dto.setDescripcion(gasto.getDescripcion());
                    dto.setTamalbitGanados(gasto.getTamalbitGanados());
                    dto.setFechaGasto(gasto.getFechaGasto());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * Lista todas las categorías
     */
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    /**
     * Lista todos los usuarios
     */
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }
}