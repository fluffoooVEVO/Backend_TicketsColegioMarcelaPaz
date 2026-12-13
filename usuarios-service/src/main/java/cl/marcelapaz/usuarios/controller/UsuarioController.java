package cl.marcelapaz.usuarios.controller;

import cl.marcelapaz.usuarios.dto.ActualizarPerfilRequest;
import cl.marcelapaz.usuarios.dto.LoginRequest;
import cl.marcelapaz.usuarios.dto.RecuperarRequest;
import cl.marcelapaz.usuarios.dto.RecuperarResponse;
import cl.marcelapaz.usuarios.dto.RestablecerRequest;
import cl.marcelapaz.usuarios.dto.RegistroRequest;
import cl.marcelapaz.usuarios.dto.UsuarioResponse;
import cl.marcelapaz.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService service;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return service.registrar(request);
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @PostMapping("/recuperar")
    public RecuperarResponse solicitarRecuperacion(@Valid @RequestBody RecuperarRequest request) {
        return service.solicitarRecuperacion(request);
    }

    @PostMapping("/restablecer")
    public UsuarioResponse restablecer(@Valid @RequestBody RestablecerRequest request) {
        return service.restablecer(request);
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizarPerfil(@PathVariable Long id, @Valid @RequestBody ActualizarPerfilRequest request) {
        return service.actualizarPerfil(id, request);
    }
}
