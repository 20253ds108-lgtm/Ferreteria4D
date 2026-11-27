package com.utez.ferreteria.service;


import com.utez.ferreteria.dto.CompraRequestDTO;
import com.utez.ferreteria.model.*;
import com.utez.ferreteria.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class CompraService {


    private final CompraRepository compraRepository;
    private final DetalleCompraRepository detalleCompraRepository;
    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;


    public List<Compra> listarTodas() {
        return compraRepository.findAll();
    }


    public List<DetalleCompra> listarDetallesPorCompra(Integer idCompra) {
        return detalleCompraRepository.findByCompraId(idCompra);
    }


    @Transactional
    public Compra registrarCompra(CompraRequestDTO dto) {
        if (dto.getId_proveedor() == null) {
            throw new IllegalArgumentException("Debe seleccionar un proveedor para la compra.");
        }
        if (dto.getDetalles() == null || dto.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos un producto a la compra.");
        }


        Proveedor proveedor = proveedorRepository.findById(dto.getId_proveedor())
                .orElseThrow(() -> new IllegalArgumentException("El proveedor seleccionado no existe."));


        Usuario usuario = null;
        if (dto.getId_usuario() != null) {
            usuario = usuarioRepository.findById(dto.getId_usuario())
                    .orElseThrow(() -> new IllegalArgumentException("El usuario especificado no existe."));
            if (Boolean.FALSE.equals(usuario.getActivo())) {
                throw new IllegalArgumentException("Un usuario desactivado no puede registrar compras.");
            }
        }


        Compra compra = new Compra();
        compra.setProveedor(proveedor);
        compra.setUsuario(usuario);
        compra.setFecha_compra(LocalDateTime.now());
        compra.setTotal_compra(BigDecimal.ZERO);
        compra = compraRepository.save(compra);


        BigDecimal totalCompra = BigDecimal.ZERO;
        List<DetalleCompra> detallesGuardados = new ArrayList<>();


        for (CompraRequestDTO.DetalleCompraItemDTO item : dto.getDetalles()) {
            if (item.getId_producto() == null) {
                throw new IllegalArgumentException("Uno de los renglones no tiene producto seleccionado.");
            }
            Producto producto = productoRepository.findById(item.getId_producto())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado (ID: " + item.getId_producto() + ")."));


            // Regla de negocio: solo productos cuyo proveedor sea el de esa compra
            if (!producto.getProveedor().getId_proveedor().equals(proveedor.getId_proveedor())) {
                throw new IllegalArgumentException(
                        "El producto '" + producto.getNombre() + "' no pertenece al proveedor '" + proveedor.getNombre_empresa() + "'."
                );
            }


            if (item.getCantidad() == null || item.getCantidad().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("La cantidad para '" + producto.getNombre() + "' debe ser mayor a 0.");
            }
            if (item.getCosto_unitario() == null || item.getCosto_unitario().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El costo unitario para '" + producto.getNombre() + "' debe ser mayor a 0.");
            }


            BigDecimal subtotal = item.getCantidad()
                    .multiply(item.getCosto_unitario())
                    .setScale(2, RoundingMode.HALF_UP);


            DetalleCompra detalle = new DetalleCompra();
            detalle.setCompra(compra);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setCosto_unitario(item.getCosto_unitario());
            detalle.setSubtotal(subtotal);
            detallesGuardados.add(detalle);


            // Incrementar existencia
            BigDecimal stockActual = producto.getExistencia() != null ? producto.getExistencia() : BigDecimal.ZERO;
            producto.setExistencia(stockActual.add(item.getCantidad()));


            // Actualizar precio de proveedor si se indicó
            if (Boolean.TRUE.equals(item.getActualizar_precio_proveedor())) {
                producto.setPrecio_proveedor(item.getCosto_unitario());
            }


            productoRepository.save(producto);
            totalCompra = totalCompra.add(subtotal);
        }


        detalleCompraRepository.saveAll(detallesGuardados);
        compra.setTotal_compra(totalCompra.setScale(2, RoundingMode.HALF_UP));
        return compraRepository.save(compra);
    }
}