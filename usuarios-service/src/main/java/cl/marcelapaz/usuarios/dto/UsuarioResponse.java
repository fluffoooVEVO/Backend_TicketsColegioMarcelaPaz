package cl.marcelapaz.usuarios.dto;

import cl.marcelapaz.usuarios.model.Rol;
import cl.marcelapaz.usuarios.model.Usuario;

public record UsuarioResponse(Long id, String nombre, String email, Rol rol) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol());
    }
}
