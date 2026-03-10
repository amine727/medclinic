package com.clinic.config;

import com.clinic.entity.Dossier;
import com.clinic.entity.Facture;
import com.clinic.entity.Medecin;
import com.clinic.entity.Patient;
import com.clinic.entity.RendezVous;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static final SessionFactory sessionFactory;

    static {
        try {
            Configuration configuration = new Configuration().configure();

            // Enregistrer explicitement les classes d'entité
            configuration.addAnnotatedClass(Patient.class);
            configuration.addAnnotatedClass(Medecin.class);
            configuration.addAnnotatedClass(RendezVous.class);
            configuration.addAnnotatedClass(Facture.class);
            configuration.addAnnotatedClass(Dossier.class);

            StandardServiceRegistryBuilder registryBuilder = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties());

            sessionFactory = configuration.buildSessionFactory(registryBuilder.build());
        } catch (Exception ex) {
            throw new ExceptionInInitializerError("Erreur initialisation Hibernate: " + ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}
