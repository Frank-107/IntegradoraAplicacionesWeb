package mx.edu.utez.proyecto1D.controller.estudiante;

import jakarta.validation.Valid;
import mx.edu.utez.proyecto1D.dto.estudiante.*;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import mx.edu.utez.proyecto1D.service.estudiante.EstudianteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin({"*"})
@RequestMapping("/estudiante")
public class EstudianteController {
    private final EstudianteService estudianteService;

    public EstudianteController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    @PostMapping("/add")
    public ResponseEntity<Estudiante> addEstudiante(@RequestBody @Valid RequestEstudianteDTO payload) {
        return ResponseEntity.status(201).body(estudianteService.addEstudiante(payload));
    }

    // S-09
    @GetMapping("/{id}")
    public ResponseEntity<ResponseEstudianteDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(estudianteService.getById(id));
    }

    // S-09
    @GetMapping("/matricula/{matricula}")
    public ResponseEntity<ResponseEstudianteDTO> getByMatricula(@PathVariable String matricula) {
        return ResponseEntity.ok(estudianteService.getByMatricula(matricula));
    }

    // S-10
    @PutMapping("/{id}")
    public ResponseEntity<ResponseEstudianteDTO> modificar(@PathVariable Long id,
                                                           @RequestBody @Valid RequestModificarEstudianteDTO payload) {
        return ResponseEntity.ok(estudianteService.modificar(id, payload));
    }

    // S-11
    @PatchMapping("/{id}/estado")
    public ResponseEntity<ResponseEstudianteDTO> cambiarEstado(@PathVariable Long id,
                                                               @RequestBody @Valid RequestCambiarEstadoDTO payload) {
        return ResponseEntity.ok(estudianteService.cambiarEstado(id, payload.getEstado()));
    }

    // S-12
    @PatchMapping("/{id}/grupo")
    public ResponseEntity<ResponseEstudianteDTO> cambiarGrupo(@PathVariable Long id,
                                                              @RequestBody @Valid RequestCambiarGrupoDTO payload) {
        return ResponseEntity.ok(estudianteService.cambiarGrupo(id, payload.getIdGrupo()));
    }
}