package mx.edu.utez.proyecto1D.service.grupo;

import mx.edu.utez.proyecto1D.dto.estudiante.ResponseGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.RequestGrupoDTO;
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
    public ResponseGrupoDTO crear(RequestGrupoDTO p) {
        Generacion gen = buscarGeneracion(p.getIdGeneracion());
        char letra = validarLetra(p.getLetra());
        validarCuatrimestre(p.getCuatrimestreActual(), gen);
        char estado = validarEstado(p.getEstado());

        if (grupoRepository.existeLetraEnGeneracion(p.getIdGeneracion(), letra)) {
            throw new CustomBadRequestException("Ya existe el grupo " + letra + " en la generacion " + p.getIdGeneracion());
        }

        Grupo g = new Grupo();
        g.setId_generacion(p.getIdGeneracion());
        g.setLetra(letra);
        g.setCuatrimestre_actual(p.getCuatrimestreActual());
        g.setEstado(estado);
        return ResponseGrupoDTO.from(grupoRepository.save(g));
    }

    @Transactional
    public ResponseGrupoDTO modificar(Long id, RequestGrupoDTO p) {
        Grupo g = buscar(id);
        Generacion gen = buscarGeneracion(p.getIdGeneracion());
        char letra = validarLetra(p.getLetra());
        validarCuatrimestre(p.getCuatrimestreActual(), gen);
        char estado = validarEstado(p.getEstado());

        if (grupoRepository.existeLetraEnGeneracionExcepto(p.getIdGeneracion(), letra, id)) {
            throw new CustomBadRequestException("Ya existe el grupo " + letra + " en la generacion " + p.getIdGeneracion());
        }

        g.setId_generacion(p.getIdGeneracion());
        g.setLetra(letra);
        g.setCuatrimestre_actual(p.getCuatrimestreActual());
        g.setEstado(estado);
        return ResponseGrupoDTO.from(grupoRepository.save(g));
    }

    @Transactional
    public void eliminar(Long id) {
        Grupo g = buscar(id);
        if (estudianteRepository.existsByGrupoId(id)) {
            throw new CustomBadRequestException("No se puede eliminar el grupo porque tiene estudiantes asignados");
        }
        grupoRepository.delete(g);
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

    private char validarLetra(Character letra) {
        if (letra == null || !Character.isLetter(letra)) {
            throw new CustomBadRequestException("La letra del grupo debe ser una letra (A, B, C...)");
        }
        return Character.toUpperCase(letra);
    }

    // El cuatrimestre no puede pasar del total de cuatrimestres de la carrera
    private void validarCuatrimestre(Integer cuatrimestre, Generacion gen) {
        Integer max = gen.getCarrera() == null ? null : gen.getCarrera().getNum_Cuatrimestres();
        if (max != null && cuatrimestre > max) {
            throw new CustomBadRequestException("El cuatrimestre no puede ser mayor a " + max + " (los de la carrera)");
        }
    }

    private char validarEstado(Character estado) {
        if (estado == null) return 'A';
        char e = Character.toUpperCase(estado);
        if (e != 'A' && e != 'I') {
            throw new CustomBadRequestException("El estado debe ser 'A' (activo) o 'I' (inactivo)");
        }
        return e;
    }
}