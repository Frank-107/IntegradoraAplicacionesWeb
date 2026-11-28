package mx.edu.utez.proyecto1D.controller.profesor;

import mx.edu.utez.proyecto1D.dto.profesor.ResponseGrupoMateriasDTO;
import mx.edu.utez.proyecto1D.dto.profesor.ResponseHojaCalificacionesDTO;
import mx.edu.utez.proyecto1D.service.profesor.ProfesorGrupoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin({"*"})
@RequestMapping("/profesor")
public class ProfesorGrupoController {

    private final ProfesorGrupoService profesorGrupoService;

    public ProfesorGrupoController(ProfesorGrupoService profesorGrupoService) {
        this.profesorGrupoService = profesorGrupoService;
    }

    // S-37
    @GetMapping("/{id}/grupos")
    public ResponseEntity<List<ResponseGrupoMateriasDTO>> misGrupos(@PathVariable Long id) {
        return ResponseEntity.ok(profesorGrupoService.misGrupos(id));
    }

    // S-38
    @GetMapping("/{idProfesor}/grupo/{idGrupo}/materia/{idMateria}")
    public ResponseEntity<ResponseHojaCalificacionesDTO> hoja(@PathVariable Long idProfesor,
                                                              @PathVariable Long idGrupo,
                                                              @PathVariable Long idMateria) {
        return ResponseEntity.ok(profesorGrupoService.hoja(idProfesor, idGrupo, idMateria));
    }
}