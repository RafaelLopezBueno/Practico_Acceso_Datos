package org.example.services;

import org.example.models.Cita;
import org.example.models.Cliente;
import org.hibernate.SessionFactory;

import java.util.List;

public class HibernateService {

    private final SessionFactory sf;

    public HibernateService(SessionFactory sf) {
        this.sf = sf;
    }

    public void guardarClienteConCitas(Cliente cliente) {
        // Uso inTransaction porque hace el commit y el rollback solo, sin escribirlos a mano
        sf.inTransaction(session -> session.persist(cliente));
    }

    public Cliente buscarFichaCompleta(Integer id) {
        // Uso JOIN FETCH para traer las citas en la misma consulta sin cambiar la entidad a EAGER
        return sf.fromTransaction(session -> session
                .createQuery("FROM Cliente c LEFT JOIN FETCH c.citas WHERE c.id = :id", Cliente.class)
                .setParameter("id", id)
                .uniqueResult());
    }

    public void moverCita(Integer citaId, Integer clienteDestinoId) {
        sf.inTransaction(session -> {
            Cita cita = session.find(Cita.class, citaId);
            Cliente destino = session.find(Cliente.class, clienteDestinoId);
            if (cita == null || destino == null) {
                throw new IllegalArgumentException("No existe la cita o el cliente");
            }
            // Cambio el cliente de la cita en vez de borrarla y crear otra, así no se pierden sus datos
            Cliente origen = cita.getCliente();
            origen.removeCita(cita);
            destino.addCita(cita);
        });
    }

    public List<Cita> citasCaras(Double importeMinimo) {
        // Ordeno en la consulta y no en Java porque así es más corto
        return sf.fromTransaction(session -> session
                .createQuery("FROM Cita c JOIN FETCH c.cliente WHERE c.importe > :minimo ORDER BY c.importe DESC", Cita.class)
                .setParameter("minimo", importeMinimo)
                .getResultList());
    }
}
