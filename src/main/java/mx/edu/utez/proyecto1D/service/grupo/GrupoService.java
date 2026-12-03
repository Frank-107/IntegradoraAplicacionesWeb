package mx.edu.utez.proyecto1D.service.grupo;

import mx.edu.utez.proyecto1D.dto.estudiante.ResponseGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.RequestGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.RequestModificarGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.ResponseAvanceGrupoDTO;
import mx.edu.utez.proyecto1D.dto.grupo.ResponseGrupoDetalleDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Grupo;
import mx.edu.utez.proyecto1D.model.generacion.Generacion;
import mx.edu.utez.proyecto1D.model.materia.Materia;
import mx.edu.utez.proyecto1D.repository.materia.MateriaRepository;
import mx.edu.utez.proyecto1D.repository.calificacion.CalificacionRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.EstudianteRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.GrupoRepository;
import mx.edu.utez.proyecto1D.repository.generacion.GeneracionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class GrupoService {

    private final GrupoRepository grupoRepository;
    private final GeneracionRepository generacionRepository;
    private final EstudianteRepository estudianteRepository;
    private final MateriaRepository materiaRepository;
    private final CalificacionRepository calificacionRepository;

    public GrupoService(GrupoRepository grupoRepository,
                        GeneracionRepository generacionRepository,
                        EstudianteRepository estudianteRepository,
                        MateriaRepository materiaRepository,
                        CalificacionRepository calificacionRepository) {
        this.grupoRepository = grupoRepository;
        this.generacionRepository = generacionRepository;
        this.estudianteRepository = estudianteRepository;
        this.materiaRepository = materiaRepository;
        this.calificacionRepository = calificacionRepository;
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
    public void eliminar(Long id) {
        Grupo g = buscar(id);
        if (estudianteRepository.existsByGrupoId(id)) {
            throw new CustomBadRequestException("No se puede eliminar el grupo porque tiene estudiantes asignados");
        }
        grupoRepository.delete(g);
    }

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
        g.setCuatrimestre_actual(1);
        g.setEstado('A');
        return ResponseGrupoDTO.from(grupoRepository.save(g));
    }

    @Transactional(readOnly = true)
    public List<ResponseGrupoDTO> listar(Long idGeneracion, Long idCarrera) {
        return grupoRepository.filtrar(idGeneracion, idCarrera).stream()
                .map(ResponseGrupoDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResponseGrupoDetalleDTO getById(Long id) {
        Grupo g = buscar(id);
        return ResponseGrupoDetalleDTO.from(g,
                estudianteRepository.findByGrupoIdOrderByApellidoPaternoAscNombreAsc(id));
    }

    @Transactional
    public ResponseGrupoDTO modificar(Long id, RequestModificarGrupoDTO payload) {
        Grupo g = buscar(id);

        char nuevaLetra = normalizar(payload.getLetra());
        if (grupoRepository.existeLetraEnGeneracionExcepto(g.getId_generacion(), nuevaLetra, id)) {
            throw new CustomBadRequestException(
                    "Ya existe el grupo " + nuevaLetra + " en la generacion " + g.getId_generacion());
        }

        g.setLetra(nuevaLetra);
        return ResponseGrupoDTO.from(grupoRepository.save(g));
    }

    @Transactional(readOnly = true)
    public List<ResponseAvanceGrupoDTO> consultarAvance(Long idGeneracion, Long idCarrera) {
        List<Grupo> grupos = grupoRepository.filtrar(idGeneracion, idCarrera);
        List<ResponseAvanceGrupoDTO> resultado = new ArrayList<>();
        for (Grupo g : grupos) {
            resultado.add(construirAvance(g));
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public ResponseAvanceGrupoDTO consultarAvancePorGrupo(Long idGrupo) {
        return construirAvance(buscar(idGrupo));
    }

    private ResponseAvanceGrupoDTO construirAvance(Grupo g) {
        Generacion gen = generacionRepository.findById(g.getId_generacion()).orElse(null);
        Long idCarrera = (gen != null && gen.getCarrera() != null) ? gen.getCarrera().getId() : null;
        String nombreCarrera = (gen != null && gen.getCarrera() != null) ? gen.getCarrera().getNombre() : null;
        Integer totalCuatrimestres = (gen != null && gen.getCarrera() != null) ? gen.getCarrera().getNum_Cuatrimestres() : null;
        String nombreGeneracion = gen != null ? gen.getNombre() : null;

        List<Estudiante> activos = estudianteRepository
                .findByGrupoIdAndEstadoNotOrderByApellidoPaternoAscNombreAsc(g.getId(), EstadoEstudiante.BAJA);
        int numActivos = activos.size();
        List<Long> idsActivos = activos.stream().map(Estudiante::getId).toList();

        List<Materia> materias = idCarrera == null
                ? List.of()
                : materiaRepository.findByCarrera_IdAndCuatrimestre(idCarrera, (short) g.getCuatrimestre_actual());

        List<ResponseAvanceGrupoDTO.AvanceMateria> detalleMaterias = new ArrayList<>();
        long totalRegistradas = 0;
        long totalEsperadas = 0;

        for (Materia m : materias) {
            long esperadasMateria = (long) numActivos * m.getUnidades();
            long registradasMateria = idsActivos.isEmpty()
                    ? 0
                    : calificacionRepository.countByEstudiante_IdInAndMateria_IdIn(idsActivos, List.of(m.getId()));

            double porcentajeMateria = esperadasMateria == 0
                    ? 0.0
                    : Math.round((registradasMateria * 10000.0) / esperadasMateria) / 100.0;

            String nombreProfesor = m.getProfesor() != null
                    ? m.getProfesor().getNombre() + " " + m.getProfesor().getApellido()
                    : null;

            detalleMaterias.add(new ResponseAvanceGrupoDTO.AvanceMateria(
                    m.getId(),
                    m.getNombre(),
                    nombreProfesor,
                    m.getUnidades(),
                    registradasMateria,
                    esperadasMateria,
                    porcentajeMateria
            ));

            totalRegistradas += registradasMateria;
            totalEsperadas += esperadasMateria;
        }

        double porcentajeGlobal = totalEsperadas == 0
                ? 0.0
                : Math.round((totalRegistradas * 10000.0) / totalEsperadas) / 100.0;

        return new ResponseAvanceGrupoDTO(
                g.getId(),
                g.getLetra(),
                g.getCuatrimestre_actual(),
                totalCuatrimestres,
                g.getEstado(),
                g.getId_generacion(),
                nombreGeneracion,
                idCarrera,
                nombreCarrera,
                numActivos,
                totalRegistradas,
                totalEsperadas,
                porcentajeGlobal,
                detalleMaterias
        );
    }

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