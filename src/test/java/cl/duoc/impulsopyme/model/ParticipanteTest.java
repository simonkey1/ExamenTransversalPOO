package cl.duoc.impulsopyme.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ParticipanteTest {

    @Test
    void creaParticipanteValidoYNormalizaDatos() {
        Participante p = new Participante(" 12345678-k ", "  Ana Pérez  ", " ANA@IMPULSO.CL ", "987654321");

        assertEquals(0, p.getId());
        assertEquals("12345678-K", p.getRut());
        assertEquals("Ana Pérez", p.getNombreCompleto());
        assertEquals("ana@impulso.cl", p.getCorreo());
        assertEquals("987654321", p.getTelefono());
        assertEquals("Ana Pérez (12345678-K)", p.toString());
    }

    @Test
    void rechazaRutConFormatoInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> new Participante("12.345.678-9", "Ana Pérez", "ana@correo.cl", "987654321"));
        assertThrows(IllegalArgumentException.class,
                () -> new Participante("123456-9", "Ana Pérez", "ana@correo.cl", "987654321"));
        assertThrows(IllegalArgumentException.class,
                () -> new Participante("", "Ana Pérez", "ana@correo.cl", "987654321"));
    }

    @Test
    void rechazaNombreCorreoYTelefonoInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Participante("12345678-9", "   ", "ana@correo.cl", "987654321"));
        assertThrows(IllegalArgumentException.class,
                () -> new Participante("12345678-9", "Ana Pérez", "correo-invalido", "987654321"));
        assertThrows(IllegalArgumentException.class,
                () -> new Participante("12345678-9", "Ana Pérez", "ana@correo.cl", "12345678"));
        assertThrows(IllegalArgumentException.class,
                () -> new Participante("12345678-9", "Ana Pérez", "ana@correo.cl", "98765432a"));
    }

    @Test
    void rechazaIdNegativo() {
        Participante p = new Participante("12345678-9", "Ana Pérez", "ana@correo.cl", "987654321");
        assertThrows(IllegalArgumentException.class, () -> p.setId(-1));
    }
}
