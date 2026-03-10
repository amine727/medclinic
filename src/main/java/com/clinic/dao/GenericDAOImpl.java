package com.clinic.dao;

import com.clinic.config.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class GenericDAOImpl<T> implements GenericDAO<T> {

    private final Class<T> clazz;

    public GenericDAOImpl(Class<T> clazz) {
        this.clazz = clazz;
    }

    @Override
    public void save(T entity) {
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();     // DÉBUT transaction
            session.persist(entity);             // Enregistrer entité
            tx.commit();                         // COMMIT
        } catch (Exception e) {
            try {
                if (tx != null && session.isOpen()) {
                    tx.rollback();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            // propager l'erreur pour que l'appelant puisse la gérer
            throw new RuntimeException("Erreur lors de la sauvegarde de l'entité", e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    @Override
    public void update(T entity) {
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.merge(entity);
            tx.commit();
        } catch (Exception e) {
            try {
                if (tx != null && session.isOpen()) {
                    tx.rollback();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Erreur lors de la mise à jour de l'entité", e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    @Override
    public void delete(T entity) {
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.remove(entity);
            tx.commit();
        } catch (Exception e) {
            try {
                if (tx != null && session.isOpen()) {
                    tx.rollback();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Erreur lors de la suppression de l'entité", e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    @Override
    public T findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(clazz, id);
        }
    }

    @Override
    public List<T> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from " + clazz.getSimpleName(), clazz).list();
        }
    }
}
