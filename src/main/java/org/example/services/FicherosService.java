package org.example.services;

import org.example.models.ClienteRecord;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.List;

public class FicherosService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<ClienteRecord> leerClientes(String ruta) {
        // Uso Jackson 3, como en clase, que ya lee las fechas sin tener que añadir JavaTimeModule
        return objectMapper.readValue(new File(ruta), new TypeReference<List<ClienteRecord>>() {
        });
    }
}
