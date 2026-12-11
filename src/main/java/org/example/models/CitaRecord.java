package org.example.models;

import java.time.LocalDate;

public record CitaRecord(
        Integer id,
        LocalDate fecha,
        String motivo,
        Double importe
) {
}
