package cl.duoc.impulsopyme.model;

/**
 * Contrato común para los elementos facturables de Academia Impulso Pyme.
 * Permite calcular el arancel y emitir un resumen estandarizado de cobro de forma polimórfica.
 */
public interface Facturable {

    /**
     * Calcula el arancel total a pagar en pesos chilenos según las reglas del tipo de actividad.
     *
     * @return monto total del arancel.
     */
    int calcularArancel();

    /**
     * Genera un detalle estandarizado del cobro para mostrar al alumno o en pantalla.
     *
     * @return texto con el resumen del cobro.
     */
    String generarResumenCobro();
}
