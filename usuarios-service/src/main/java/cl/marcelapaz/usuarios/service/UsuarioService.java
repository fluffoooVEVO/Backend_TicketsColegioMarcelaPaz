package cl.marcelapaz.usuarios.service;

import cl.marcelapaz.usuarios.dto.ActualizarPerfilRequest;
import cl.marcelapaz.usuarios.dto.LoginRequest;
import cl.marcelapaz.usuarios.dto.RecuperarRequest;
import cl.marcelapaz.usuarios.dto.RecuperarResponse;
import cl.marcelapaz.usuarios.dto.RestablecerRequest;
import cl.marcelapaz.usuarios.dto.RegistroRequest;
import cl.marcelapaz.usuarios.dto.UsuarioResponse;
import cl.marcelapaz.usuarios.model.Rol;
import cl.marcelapaz.usuarios.model.Usuario;
import cl.marcelapaz.usuarios.repository.UsuarioRepository;
import java.security.SecureRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;
    private static final long DIEZ_MINUTOS = 10 * 60 * 1000L;

    private final SecureRandom random = new SecureRandom();
    private final PasswordEncoder passwordEncoder;

    public UsuarioResponse registrar(RegistroRequest request) {
        String email = normalizar(request.email());
        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setRol(request.rol() != null ? request.rol() : Rol.DOCENTE);
        return UsuarioResponse.desde(repository.save(usuario));
    }

    public UsuarioResponse login(LoginRequest request) {
        Usuario usuario = repository.findByEmail(normalizar(request.email()))
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        return UsuarioResponse.desde(usuario);
    }

    public UsuarioResponse buscar(Long id) {
        return repository.findById(id)
                .map(UsuarioResponse::desde)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public UsuarioResponse actualizarPerfil(Long id, ActualizarPerfilRequest request) {
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        String email = normalizar(request.email());
        if (!email.equals(usuario.getEmail()) && repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        return UsuarioResponse.desde(repository.save(usuario));
    }

    public RecuperarResponse solicitarRecuperacion(RecuperarRequest request) {
        Usuario usuario = repository.findByEmail(normalizar(request.email()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una cuenta con ese correo"));
        String codigo = String.format("%06d", random.nextInt(1_000_000));
        usuario.setCodigoRecuperacion(codigo);
        usuario.setCodigoExpira(System.currentTimeMillis() + DIEZ_MINUTOS);
        repository.save(usuario);
        return new RecuperarResponse("Código generado. Vence en 10 minutos.", codigo);
    }

    public UsuarioResponse restablecer(RestablecerRequest request) {
        Usuario usuario = repository.findByEmail(normalizar(request.email()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una cuenta con ese correo"));
        boolean valido = request.codigo().equals(usuario.getCodigoRecuperacion())
                && usuario.getCodigoExpira() != null
                && usuario.getCodigoExpira() > System.currentTimeMillis();
        if (!valido) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código inválido o vencido");
        }
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setCodigoRecuperacion(null);
        usuario.setCodigoExpira(null);
        return UsuarioResponse.desde(repository.save(usuario));
    }

    private String normalizar(String email) {
        return email.trim().toLowerCase();
    }
}
