package cl.marcelapaz.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarPerfilRequest(
        @NotBlank @Size(min = 3, max = 100) String nombre,
        @NotBlank @Email @Size(max = 150) String email
) {
}
