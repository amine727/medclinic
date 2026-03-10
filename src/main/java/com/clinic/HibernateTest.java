package com.clinic;

import com.clinic.config.HibernateUtil;
import com.clinic.entity.Patient;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class HibernateTest {
    public static void main(String[] args) {
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            Patient p = new Patient();
            p.setNom("Dupont");
            p.setPrenom("Jean");
            p.setEmail("jean.dupont@example.com");
            p.setTelephone("0123456789");

            session.persist(p);

            tx.commit();
            System.out.println("Patient sauvegardé : id=" + p.getId());
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            if (session != null) session.close();
            HibernateUtil.getSessionFactory().close();
        }
    }
}

