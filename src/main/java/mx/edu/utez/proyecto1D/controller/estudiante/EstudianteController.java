package mx.edu.utez.proyecto1D.controller.estudiante;

import jakarta.validation.Valid;
import mx.edu.utez.proyecto1D.dto.estudiante.*;
import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import mx.edu.utez.proyecto1D.service.estudiante.EstudianteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin({"*"})
@RequestMapping("/estudiante")
public class EstudianteController {
    private final EstudianteService estudianteService;

    public EstudianteController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    @PostMapping
    public ResponseEntity<ResponseEstudianteDTO> addEstudiante(@RequestBody @Valid RequestEstudianteDTO payload) {
        return ResponseEntity.status(201).body(estudianteService.addEstudiante(payload));
    }

    @GetMapping
    public ResponseEntity<List<ResponseEstudianteDTO>> listar(@RequestParam(required = false) Long idGrupo,
                                                              @RequestParam(required = false) Long idGeneracion,
                                                              @RequestParam(required = false) Long idCarrera,
                                                              @RequestParam(required = false) EstadoEstudiante estado) {
        return ResponseEntity.ok(estudianteService.listar(idGrupo, idGeneracion, idCarrera, estado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseEstudianteDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(estudianteService.getById(id));
    }

    @GetMapping("/matricula/{matricula}")
    public ResponseEntity<ResponseEstudianteDTO> getByMatricula(@PathVariable String matricula) {
        return ResponseEntity.ok(estudianteService.getByMatricula(matricula));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseEstudianteDTO> modificar(@PathVariable Long id,
                                                           @RequestBody @Valid RequestModificarEstudianteDTO payload) {
        return ResponseEntity.ok(estudianteService.modificar(id, payload));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ResponseEstudianteDTO> cambiarEstado(@PathVariable Long id,
                                                               @RequestBody @Valid RequestCambiarEstadoDTO payload) {
        return ResponseEntity.ok(estudianteService.cambiarEstado(id, payload.getEstado()));
    }

    @PatchMapping("/{id}/grupo")
    public ResponseEntity<ResponseEstudianteDTO> cambiarGrupo(@PathVariable Long id,
                                                              @RequestBody @Valid RequestCambiarGrupoDTO payload) {
        return ResponseEntity.ok(estudianteService.cambiarGrupo(id, payload.getIdGrupo()));
    }

    @GetMapping("/{id}/historial")
    public ResponseEntity<ResponseHistorialAcademicoDTO> consultarHistorial(@PathVariable Long id) {
        return ResponseEntity.ok(estudianteService.consultarHistorial(id));
    }
}
