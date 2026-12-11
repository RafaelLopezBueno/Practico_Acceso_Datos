package org.example.services;

import org.example.models.Cliente;
import org.hibernate.SessionFactory;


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
}
