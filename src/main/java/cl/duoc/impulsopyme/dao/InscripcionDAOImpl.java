package cl.duoc.impulsopyme.dao;

import cl.duoc.impulsopyme.conexion.ConexionBD;
import cl.duoc.impulsopyme.model.Inscripcion;
import cl.duoc.impulsopyme.model.InscripcionCurso;
import cl.duoc.impulsopyme.model.InscripcionTaller;
import cl.duoc.impulsopyme.model.Participante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC (MySQL 8) de {@link InscripcionDAO} usando patrón de tabla única.
 */
public class InscripcionDAOImpl implements InscripcionDAO {

    private static final int TIPO_CURSO_ID = 1;
    private static final int TIPO_TALLER_ID = 2;

    private static final String SQL_BASE = """
            SELECT i.id, i.codigo, t.descripcion AS tipo, i.nombre_actividad, i.horas_totales, i.estado,
                   i.cantidad_modulos, i.modalidad, i.nivel, i.incluye_materiales,
                   p.id AS participante_id, p.rut, p.nombre_completo, p.correo, p.telefono
            FROM inscripcion i
            INNER JOIN tipo_inscripcion t ON i.id_tipo = t.id_tipo
            INNER JOIN participante p ON i.id_participante = p.id
            """;

    private static final String SQL_OBTENER_TODAS =
            SQL_BASE + " ORDER BY i.id";
    private static final String SQL_BUSCAR_POR_ID =
            SQL_BASE + " WHERE i.id = ?";
    private static final String SQL_EXISTE_CODIGO =
            "SELECT 1 FROM inscripcion WHERE codigo = ? LIMIT 1";
    private static final String SQL_CONTAR_POR_PARTICIPANTE =
            "SELECT COUNT(*) FROM inscripcion WHERE id_participante = ?";
    private static final String SQL_CONTAR_ACTIVAS_POR_TIPO = """
            SELECT COUNT(*)
            FROM inscripcion i
            INNER JOIN tipo_inscripcion t ON i.id_tipo = t.id_tipo
            WHERE t.descripcion = ? AND i.estado <> ?
            """;
    private static final String SQL_INSERTAR = """
            INSERT INTO inscripcion
                (codigo, id_tipo, id_participante, nombre_actividad, horas_totales, estado,
                 cantidad_modulos, modalidad, nivel, incluye_materiales)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String SQL_ACTUALIZAR = """
            UPDATE inscripcion
            SET id_tipo = ?, id_participante = ?, nombre_actividad = ?, horas_totales = ?, estado = ?,
                cantidad_modulos = ?, modalidad = ?, nivel = ?, incluye_materiales = ?
            WHERE id = ?
            """;
    private static final String SQL_ELIMINAR =
            "DELETE FROM inscripcion WHERE id = ?";

    @Override
    public List<Inscripcion> obtenerTodas() throws PersistenciaException {
        List<Inscripcion> inscripciones = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_TODAS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                inscripciones.add(mapearInscripcion(rs));
            }
            return inscripciones;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar la lista de inscripciones.", e);
        }
    }

    @Override
    public Inscripcion buscarPorId(int id) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_POR_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearInscripcion(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la inscripción por identificador.", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String codigoNormalizado = codigo == null ? "" : codigo.trim().toUpperCase();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTE_CODIGO)) {
            ps.setString(1, codigoNormalizado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar la unicidad del código.", e);
        }
    }

    @Override
    public int contarPorParticipante(int idParticipante) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_CONTAR_POR_PARTICIPANTE)) {
            ps.setInt(1, idParticipante);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar las inscripciones del participante.", e);
        }
    }

    @Override
    public int contarActivasPorTipo(String tipo) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_CONTAR_ACTIVAS_POR_TIPO)) {
            ps.setString(1, tipo);
            ps.setString(2, Inscripcion.ESTADO_FINALIZADA);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar las inscripciones activas por tipo.", e);
        }
    }

    @Override
    public void insertar(Inscripcion inscripcion) throws PersistenciaException {
        if (inscripcion == null) {
            throw new IllegalArgumentException("La inscripción no puede ser nula.");
        }
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, inscripcion.getCodigo());
            cargarParametros(ps, inscripcion, 2);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    inscripcion.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado de la inscripción.");
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(
                    "Ya existe una inscripción registrada con el código " + inscripcion.getCodigo() + ".", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar la inscripción en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Inscripcion inscripcion) throws PersistenciaException {
        if (inscripcion == null) {
            throw new IllegalArgumentException("La inscripción no puede ser nula.");
        }
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR)) {
            cargarParametros(ps, inscripcion, 1);
            ps.setInt(10, inscripcion.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la inscripción con id " + inscripcion.getId() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la inscripción en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la inscripción a eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la inscripción en la base de datos.", e);
        }
    }

    private void cargarParametros(PreparedStatement ps, Inscripcion inscripcion, int indiceInicial)
            throws SQLException {
        int i = indiceInicial;
        if (inscripcion instanceof InscripcionCurso curso) {
            ps.setInt(i++, TIPO_CURSO_ID);
            cargarCamposComunes(ps, inscripcion, i);
            i += 4;
            ps.setInt(i++, curso.getCantidadModulos());
            ps.setString(i++, curso.getModalidad());
            ps.setNull(i++, Types.VARCHAR);
            ps.setNull(i, Types.BOOLEAN);
        } else if (inscripcion instanceof InscripcionTaller taller) {
            ps.setInt(i++, TIPO_TALLER_ID);
            cargarCamposComunes(ps, inscripcion, i);
            i += 4;
            ps.setNull(i++, Types.INTEGER);
            ps.setNull(i++, Types.VARCHAR);
            ps.setString(i++, taller.getNivel());
            ps.setBoolean(i, taller.isIncluyeMateriales());
        } else {
            throw new IllegalArgumentException("Tipo de inscripción no soportado: " + inscripcion.getClass().getName());
        }
    }

    private void cargarCamposComunes(PreparedStatement ps, Inscripcion inscripcion, int indiceInicial)
            throws SQLException {
        ps.setInt(indiceInicial, inscripcion.getParticipante().getId());
        ps.setString(indiceInicial + 1, inscripcion.getNombreActividad());
        ps.setInt(indiceInicial + 2, inscripcion.getHorasTotales());
        ps.setString(indiceInicial + 3, inscripcion.getEstado());
    }

    private Inscripcion mapearInscripcion(ResultSet rs) throws SQLException, PersistenciaException {
        Participante participante = new Participante(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("correo"),
                rs.getString("telefono")
        );
        participante.setId(rs.getInt("participante_id"));

        String tipo = rs.getString("tipo");
        String codigo = rs.getString("codigo");
        String nombreActividad = rs.getString("nombre_actividad");
        int horasTotales = rs.getInt("horas_totales");

        Inscripcion inscripcion;
        if (InscripcionCurso.TIPO.equals(tipo)) {
            inscripcion = new InscripcionCurso(
                    codigo,
                    nombreActividad,
                    horasTotales,
                    participante,
                    rs.getInt("cantidad_modulos"),
                    rs.getString("modalidad")
            );
        } else if (InscripcionTaller.TIPO.equals(tipo)) {
            inscripcion = new InscripcionTaller(
                    codigo,
                    nombreActividad,
                    horasTotales,
                    participante,
                    rs.getString("nivel"),
                    rs.getBoolean("incluye_materiales")
            );
        } else {
            throw new PersistenciaException("Tipo de inscripción desconocido en base de datos: " + tipo);
        }

        inscripcion.setId(rs.getInt("id"));
        inscripcion.restaurarEstado(rs.getString("estado"));
        return inscripcion;
    }
}
