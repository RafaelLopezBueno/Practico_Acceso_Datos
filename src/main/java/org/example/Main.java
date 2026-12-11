package org.example;

import org.example.models.ClienteRecord;
import org.example.services.FicherosService;

import java.util.List;

public class Main {
    static void main() {

        FicherosService ficherosService = new FicherosService();

        System.out.println("--- H1 leerClientes ---");
        List<ClienteRecord> clientes = ficherosService.leerClientes("clientes.json");
        clientes.forEach(System.out::println);

    }
}
