package mx.edu.utez.proyecto1D.controller.profesor;

import jakarta.validation.Valid;
import mx.edu.utez.proyecto1D.dto.RequestProfesorDTO;
import mx.edu.utez.proyecto1D.dto.UpdateProfesorDTO;
import mx.edu.utez.proyecto1D.model.profesor.Profesor;
import mx.edu.utez.proyecto1D.service.profesor.ProfesorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/profesores")
public class ProfesorController {

    private final ProfesorService profesorService;

    public ProfesorController(ProfesorService profesorService) {
        this.profesorService = profesorService;
    }

    @PostMapping
    public ResponseEntity<Profesor> addProfesor(@Valid @RequestBody RequestProfesorDTO payload) {
        return new ResponseEntity<>(profesorService.addProfesor(payload), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Profesor>> getAll() {
        return ResponseEntity.ok(profesorService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Profesor> getById(@PathVariable Long id) {
        return ResponseEntity.ok(profesorService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Profesor> update(@PathVariable Long id, @Valid @RequestBody UpdateProfesorDTO payload) {
        return ResponseEntity.ok(profesorService.update(id, payload));
    }
}