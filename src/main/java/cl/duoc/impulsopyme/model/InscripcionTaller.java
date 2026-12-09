package cl.duoc.impulsopyme.model;

import java.util.List;

/**
 * Inscripción a un taller práctico intensivo de Academia Impulso Pyme.
 * Arancel: base de $25.000 + $1.500 por cada hora total;
 * si incluye materiales, se suma un recargo fijo de $12.000.
 */
public class InscripcionTaller extends Inscripcion {

    public static final String TIPO = "Taller";

    public static final String NIVEL_BASICO = "Basico";
    public static final String NIVEL_INTERMEDIO = "Intermedio";
    public static final String NIVEL_AVANZADO = "Avanzado";
    public static final List<String> NIVELES_VALIDOS = List.of(
            NIVEL_BASICO,
            NIVEL_INTERMEDIO,
            NIVEL_AVANZADO
    );

    private static final int ARANCEL_BASE = 25000;
    private static final int VALOR_POR_HORA = 1500;
    private static final int RECARGO_MATERIALES = 12000;

    private String nivel;
    private boolean incluyeMateriales;

    public InscripcionTaller(String codigo, String nombreActividad, int horasTotales, Participante participante,
                             String nivel, boolean incluyeMateriales) {
        super(codigo, nombreActividad, horasTotales, participante);
        setNivel(nivel);
        this.incluyeMateriales = incluyeMateriales;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        if (nivel == null || !NIVELES_VALIDOS.contains(nivel.trim())) {
            throw new IllegalArgumentException(
                    "El nivel del taller debe ser Basico, Intermedio o Avanzado.");
        }
        this.nivel = nivel.trim();
    }

    public boolean isIncluyeMateriales() {
        return incluyeMateriales;
    }

    public void setIncluyeMateriales(boolean incluyeMateriales) {
        this.incluyeMateriales = incluyeMateriales;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularArancel() {
        int total = ARANCEL_BASE + (VALOR_POR_HORA * getHorasTotales());
        if (incluyeMateriales) {
            total += RECARGO_MATERIALES;
        }
        return total;
    }

    @Override
    protected String obtenerDetalleCalculo() {
        return "Nivel: " + nivel + " | Incluye materiales: " + (incluyeMateriales ? "Si" : "No");
    }
}
