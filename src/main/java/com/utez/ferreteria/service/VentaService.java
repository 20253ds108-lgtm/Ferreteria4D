package com.utez.ferreteria.service;

import com.utez.ferreteria.dto.VentaRequestDTO;
import com.utez.ferreteria.model.*;
import com.utez.ferreteria.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public List<Venta> listarTodas() {
        return ventaRepository.findAll();
    }

    public List<DetalleVenta> listarDetallesPorVenta(Integer idVenta) {
        return detalleVentaRepository.findByVentaId(idVenta);
    }

    @Transactional
    public Venta registrarVenta(VentaRequestDTO dto) {
        if (dto.getDetalles() == null || dto.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos un producto a la venta.");
        }

        Cliente cliente = null;
        if (dto.getId_cliente() != null) {
            cliente = clienteRepository.findById(dto.getId_cliente())
                    .orElseThrow(() -> new IllegalArgumentException("El cliente seleccionado no existe."));
        }

        Usuario usuario = null;
        if (dto.getId_usuario() != null) {
            usuario = usuarioRepository.findById(dto.getId_usuario())
                    .orElseThrow(() -> new IllegalArgumentException("El usuario especificado no existe."));
            if (Boolean.FALSE.equals(usuario.getActivo())) {
                throw new IllegalArgumentException("Un usuario desactivado no puede registrar ventas.");
            }
        }

        // Esto de aqui es para agrupar cantidades por producto y evitar duplicados en la venta
        Map<Integer, BigDecimal> cantidadesPorProducto = new LinkedHashMap<>();
        for (VentaRequestDTO.DetalleVentaItemDTO item : dto.getDetalles()) {
            if (item.getId_producto() == null) {
                throw new IllegalArgumentException("Uno de los renglones no tiene producto seleccionado.");
            }
            if (item.getCantidad() == null || item.getCantidad().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Todas las cantidades deben ser mayores a 0.");
            }
            cantidadesPorProducto.merge(item.getId_producto(), item.getCantidad(), BigDecimal::add);
        }

        Venta venta = new Venta();
        venta.setCliente(cliente);
        venta.setUsuario(usuario);
        venta.setFecha_venta(LocalDateTime.now());
        venta.setTotal_venta(BigDecimal.ZERO);
        venta = ventaRepository.save(venta);

        BigDecimal totalVenta = BigDecimal.ZERO;
        List<DetalleVenta> detallesGuardados = new ArrayList<>();

        for (Map.Entry<Integer, BigDecimal> entry : cantidadesPorProducto.entrySet()) {
            Integer idProducto = entry.getKey();
            BigDecimal cantidadSolicitada = entry.getValue();

            Producto producto = productoRepository.findById(idProducto)
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado (ID: " + idProducto + ")."));

            // Esta es la primera regla, solo productos activos pueden venderse
            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new IllegalArgumentException(
                        "El producto '" + producto.getNombre() + "' está inactivo y no puede venderse."
                );
            }

            // Esta es la segunda regla, validar venta minima
            BigDecimal ventaMinima = producto.getVenta_minima() != null ? producto.getVenta_minima() : BigDecimal.ONE;
            if (cantidadSolicitada.compareTo(ventaMinima) < 0) {
                throw new IllegalArgumentException(
                        "Cantidad rechazada para '" + producto.getNombre() + "': el mínimo de venta es "
                                + ventaMinima + " " + producto.getUnidad_medida() + "."
                );
            }

            // Esta es la tercera regla, validar existencia disponible sin permitir stock negativo
            BigDecimal stockActual = producto.getExistencia() != null ? producto.getExistencia() : BigDecimal.ZERO;
            if (cantidadSolicitada.compareTo(stockActual) > 0) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para '" + producto.getNombre() + "': disponible "
                                + stockActual + " " + producto.getUnidad_medida()
                                + ", solicitado " + cantidadSolicitada + "."
                );
            }

            // Esta es la cuarta regla, congelar precio de venta actual del catalogo
            BigDecimal precioCapturado = producto.getPrecio_venta();
            BigDecimal subtotal = cantidadSolicitada
                    .multiply(precioCapturado)
                    .setScale(2, RoundingMode.HALF_UP);

            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidadSolicitada);
            detalle.setPrecio_venta_capturado(precioCapturado);
            detalle.setSubtotal(subtotal);
            detallesGuardados.add(detalle);

            // Descontar inventario
            producto.setExistencia(stockActual.subtract(cantidadSolicitada));
            productoRepository.save(producto);

            totalVenta = totalVenta.add(subtotal);
        }

        detalleVentaRepository.saveAll(detallesGuardados);
        venta.setTotal_venta(totalVenta.setScale(2, RoundingMode.HALF_UP));
        return ventaRepository.save(venta);
    }
}