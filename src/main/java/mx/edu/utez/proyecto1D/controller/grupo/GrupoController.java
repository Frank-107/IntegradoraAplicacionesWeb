package mx.edu.utez.proyecto1D.controller.grupo;

import jakarta.validation.Valid;
import mx.edu.utez.proyecto1D.dto.estudiante.ResponseGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.RequestGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.RequestModificarGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.ResponseAvanceGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.ResponseGrupoDetalleDTO;
import mx.edu.utez.proyecto1D.service.grupo.GrupoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin({"*"})
@RequestMapping("/grupo")
public class GrupoController {

    private final GrupoService grupoService;

    public GrupoController(GrupoService grupoService) {
        this.grupoService = grupoService;
    }

    @GetMapping
    public ResponseEntity<List<ResponseGrupoDTO>> listar(@RequestParam(required = false) Long generacionId,
                                                         @RequestParam(required = false) Long carreraId) {
        return ResponseEntity.ok(grupoService.listar(generacionId, carreraId));
    }

    @GetMapping("/avance")
    public ResponseEntity<List<ResponseAvanceGrupoDTO>> consultarAvance(@RequestParam(required = false) Long generacionId,
                                                                        @RequestParam(required = false) Long carreraId) {
        return ResponseEntity.ok(grupoService.consultarAvance(generacionId, carreraId));
    }

    @GetMapping("/{id}/avance")
    public ResponseEntity<ResponseAvanceGrupoDTO> consultarAvancePorGrupo(@PathVariable Long id) {
        return ResponseEntity.ok(grupoService.consultarAvancePorGrupo(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseGrupoDetalleDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(grupoService.getById(id));
    }

    @GetMapping("/generacion/{idGeneracion}")
    public ResponseEntity<List<ResponseGrupoDTO>> getByGeneracion(@PathVariable Long idGeneracion) {
        return ResponseEntity.ok(grupoService.findByGeneracion(idGeneracion));
    }

    @PostMapping
    public ResponseEntity<ResponseGrupoDTO> crear(@RequestBody @Valid RequestGrupoDTO payload) {
        return ResponseEntity.status(201).body(grupoService.crear(payload));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseGrupoDTO> modificar(@PathVariable Long id,
                                                      @RequestBody @Valid RequestModificarGrupoDTO payload) {
        return ResponseEntity.ok(grupoService.modificar(id, payload));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        grupoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}