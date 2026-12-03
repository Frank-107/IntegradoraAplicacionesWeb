package mx.edu.utez.proyecto1D.service.carrera;

import jakarta.transaction.Transactional;
import mx.edu.utez.proyecto1D.dto.carrera.PlanEstudiosDTO;
import mx.edu.utez.proyecto1D.dto.carrera.RequestCarreraDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.model.carrera.Carrera;
import mx.edu.utez.proyecto1D.model.materia.Materia;
import mx.edu.utez.proyecto1D.repository.materia.MateriaRepository;
import mx.edu.utez.proyecto1D.repository.carrera.CarreraRepository;
import mx.edu.utez.proyecto1D.repository.generacion.GeneracionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CarreraService {

    private final CarreraRepository carreraRepository;
    private final GeneracionRepository generacionRepository;
    private final MateriaRepository materiaRepository;

    @Autowired
    public CarreraService(CarreraRepository carreraRepository, GeneracionRepository generacionRepository, MateriaRepository materiaRepository) {
        this.carreraRepository = carreraRepository;
        this.generacionRepository = generacionRepository;
        this.materiaRepository = materiaRepository;
    }

    @Transactional()
    public List<Carrera> findAll() {
        return carreraRepository.findAll();
    }

    @Transactional()
    public Carrera findById(Long id) {
        return carreraRepository.findById(id).orElse(null);
    }

    @Transactional
    public Carrera save(RequestCarreraDTO dto) {
        String claveLimpia = dto.getClave().trim().toUpperCase();
        if (carreraRepository.existsByClave(claveLimpia)) {
            throw new CustomBadRequestException("Ya existe una carrera con la clave: " + claveLimpia);
        }

        Carrera carrera = new Carrera();
        carrera.setNombre(dto.getNombre().trim());
        carrera.setClave(claveLimpia);
        carrera.setNum_Cuatrimestres(dto.getNumCuatrimestres());
        return carreraRepository.save(carrera);
    }

    public void deleteById(Long id) {
        carreraRepository.deleteById(id);
    }

    @Transactional
    public Carrera getById(Long id) {

        Optional<Carrera> carreraOptional = carreraRepository.findById(id);

        if(carreraOptional.isEmpty()){
            throw new CustomBadRequestException("No existe el carrera con el id: " + id);
        }

        //Carrera carrera = carreraRepository.findById(id).orElseThrow(()->{return new CustomBadRequestException("No existe el carrera con el id: " + id);});

        return carreraOptional.get();
    }

    @Transactional
    public Carrera update(Long id, RequestCarreraDTO dto) {
        Carrera carrera = carreraRepository.findById(id)
                .orElseThrow(() -> new CustomBadRequestException("No existe la carrera con el id: " + id));

        carrera.setNombre(dto.getNombre());
        carrera.setClave(dto.getClave().toUpperCase());
        carrera.setNum_Cuatrimestres(dto.getNumCuatrimestres());

        return carreraRepository.save(carrera);
    }
    @Transactional
    public void delete(Long id) {
        Carrera carrera = carreraRepository.findById(id)
                .orElseThrow(() -> new CustomBadRequestException("No existe la carrera con el id: " + id));

        if (generacionRepository.existsByCarrera_Id(id)) {
            throw new CustomBadRequestException("No se puede eliminar la carrera porque tiene generaciones ligadas");
        }

        if (materiaRepository.existsByCarrera_Id(id)) {
            throw new CustomBadRequestException("No se puede eliminar la carrera porque tiene materias ligadas");
        }

        carreraRepository.delete(carrera);
    }

    // S-22: Consultar plan de estudios
    @Transactional
    public PlanEstudiosDTO consultarPlanEstudios(Long id) {
        Carrera carrera = carreraRepository.findById(id)
                .orElseThrow(() -> new CustomBadRequestException("No existe la carrera con el id: " + id));

        List<Materia> todasLasMaterias = materiaRepository.findByCarrera_Id(id);
        List<PlanEstudiosDTO.CuatrimestrePlanDTO> listaCuatrimestres = new ArrayList<>();

        int totalCuatris = carrera.getNum_Cuatrimestres(); // Usa getNumCuatrimestres() si quitaste el guion bajo

        for (int i = 1; i <= totalCuatris; i++) {
            final int cuatriActual = i;

            List<PlanEstudiosDTO.MateriaPlanDTO> materiasDelCuatri = todasLasMaterias.stream()
                    .filter(m -> m.getCuatrimestre() != null && m.getCuatrimestre() == cuatriActual)
                    .map(m -> {
                        String nombreProfe = (m.getProfesor() != null)
                                ? m.getProfesor().getNombre() // Ajusta si tu Profesor tiene apellidos separados
                                : "Sin profesor asignado";

                        return new PlanEstudiosDTO.MateriaPlanDTO(
                                m.getId(),
                                m.getNombre(),
                                m.getUnidades(),
                                nombreProfe
                        );
                    })
                    .toList();

            listaCuatrimestres.add(new PlanEstudiosDTO.CuatrimestrePlanDTO(cuatriActual, materiasDelCuatri));
        }

        return new PlanEstudiosDTO(
                carrera.getId(),
                carrera.getNombre(),
                carrera.getClave(),
                totalCuatris,
                listaCuatrimestres
        );
    }
}