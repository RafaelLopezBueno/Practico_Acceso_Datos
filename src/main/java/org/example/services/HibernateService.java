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
}
