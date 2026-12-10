package cl.duoc.impulsopyme.dao;

import cl.duoc.impulsopyme.conexion.ConexionBD;
import cl.duoc.impulsopyme.model.Participante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC (MySQL 8) de {@link ParticipanteDAO}.
 */
public class ParticipanteDAOImpl implements ParticipanteDAO {

    private static final String SQL_BASE =
            "SELECT id, rut, nombre_completo, correo, telefono FROM participante";
    private static final String SQL_OBTENER_TODOS =
            SQL_BASE + " ORDER BY nombre_completo, id";
    private static final String SQL_BUSCAR_POR_ID =
            SQL_BASE + " WHERE id = ?";
    private static final String SQL_BUSCAR_POR_RUT =
            SQL_BASE + " WHERE rut = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO participante (rut, nombre_completo, correo, telefono) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE participante SET rut = ?, nombre_completo = ?, correo = ?, telefono = ? WHERE id = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM participante WHERE id = ?";

    @Override
    public List<Participante> obtenerTodos() throws PersistenciaException {
        List<Participante> participantes = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                participantes.add(mapearParticipante(rs));
            }
            return participantes;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar la lista de participantes.", e);
        }
    }

    @Override
    public Participante buscarPorId(int id) throws PersistenciaException {
        return buscarUno(SQL_BUSCAR_POR_ID, ps -> ps.setInt(1, id),
                "Error al buscar participante por identificador.");
    }

    @Override
    public Participante buscarPorRut(String rut) throws PersistenciaException {
        String rutNormalizado = rut == null ? "" : rut.trim().toUpperCase();
        return buscarUno(SQL_BUSCAR_POR_RUT, ps -> ps.setString(1, rutNormalizado),
                "Error al buscar participante por RUT.");
    }

    @Override
    public void insertar(Participante participante) throws PersistenciaException {
        if (participante == null) {
            throw new IllegalArgumentException("El participante no puede ser nulo.");
        }
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            cargarParametros(ps, participante);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    participante.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del participante.");
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(
                    "Ya existe un participante registrado con el RUT " + participante.getRut() + ".", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el participante en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Participante participante) throws PersistenciaException {
        if (participante == null) {
            throw new IllegalArgumentException("El participante no puede ser nulo.");
        }
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR)) {
            cargarParametros(ps, participante);
            ps.setInt(5, participante.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el participante con id " + participante.getId() + ".");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(
                    "Ya existe otro participante registrado con el RUT " + participante.getRut() + ".", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el participante en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el participante a eliminar.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(
                    "No es posible eliminar el participante porque tiene inscripciones asociadas.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el participante en la base de datos.", e);
        }
    }

    private Participante buscarUno(String sql, StatementSetter setter, String mensajeError)
            throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.apply(ps);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearParticipante(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(mensajeError, e);
        }
    }

    private void cargarParametros(PreparedStatement ps, Participante participante) throws SQLException {
        ps.setString(1, participante.getRut());
        ps.setString(2, participante.getNombreCompleto());
        ps.setString(3, participante.getCorreo());
        ps.setString(4, participante.getTelefono());
    }

    private Participante mapearParticipante(ResultSet rs) throws SQLException {
        Participante participante = new Participante(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("correo"),
                rs.getString("telefono")
        );
        participante.setId(rs.getInt("id"));
        return participante;
    }

    @FunctionalInterface
    private interface StatementSetter {
        void apply(PreparedStatement ps) throws SQLException;
    }
}
