package cl.duoc.impulsopyme.dao;

import cl.duoc.impulsopyme.model.Participante;

import java.util.List;

/**
 * Contrato de acceso a datos para la entidad {@link Participante}.
 */
public interface ParticipanteDAO {

    List<Participante> obtenerTodos() throws PersistenciaException;

    Participante buscarPorId(int id) throws PersistenciaException;

    Participante buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Participante participante) throws PersistenciaException;

    void actualizar(Participante participante) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
