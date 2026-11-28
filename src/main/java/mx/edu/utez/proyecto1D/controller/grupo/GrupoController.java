package mx.edu.utez.proyecto1D.controller.grupo;

import jakarta.validation.Valid;
import mx.edu.utez.proyecto1D.dto.estudiante.ResponseGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.RequestGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.RequestModificarGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.ResponseGrupoDetalleDTO;
import mx.edu.utez.proyecto1D.service.grupo.GrupoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/grupo")
public class GrupoController {

    private final GrupoService grupoService;

    public GrupoController(GrupoService grupoService) {
        this.grupoService = grupoService;
    }

    // S-33
    @PostMapping
    public ResponseEntity<ResponseGrupoDTO> crear(@RequestBody @Valid RequestGrupoDTO payload) {
        return ResponseEntity.status(201).body(grupoService.crear(payload));
    }

    // S-34
    @GetMapping
    public ResponseEntity<List<ResponseGrupoDTO>> listar(@RequestParam(required = false) Long generacionId,
                                                         @RequestParam(required = false) Long carreraId) {
        return ResponseEntity.ok(grupoService.listar(generacionId, carreraId));
    }

    // S-35
    @GetMapping("/{id}")
    public ResponseEntity<ResponseGrupoDetalleDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(grupoService.getById(id));
    }

    // S-36
    @PutMapping("/{id}")
    public ResponseEntity<ResponseGrupoDTO> modificar(@PathVariable Long id,
                                                      @RequestBody @Valid RequestModificarGrupoDTO payload) {
        return ResponseEntity.ok(grupoService.modificar(id, payload));
    }
}