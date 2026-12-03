package mx.edu.utez.proyecto1D.controller.materia;

import jakarta.validation.Valid;
import mx.edu.utez.proyecto1D.dto.RequestMateriaDTO;
import mx.edu.utez.proyecto1D.dto.UpdateMateriaDTO;
import mx.edu.utez.proyecto1D.dto.materia.RequestCambiarProfesorMateriaDTO;
import mx.edu.utez.proyecto1D.model.materia.Materia;
import mx.edu.utez.proyecto1D.service.materia.MateriaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/materias")
public class MateriaController {

    private final MateriaService materiaService;

    public MateriaController(MateriaService materiaService) {
        this.materiaService = materiaService;
    }

    @PostMapping
    public ResponseEntity<Materia> addMateria(@Valid @RequestBody RequestMateriaDTO payload) {
        return new ResponseEntity<>(materiaService.addMateria(payload), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Materia>> getAll(
            @RequestParam(required = false) Long carrera,
            @RequestParam(required = false) Short cuatrimestre) {
        return ResponseEntity.ok(materiaService.findAll(carrera, cuatrimestre));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Materia> getById(@PathVariable Long id) {
        return ResponseEntity.ok(materiaService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Materia> update(@PathVariable Long id, @Valid @RequestBody UpdateMateriaDTO payload) {
        return ResponseEntity.ok(materiaService.update(id, payload));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        materiaService.delete(id);
        return ResponseEntity.ok("Materia eliminada correctamente");
    }

    @PatchMapping("/{id}/profesor")
    public ResponseEntity<Materia> cambiarProfesor(@PathVariable Long id,
                                                   @RequestBody @Valid RequestCambiarProfesorMateriaDTO payload) {
        return ResponseEntity.ok(materiaService.cambiarProfesor(id, payload.getIdProfesor()));
    }
}