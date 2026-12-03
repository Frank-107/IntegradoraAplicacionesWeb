package mx.edu.utez.proyecto1D.controller.usuario;

import jakarta.validation.Valid;
import mx.edu.utez.proyecto1D.dto.usuario.RequestCambiarEstadoUsuarioDTO;
import mx.edu.utez.proyecto1D.dto.usuario.RequestModificarUsuarioDTO;
import mx.edu.utez.proyecto1D.dto.usuario.RequestUsuarioDTO;
import mx.edu.utez.proyecto1D.dto.usuario.ResponseUsuarioDTO;
import mx.edu.utez.proyecto1D.model.usuario.EstadoUsuario;
import mx.edu.utez.proyecto1D.model.usuario.RolUsuario;
import mx.edu.utez.proyecto1D.service.usuario.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin({"*"})
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<ResponseUsuarioDTO> crear(@RequestBody @Valid RequestUsuarioDTO payload) {
        return ResponseEntity.status(201).body(usuarioService.crear(payload));
    }

    @GetMapping
    public ResponseEntity<List<ResponseUsuarioDTO>> listar(@RequestParam(required = false) RolUsuario rol,
                                                           @RequestParam(required = false) EstadoUsuario estado) {
        return ResponseEntity.ok(usuarioService.listar(rol, estado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseUsuarioDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseUsuarioDTO> modificar(@PathVariable Long id,
                                                        @RequestBody @Valid RequestModificarUsuarioDTO payload) {
        return ResponseEntity.ok(usuarioService.modificar(id, payload));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ResponseUsuarioDTO> cambiarEstado(@PathVariable Long id,
                                                            @RequestBody @Valid RequestCambiarEstadoUsuarioDTO payload) {
        return ResponseEntity.ok(usuarioService.cambiarEstado(id, payload.getEstado()));
    }
}
