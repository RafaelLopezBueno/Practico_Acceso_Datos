package org.example.models;

import java.time.LocalDate;
import java.util.List;

// Uso record para leer el JSON, como en clase, y dejo las entidades solo para la base de datos
public record ClienteRecord(
        Integer id,
        String nombre,
        String tipo,
        LocalDate fechaAlta,
        String personaContacto,
        String telefonoContacto,
        LocalDate ultimaCita,
        List<CitaRecord> citas
) {
}
