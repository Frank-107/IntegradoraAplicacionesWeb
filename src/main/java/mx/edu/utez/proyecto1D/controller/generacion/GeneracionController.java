package mx.edu.utez.proyecto1D.controller.generacion;

import jakarta.validation.Valid;
import mx.edu.utez.proyecto1D.dto.generacion.RequestGeneracionDTO;
import mx.edu.utez.proyecto1D.dto.generacion.RequestModificarGeneracionDTO;
import mx.edu.utez.proyecto1D.dto.generacion.ResponseGeneracionDTO;
import mx.edu.utez.proyecto1D.service.generacion.GeneracionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin("*")
@RequestMapping("/generacion")
public class GeneracionController {

    private final GeneracionService generacionService;

    public GeneracionController(GeneracionService generacionService) {
        this.generacionService = generacionService;
    }

    // S-28
    @PostMapping
    public ResponseEntity<ResponseGeneracionDTO> crear(@RequestBody @Valid RequestGeneracionDTO payload) {
        return ResponseEntity.status(201).body(generacionService.crear(payload));
    }

    // S-29
    @GetMapping
    public ResponseEntity<List<ResponseGeneracionDTO>> listar(@RequestParam(required = false) Long carreraId) {
        return ResponseEntity.ok(generacionService.listar(carreraId));
    }

    // S-30
    @GetMapping("/{id}")
    public ResponseEntity<ResponseGeneracionDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(generacionService.getById(id));
    }

    // S-31
    @PutMapping("/{id}")
    public ResponseEntity<ResponseGeneracionDTO> modificar(@PathVariable Long id,
                                                           @RequestBody @Valid RequestModificarGeneracionDTO payload) {
        return ResponseEntity.ok(generacionService.modificar(id, payload));
    }

    // S-32
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        generacionService.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Generación eliminada correctamente"));
    }
}
