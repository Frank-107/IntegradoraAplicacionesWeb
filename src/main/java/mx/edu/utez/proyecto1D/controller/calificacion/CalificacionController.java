package mx.edu.utez.proyecto1D.controller.calificacion;

import jakarta.validation.Valid;
import mx.edu.utez.proyecto1D.dto.calificacion.RequestCalificacionDTO;
import mx.edu.utez.proyecto1D.dto.calificacion.RequestLoteCalificacionesDTO;
import mx.edu.utez.proyecto1D.dto.calificacion.ResponseCalificacionDTO;
import mx.edu.utez.proyecto1D.service.calificacion.CalificacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin({"*"})
@RequestMapping("/calificaciones")
public class CalificacionController {

    private final CalificacionService calificacionService;

    public CalificacionController(CalificacionService calificacionService) {
        this.calificacionService = calificacionService;
    }

    // S-39
    @PostMapping
    public ResponseEntity<ResponseCalificacionDTO> guardar(@RequestBody @Valid RequestCalificacionDTO payload) {
        return ResponseEntity.ok(calificacionService.guardar(payload));
    }

    // S-40
    @PostMapping("/lote")
    public ResponseEntity<List<ResponseCalificacionDTO>> guardarLote(@RequestBody @Valid RequestLoteCalificacionesDTO payload) {
        return ResponseEntity.ok(calificacionService.guardarLote(payload));
    }
}