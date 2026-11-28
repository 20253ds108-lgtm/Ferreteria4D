package com.utez.ferreteria.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class VentaRequestDTO {
    private Integer id_cliente;
    private Integer id_usuario; // esto es opcional hasta integrar login
    private List<DetalleVentaItemDTO> detalles;

    @Data
    public static class DetalleVentaItemDTO {
        private Integer id_producto;
        private BigDecimal cantidad;
    }
}