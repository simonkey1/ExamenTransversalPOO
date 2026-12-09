package cl.duoc.impulsopyme.model;

import java.util.List;

/**
 * Inscripción a un curso estructurado de Academia Impulso Pyme.
 * Arancel: base de $40.000 + $8.000 por módulo;
 * modalidad Online descuenta $6.000, Presencial suma $5.000 e Hibrido mantiene el valor base.
 */
public class InscripcionCurso extends Inscripcion {

    public static final String TIPO = "Curso";
    public static final int MODULOS_MINIMO = 1;
    public static final int MODULOS_MAXIMO = 12;

    public static final String MODALIDAD_PRESENCIAL = "Presencial";
    public static final String MODALIDAD_ONLINE = "Online";
    public static final String MODALIDAD_HIBRIDO = "Hibrido";
    public static final List<String> MODALIDADES_VALIDAS = List.of(
            MODALIDAD_PRESENCIAL,
            MODALIDAD_ONLINE,
            MODALIDAD_HIBRIDO
    );

    private static final int ARANCEL_BASE = 40000;
    private static final int VALOR_POR_MODULO = 8000;
    private static final int DESCUENTO_ONLINE = 6000;
    private static final int RECARGO_PRESENCIAL = 5000;

    private int cantidadModulos;
    private String modalidad;

    public InscripcionCurso(String codigo, String nombreActividad, int horasTotales, Participante participante,
                            int cantidadModulos, String modalidad) {
        super(codigo, nombreActividad, horasTotales, participante);
        setCantidadModulos(cantidadModulos);
        setModalidad(modalidad);
    }

    public int getCantidadModulos() {
        return cantidadModulos;
    }

    public void setCantidadModulos(int cantidadModulos) {
        if (cantidadModulos < MODULOS_MINIMO || cantidadModulos > MODULOS_MAXIMO) {
            throw new IllegalArgumentException(
                    "La cantidad de módulos debe estar entre " + MODULOS_MINIMO + " y " + MODULOS_MAXIMO + ".");
        }
        this.cantidadModulos = cantidadModulos;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        if (modalidad == null || !MODALIDADES_VALIDAS.contains(modalidad.trim())) {
            throw new IllegalArgumentException(
                    "La modalidad debe ser Presencial, Online o Hibrido.");
        }
        this.modalidad = modalidad.trim();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularArancel() {
        int total = ARANCEL_BASE + (VALOR_POR_MODULO * cantidadModulos);
        if (MODALIDAD_ONLINE.equals(modalidad)) {
            total -= DESCUENTO_ONLINE;
        } else if (MODALIDAD_PRESENCIAL.equals(modalidad)) {
            total += RECARGO_PRESENCIAL;
        }
        return total;
    }

    @Override
    protected String obtenerDetalleCalculo() {
        return cantidadModulos + " módulo(s) | Modalidad: " + modalidad;
    }
}
