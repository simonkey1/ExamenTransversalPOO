package cl.duoc.impulsopyme.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Participante inscrito en actividades de Academia Impulso Pyme.
 * Un participante puede tener múltiples inscripciones asociadas (relación 1 a muchos).
 * El identificador (id) vale 0 mientras no ha sido almacenado en la base de datos.
 */
public class Participante {

    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{7,8}-[0-9Kk]$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\d{9}$");

    private int id;
    private String rut;
    private String nombreCompleto;
    private String correo;
    private String telefono;

    public Participante(String rut, String nombreCompleto, String correo, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del participante no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !PATRON_RUT.matcher(rut.trim()).matches()) {
            throw new IllegalArgumentException("El RUT debe tener formato 12345678-9.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del participante no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !PATRON_CORREO.matcher(correo.trim()).matches()) {
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido.");
        }
        this.correo = correo.trim().toLowerCase();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !PATRON_TELEFONO.matcher(telefono.trim()).matches()) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Participante otro)) {
            return false;
        }
        return Objects.equals(rut, otro.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }
}
