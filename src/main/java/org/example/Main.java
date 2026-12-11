package org.example;

import org.example.data.DataSourceFactory;
import org.example.models.ClienteRecord;
import org.example.services.FicherosService;
import org.example.services.JdbcService;

import java.time.LocalDate;
import java.util.List;

public class Main {
    static void main() {

        FicherosService ficherosService = new FicherosService();

        System.out.println("--- H1 leerClientes ---");
        List<ClienteRecord> clientes = ficherosService.leerClientes("clientes.json");
        clientes.forEach(System.out::println);

        System.out.println("--- H2 generarAgenda ---");
        ficherosService.generarAgenda("agenda_2026-02-18.txt", clientes, LocalDate.of(2026, 2, 18));
        ficherosService.generarAgenda("agenda_2026-03-01.txt", clientes, LocalDate.of(2026, 3, 1));
        System.out.println("Agendas generadas");

        JdbcService jdbcService = new JdbcService(DataSourceFactory.getDataSource());

        System.out.println("--- H3 importarClientes ---");
        System.out.println("Clientes insertados: " + jdbcService.importarClientes(clientes));
        System.out.println("Clientes insertados la segunda vez: " + jdbcService.importarClientes(clientes));

        System.out.println("--- H4 registrarCita ---");
        jdbcService.registrarCita(1, LocalDate.of(2026, 12, 11), "Cambio de ruedas", 250.0);
        System.out.println("Cita registrada");
        try {
            jdbcService.registrarCita(99, LocalDate.of(2026, 12, 11), "Revisión", 50.0);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("--- H5 facturacionPorCliente ---");
        jdbcService.facturacionPorCliente()
                .forEach((id, total) -> System.out.println("Cliente " + id + ": " + total));

    }
}
