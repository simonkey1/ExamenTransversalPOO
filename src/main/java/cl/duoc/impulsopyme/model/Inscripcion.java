package cl.duoc.impulsopyme.model;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Datos comunes de todas las inscripciones registradas en Academia Impulso Pyme.
 * El identificador interno (id) vale 0 mientras la inscripción no ha sido almacenada.
 * El código de negocio (INS-XXXX) es inmutable tras la creación y toda inscripción nueva
 * comienza automáticamente en estado Pendiente.
 */
public abstract class Inscripcion implements Facturable {

    public static final int NOMBRE_MINIMO = 3;
    public static final int NOMBRE_MAXIMO = 80;
    public static final int HORAS_MINIMAS = 2;
    public static final int HORAS_MAXIMAS = 120;

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_CONFIRMADA = "Confirmada";
    public static final String ESTADO_EN_CURSO = "En curso";
    public static final String ESTADO_FINALIZADA = "Finalizada";

    public static final List<String> ESTADOS_ORDENADOS = List.of(
            ESTADO_PENDIENTE,
            ESTADO_CONFIRMADA,
            ESTADO_EN_CURSO,
            ESTADO_FINALIZADA
    );

    private static final Pattern PATRON_CODIGO = Pattern.compile("^INS-\\d{4}$");
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private int id;
    private final String codigo;
    private String nombreActividad;
    private int horasTotales;
    private String estado;
    private Participante participante;

    protected Inscripcion(String codigo, String nombreActividad, int horasTotales, Participante participante) {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo.trim().toUpperCase()).matches()) {
            throw new IllegalArgumentException("El código debe tener formato INS-XXXX (ej: INS-0001).");
        }
        this.codigo = codigo.trim().toUpperCase();
        setNombreActividad(nombreActividad);
        setHorasTotales(horasTotales);
        setParticipante(participante);
        this.estado = ESTADO_PENDIENTE;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador de la inscripción no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombreActividad() {
        return nombreActividad;
    }

    public void setNombreActividad(String nombreActividad) {
        if (nombreActividad == null || nombreActividad.isBlank()) {
            throw new IllegalArgumentException("El nombre de la actividad no puede estar vacío.");
        }
        String limpio = nombreActividad.trim();
        if (limpio.length() < NOMBRE_MINIMO || limpio.length() > NOMBRE_MAXIMO) {
            throw new IllegalArgumentException(
                    "El nombre de la actividad debe tener entre " + NOMBRE_MINIMO + " y " + NOMBRE_MAXIMO + " caracteres.");
        }
        this.nombreActividad = limpio;
    }

    public int getHorasTotales() {
        return horasTotales;
    }

    public void setHorasTotales(int horasTotales) {
        if (horasTotales < HORAS_MINIMAS || horasTotales > HORAS_MAXIMAS) {
            throw new IllegalArgumentException(
                    "Las horas totales deben estar entre " + HORAS_MINIMAS + " y " + HORAS_MAXIMAS + ".");
        }
        this.horasTotales = horasTotales;
    }

    public String getEstado() {
        return estado;
    }

    public boolean estaActiva() {
        return !ESTADO_FINALIZADA.equals(estado);
    }

    /**
     * @return el siguiente estado en el ciclo de vida, o null si la inscripción ya está Finalizada.
     */
    public String getSiguienteEstado() {
        int indice = ESTADOS_ORDENADOS.indexOf(estado);
        if (indice < 0 || indice >= ESTADOS_ORDENADOS.size() - 1) {
            return null;
        }
        return ESTADOS_ORDENADOS.get(indice + 1);
    }

    /**
     * Avanza el estado estrictamente al siguiente en el orden definido:
     * Pendiente -> Confirmada -> En curso -> Finalizada.
     */
    public void avanzarEstado() {
        String siguiente = getSiguienteEstado();
        if (siguiente == null) {
            throw new IllegalStateException("La inscripción ya se encuentra en estado Finalizada.");
        }
        this.estado = siguiente;
    }

    /**
     * Restaura un estado persistido al reconstruir la inscripción desde almacenamiento.
     *
     * @param estado estado almacenado en base de datos.
     */
    public void restaurarEstado(String estado) {
        if (estado == null || !ESTADOS_ORDENADOS.contains(estado.trim())) {
            throw new IllegalArgumentException("Estado de inscripción inválido: " + estado);
        }
        this.estado = estado.trim();
    }

    public Participante getParticipante() {
        return participante;
    }

    public void setParticipante(Participante participante) {
        if (participante == null) {
            throw new IllegalArgumentException("Debe seleccionar un participante para la inscripción.");
        }
        this.participante = participante;
    }

    /** @return tipo de inscripción: "Curso" o "Taller". */
    public abstract String getTipo();

    /** @return detalle específico del cálculo según el tipo de actividad. */
    protected abstract String obtenerDetalleCalculo();

    @Override
    public String generarResumenCobro() {
        return String.format(
                "Código: %s | Tipo: %s%nActividad: %s (%d h)%nParticipante: %s%nEstado: %s%nDetalle: %s%nTotal a pagar: %s",
                codigo,
                getTipo(),
                nombreActividad,
                horasTotales,
                participante,
                estado,
                obtenerDetalleCalculo(),
                formatearPesos(calcularArancel())
        );
    }

    protected static String formatearPesos(int monto) {
        return String.format(LOCALE_CL, "$%,d", monto);
    }
}
