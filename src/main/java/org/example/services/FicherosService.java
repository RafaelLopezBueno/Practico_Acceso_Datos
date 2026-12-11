package org.example.services;

import org.example.models.CitaRecord;
import org.example.models.ClienteRecord;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FicherosService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<ClienteRecord> leerClientes(String ruta) {
        // Uso Jackson 3, que ya lee las fechas sin tener que añadir JavaTimeModule
        return objectMapper.readValue(new File(ruta), new TypeReference<List<ClienteRecord>>() {
        });
    }

    public void generarAgenda(String ruta, List<ClienteRecord> clientes, LocalDate fecha) {
        List<String> citas = new ArrayList<>();

        for (ClienteRecord cliente : clientes) {
            for (CitaRecord cita : cliente.citas()) {
                if (cita.fecha().equals(fecha)) {
                    citas.add(cliente.nombre() + " - " + cita.motivo());
                }
            }
        }
        citas.sort(null);

        List<String> lineas = new ArrayList<>();
        lineas.add("AGENDA DEL DÍA " + fecha);
        citas.forEach(linea -> lineas.add(linea));

        if (lineas.size() == 1) {
            lineas.add("No hay citas para este día");
        }

        try {
            Files.write(Path.of(ruta), lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Error al escribir la agenda: " + ruta, e);
        }
    }
}
