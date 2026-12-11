package org.example.services;

import org.example.models.CitaRecord;
import org.example.models.ClienteRecord;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JdbcService {

    private final DataSource ds;

    public JdbcService(DataSource ds) {
        this.ds = ds;
    }

    public int importarClientes(List<ClienteRecord> clientes) {
        int insertados = 0;

        try (Connection conn = ds.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (ClienteRecord cliente : clientes) {
                    if (!existeCliente(conn, cliente)) {
                        Integer clienteId = insertarCliente(conn, cliente);
                        for (CitaRecord cita : cliente.citas()) {
                            insertarCita(conn, clienteId, cita.fecha(), cita.motivo(), cita.importe());
                        }
                        insertados++;
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return insertados;
    }

    public void registrarCita(Integer clienteId, LocalDate fecha, String motivo, Double importe) {
        String sql = "update cliente set ultima_cita=? where id=?";

        try (Connection conn = ds.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, fecha.toString());
                pst.setInt(2, clienteId);
                if (pst.executeUpdate() == 0) {
                    throw new IllegalArgumentException("No existe el cliente con id " + clienteId);
                }
                insertarCita(conn, clienteId, fecha, motivo, importe);
                conn.commit();
            } catch (SQLException | IllegalArgumentException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Map<Integer, Double> facturacionPorCliente() {
        Map<Integer, Double> facturacion = new HashMap<>();

        try (Connection conn = ds.getConnection()) {
            try (PreparedStatement pst = conn.prepareStatement("select * from cliente");
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    facturacion.put(rs.getInt("id"), 0.0);
                }
            }
            // Sumo en Java con el Map en vez de con la consulta, porque así es más fácil de entender
            try (PreparedStatement pst = conn.prepareStatement("select * from cita");
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    int clienteId = rs.getInt("cliente_id");
                    facturacion.put(clienteId, facturacion.get(clienteId) + rs.getDouble("importe"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return facturacion;
    }

    private String textoFecha(LocalDate fecha) {
        return fecha == null ? null : fecha.toString();
    }

    private boolean existeCliente(Connection conn, ClienteRecord cliente) throws SQLException {
        String sql = "select * from cliente where nombre=? and persona_contacto=?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, cliente.nombre());
            pst.setString(2, cliente.personaContacto());
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Integer insertarCliente(Connection conn, ClienteRecord cliente) throws SQLException {
        String sql = "insert into cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contacto, ultima_cita) " +
                     "VALUES (?,?,?,?,?,?)";
        Integer id = null;

        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, cliente.nombre());
            pst.setString(2, cliente.tipo());
            pst.setString(3, textoFecha(cliente.fechaAlta()));
            pst.setString(4, cliente.personaContacto());
            pst.setString(5, cliente.telefonoContacto());
            pst.setString(6, textoFecha(cliente.ultimaCita()));
            pst.executeUpdate();

            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) {
                    id = rs.getInt(1);
                }
            }
        }

        return id;
    }

    private void insertarCita(Connection conn, Integer clienteId, LocalDate fecha, String motivo, Double importe) throws SQLException {
        String sql = "insert into cita (fecha, motivo, importe, cliente_id) VALUES (?,?,?,?)";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, fecha.toString());
            pst.setString(2, motivo);
            pst.setDouble(3, importe);
            pst.setInt(4, clienteId);
            pst.executeUpdate();
        }
    }
}
