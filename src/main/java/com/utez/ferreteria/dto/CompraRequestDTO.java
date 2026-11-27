package com.utez.ferreteria.dto;


import lombok.Data;
import java.math.BigDecimal;
import java.util.List;


@Data
public class CompraRequestDTO {
    private Integer id_proveedor;
    private Integer id_usuario;
    private List<DetalleCompraItemDTO> detalles;


    @Data
    public static class DetalleCompraItemDTO {
        private Integer id_producto;
        private BigDecimal cantidad;
        private BigDecimal costo_unitario;
        private Boolean actualizar_precio_proveedor;
    }
}