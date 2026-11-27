package com.utez.ferreteria.service;

import com.utez.ferreteria.enums.ModalidadVenta;
import com.utez.ferreteria.model.Categoria;
import com.utez.ferreteria.model.Producto;
import com.utez.ferreteria.model.Proveedor;
import com.utez.ferreteria.repository.CategoriaRepository;
import com.utez.ferreteria.repository.ProductoRepository;
import com.utez.ferreteria.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;
    private final CategoriaRepository categoriaRepository;

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    public List<Producto> listarActivos() {
        return productoRepository.findByActivoTrue();
    }

    public List<Producto> listarPorProveedor(Integer idProveedor) {
        return productoRepository.findByProveedorId(idProveedor);
    }

    public Producto guardar(Producto producto) {
        validarYCompletarDatos(producto, null);
        if (producto.getActivo() == null) {
            producto.setActivo(true);
        }
        return productoRepository.save(producto);
    }

    public Producto actualizar(Integer id, Producto datos) {
        Producto existente = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));

        validarYCompletarDatos(datos, id);

        existente.setProveedor(datos.getProveedor());
        existente.setCategoria(datos.getCategoria());
        existente.setCodigo_interno(datos.getCodigo_interno());
        existente.setNombre(datos.getNombre());
        existente.setModalidad_venta(datos.getModalidad_venta());
        existente.setUnidad_medida(datos.getUnidad_medida());
        existente.setPrecio_proveedor(datos.getPrecio_proveedor());
        existente.setPrecio_venta(datos.getPrecio_venta());
        existente.setVenta_minima(datos.getVenta_minima());
        existente.setExistencia(datos.getExistencia());
        existente.setUbicacion(datos.getUbicacion());
        if (datos.getActivo() != null) {
            existente.setActivo(datos.getActivo());
        }

        return productoRepository.save(existente);
    }

    public Producto cambiarEstado(Integer id, Boolean activo) {
        Producto existente = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
        existente.setActivo(activo);
        return productoRepository.save(existente);
    }

    private void validarYCompletarDatos(Producto p, Integer idActual) {
        if (p.getCodigo_interno() == null || p.getCodigo_interno().isBlank()) {
            throw new IllegalArgumentException("El código interno es obligatorio.");
        }
        Optional<Producto> duplicado = productoRepository.findByCodigoInterno(p.getCodigo_interno().trim());
        if (duplicado.isPresent() && !duplicado.get().getId_producto().equals(idActual)) {
            throw new IllegalArgumentException("Ya existe otro producto con ese código interno.");
        }

        if (p.getNombre() == null || p.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }

        if (p.getProveedor() == null || p.getProveedor().getId_proveedor() == null) {
            throw new IllegalArgumentException("Debe asignar un proveedor único al producto.");
        }
        Proveedor prov = proveedorRepository.findById(p.getProveedor().getId_proveedor())
                .orElseThrow(() -> new IllegalArgumentException("El proveedor seleccionado no existe."));
        p.setProveedor(prov);

        if (p.getCategoria() == null || p.getCategoria().getId_categoria() == null) {
            throw new IllegalArgumentException("Debe asignar una categoría al producto.");
        }
        Categoria cat = categoriaRepository.findById(p.getCategoria().getId_categoria())
                .orElseThrow(() -> new IllegalArgumentException("La categoría seleccionada no existe."));
        p.setCategoria(cat);

        if (p.getModalidad_venta() == null) {
            throw new IllegalArgumentException("La modalidad de venta (pieza o medida) es obligatoria.");
        }

        if (p.getModalidad_venta() == ModalidadVenta.medida) {
            if (p.getUnidad_medida() == null || p.getUnidad_medida().isBlank()) {
                throw new IllegalArgumentException("La unidad de medida (ej. metro, kg, litro) es obligatoria para modalidad por medida.");
            }
        } else if (p.getUnidad_medida() == null || p.getUnidad_medida().isBlank()) {
            p.setUnidad_medida("pieza");
        }

        if (p.getPrecio_proveedor() == null || p.getPrecio_proveedor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio de proveedor debe ser mayor a 0.");
        }
        if (p.getPrecio_venta() == null || p.getPrecio_venta().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio de venta debe ser mayor a 0.");
        }

        if (p.getVenta_minima() == null) {
            p.setVenta_minima(BigDecimal.ONE);
        } else if (p.getVenta_minima().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La venta mínima debe ser mayor a 0.");
        }

        if (p.getExistencia() == null) {
            p.setExistencia(BigDecimal.ZERO);
        } else if (p.getExistencia().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("La existencia no puede ser negativa.");
        }
    }
}