package com.utez.ferreteria.dto;

import com.utez.ferreteria.enums.Rol;
import com.utez.ferreteria.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UsuarioResponseDTO {
    private Integer id_usuario;
    private Rol rol;
    private String nombre_completo;
    private String correo;
    private Boolean activo;

    public static UsuarioResponseDTO fromEntity(Usuario u) {
        return new UsuarioResponseDTO(
                u.getId_usuario(),
                u.getRol(),
                u.getNombre_completo(),
                u.getCorreo(),
                u.getActivo()
        );
    }
}