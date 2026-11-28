package mx.edu.utez.proyecto1D.controller.carrera;

import jakarta.validation.Valid;
import mx.edu.utez.proyecto1D.dto.carrera.PlanEstudiosDTO;
import mx.edu.utez.proyecto1D.dto.carrera.RequestCarreraDTO;
import mx.edu.utez.proyecto1D.model.carrera.Carrera;
import mx.edu.utez.proyecto1D.service.carrera.CarreraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


//cambios

@RestController
@CrossOrigin("*")
@RequestMapping("/carrera")
public class CarreraController {
    private final CarreraService carreraService;

    @Autowired
    public CarreraController(CarreraService carreraService) {
        this.carreraService = carreraService;
    }





    @GetMapping
    public ResponseEntity<List<Carrera>> getAll(){

        return ResponseEntity.status(200).body(carreraService.findAll());
    }
    @GetMapping("/{id}")
    public ResponseEntity<Carrera> getById(@PathVariable Long id){
        return ResponseEntity.status(200).body(carreraService.getById(id));

    }

    // 3. Registrar una nueva carrera (POST /carrera)
    @PostMapping
    public ResponseEntity<Carrera> create(@RequestBody @Valid RequestCarreraDTO payload) {

        return ResponseEntity.status(200).body(carreraService.save(payload));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Carrera> update(@PathVariable Long id, @Valid @RequestBody RequestCarreraDTO dto) {
        return ResponseEntity.status(200).body(carreraService.update(id, dto));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        carreraService.delete(id);
        return ResponseEntity.status(200).body("Carrera eliminada correctamente");
    }

    @GetMapping("/{id}/plan")
    public ResponseEntity<PlanEstudiosDTO> getPlanEstudios(@PathVariable Long id) {
        return ResponseEntity.status(200).body(carreraService.consultarPlanEstudios(id));
    }

}
