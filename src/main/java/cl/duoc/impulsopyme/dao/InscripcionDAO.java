package cl.duoc.impulsopyme.dao;

import cl.duoc.impulsopyme.model.Inscripcion;

import java.util.List;

/**
 * Contrato de acceso a datos para las inscripciones ({@link Inscripcion}).
 */
public interface InscripcionDAO {

    List<Inscripcion> obtenerTodas() throws PersistenciaException;

    Inscripcion buscarPorId(int id) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    int contarPorParticipante(int idParticipante) throws PersistenciaException;

    int contarActivasPorTipo(String tipo) throws PersistenciaException;

    void insertar(Inscripcion inscripcion) throws PersistenciaException;

    void actualizar(Inscripcion inscripcion) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
