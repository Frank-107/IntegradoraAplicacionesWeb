package mx.edu.utez.proyecto1D.service.grupo;

import mx.edu.utez.proyecto1D.dto.estudiante.ResponseGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.RequestGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.RequestModificarGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.ResponseGrupoDetalleDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.proyecto1D.model.estudiante.Grupo;
import mx.edu.utez.proyecto1D.model.generacion.Generacion;
import mx.edu.utez.proyecto1D.repository.estudiante.EstudianteRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.GrupoRepository;
import mx.edu.utez.proyecto1D.repository.generacion.GeneracionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GrupoService {

    private final GrupoRepository grupoRepository;
    private final GeneracionRepository generacionRepository;
    private final EstudianteRepository estudianteRepository;

    public GrupoService(GrupoRepository grupoRepository,
                        GeneracionRepository generacionRepository,
                        EstudianteRepository estudianteRepository) {
        this.grupoRepository = grupoRepository;
        this.generacionRepository = generacionRepository;
        this.estudianteRepository = estudianteRepository;
    }

    // ---------- de dev ----------
    @Transactional(readOnly = true)
    public List<ResponseGrupoDTO> findAll() {
        return grupoRepository.findAll().stream().map(ResponseGrupoDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public ResponseGrupoDTO findById(Long id) {
        return ResponseGrupoDTO.from(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<ResponseGrupoDTO> findByGeneracion(Long idGeneracion) {
        buscarGeneracion(idGeneracion);
        return grupoRepository.buscarPorGeneracion(idGeneracion).stream().map(ResponseGrupoDTO::from).toList();
    }

    @Transactional
    public void eliminar(Long id) {
        Grupo g = buscar(id);
        if (estudianteRepository.existsByGrupoId(id)) {
            throw new CustomBadRequestException("No se puede eliminar el grupo porque tiene estudiantes asignados");
        }
        grupoRepository.delete(g);
    }

    // ---------- de ivn ----------
    // S-33
    @Transactional
    public ResponseGrupoDTO crear(RequestGrupoDTO payload) {
        Long idGeneracion = payload.getIdGeneracion();
        buscarGeneracion(idGeneracion);

        char letra = normalizar(payload.getLetra());
        if (grupoRepository.existeLetraEnGeneracion(idGeneracion, letra)) {
            throw new CustomBadRequestException("Ya existe el grupo " + letra + " en la generacion " + idGeneracion);
        }

        Grupo g = new Grupo();
        g.setId_generacion(idGeneracion);
        g.setLetra(letra);
        g.setCuatrimestre_actual(1); // siempre inicia en 1, no viene del frontend
        g.setEstado('A');
        return ResponseGrupoDTO.from(grupoRepository.save(g));
    }

    // S-34
    @Transactional(readOnly = true)
    public List<ResponseGrupoDTO> listar(Long idGeneracion, Long idCarrera) {
        return grupoRepository.filtrar(idGeneracion, idCarrera).stream()
                .map(ResponseGrupoDTO::from)
                .toList();
    }

    // S-35
    @Transactional(readOnly = true)
    public ResponseGrupoDetalleDTO getById(Long id) {
        Grupo g = buscar(id);
        return ResponseGrupoDetalleDTO.from(g,
                estudianteRepository.findByGrupoIdOrderByApellidoPaternoAscNombreAsc(id));
    }

    // S-36
    @Transactional
    public ResponseGrupoDTO modificar(Long id, RequestModificarGrupoDTO payload) {
        Grupo g = buscar(id);

        char nuevaLetra = normalizar(payload.getLetra());
        if (grupoRepository.existeLetraEnGeneracionExcepto(g.getId_generacion(), nuevaLetra, id)) {
            throw new CustomBadRequestException(
                    "Ya existe el grupo " + nuevaLetra + " en la generacion " + g.getId_generacion());
        }

        g.setLetra(nuevaLetra); // el cuatrimestre no se toca aquí
        return ResponseGrupoDTO.from(grupoRepository.save(g));
    }

    // ---------- helpers ----------
    private Grupo buscar(Long id) {
        return grupoRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("El Grupo con id " + id + " no existe"));
    }

    private Generacion buscarGeneracion(Long id) {
        return generacionRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La Generacion con id " + id + " no existe"));
    }

    private char normalizar(String letra) {
        return letra.trim().toUpperCase().charAt(0);
    }
}