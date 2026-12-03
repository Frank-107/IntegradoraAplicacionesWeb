package mx.edu.utez.proyecto1D.service.generacion;

import mx.edu.utez.proyecto1D.dto.generacion.RequestGeneracionDTO;
import mx.edu.utez.proyecto1D.dto.generacion.RequestModificarGeneracionDTO;
import mx.edu.utez.proyecto1D.dto.generacion.ResponseGeneracionDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.proyecto1D.model.carrera.Carrera;
import mx.edu.utez.proyecto1D.model.generacion.Generacion;
import mx.edu.utez.proyecto1D.repository.carrera.CarreraRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.GrupoRepository;
import mx.edu.utez.proyecto1D.repository.generacion.GeneracionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GeneracionService {

    private final GeneracionRepository generacionRepository;
    private final CarreraRepository carreraRepository;
    private final GrupoRepository grupoRepository;

    public GeneracionService(GeneracionRepository generacionRepository, CarreraRepository carreraRepository,
                             GrupoRepository grupoRepository) {
        this.generacionRepository = generacionRepository;
        this.carreraRepository = carreraRepository;
        this.grupoRepository = grupoRepository;
    }

    // S-28
    @Transactional
    public ResponseGeneracionDTO crear(RequestGeneracionDTO payload) {
        Carrera carrera = buscarCarrera(payload.getCarreraId());

        Generacion g = new Generacion();
        g.setNombre(payload.getNombre().trim());
        g.setFehca_inicio(payload.getFecha_inicio());
        g.setCarrera(carrera);
        return ResponseGeneracionDTO.from(generacionRepository.save(g));
    }

    // S-29
    @Transactional(readOnly = true)
    public List<ResponseGeneracionDTO> listar(Long carreraId) {
        List<Generacion> generaciones = (carreraId == null)
                ? generacionRepository.findAll()
                : generacionRepository.findByCarreraId(carreraId);
        return generaciones.stream().map(ResponseGeneracionDTO::from).toList();
    }

    // S-30
    @Transactional(readOnly = true)
    public ResponseGeneracionDTO getById(Long id) {
        return ResponseGeneracionDTO.from(buscar(id));
    }

    // S-31
    @Transactional
    public ResponseGeneracionDTO modificar(Long id, RequestModificarGeneracionDTO payload) {
        Generacion g = buscar(id);

        Long nuevaCarreraId = payload.getCarreraId();
        if (nuevaCarreraId != null && !nuevaCarreraId.equals(g.getCarrera().getId())) {
            if (grupoRepository.existsByGeneracion(id)) {
                throw new CustomBadRequestException(
                        "No se puede cambiar de carrera: la generación ya tiene grupos");
            }
            g.setCarrera(buscarCarrera(nuevaCarreraId));
        }

        g.setNombre(payload.getNombre().trim());
        g.setFehca_inicio(payload.getFechaInicio());
        return ResponseGeneracionDTO.from(generacionRepository.save(g));
    }

    // S-32
    @Transactional
    public void eliminar(Long id) {
        Generacion g = buscar(id);
        if (grupoRepository.existsByGeneracion(id)) {
            throw new CustomBadRequestException(
                    "No se puede eliminar la generación porque tiene grupos registrados");
        }
        generacionRepository.delete(g);
    }

    private Generacion buscar(Long id) {
        return generacionRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La Generación con id " + id + " no existe"));
    }

    private Carrera buscarCarrera(Long id) {
        return carreraRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La Carrera con id " + id + " no existe"));
    }
}