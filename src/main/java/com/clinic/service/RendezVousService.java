package com.clinic.service;

import com.clinic.config.HibernateUtil;
import com.clinic.dao.GenericDAOImpl;
import com.clinic.entity.RendezVous;
import org.hibernate.Session;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class RendezVousService {

    private final GenericDAOImpl<RendezVous> dao = new GenericDAOImpl<>(RendezVous.class);

    public List<RendezVous> findAll() {
        return dao.findAll();
    }

    public void save(RendezVous rv) {
        dao.save(rv);
    }

    public void update(RendezVous rv) {
        dao.update(rv);
    }

    public void delete(RendezVous rv) {
        dao.delete(rv);
    }

    /**
     * Vérifie s'il existe un rendez-vous pour le même médecin à la même date+heure.
     * excludeId : id du rendez-vous à exclure (pour les mises à jour), peut être null.
     */
    public boolean existsConflict(Long medecinId, LocalDate date, LocalTime heure, Long excludeId) {
        LocalDateTime dt = LocalDateTime.of(date, heure);
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "select count(rv) from RendezVous rv where rv.medecin.id = :mid and rv.dateHeure = :dt";
            if (excludeId != null) {
                hql += " and rv.id <> :excludeId";
            }
            org.hibernate.query.Query<Long> q = session.createQuery(hql, Long.class);
            q.setParameter("mid", medecinId);
            q.setParameter("dt", dt);
            if (excludeId != null) q.setParameter("excludeId", excludeId);
            Long count = q.uniqueResult();
            return count != null && count > 0;
        }
    }

    /**
     * Vérifie s'il existe un rendez-vous pour le même médecin dans la fenêtre (heure - minutesWindow, heure + minutesWindow)
     * Bords exclusifs : un RDV exactement à heure - minutesWindow ou heure + minutesWindow est autorisé.
     */
    public boolean existsConflictWithin(Long medecinId, LocalDate date, LocalTime heure, int minutesWindow, Long excludeId) {
        LocalDateTime dt = LocalDateTime.of(date, heure);
        LocalDateTime from = dt.minusMinutes(minutesWindow);
        LocalDateTime to = dt.plusMinutes(minutesWindow);
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "select count(rv) from RendezVous rv where rv.medecin.id = :mid and rv.dateHeure > :from and rv.dateHeure < :to";
            if (excludeId != null) hql += " and rv.id <> :excludeId";
            org.hibernate.query.Query<Long> q = session.createQuery(hql, Long.class);
            q.setParameter("mid", medecinId);
            q.setParameter("from", from);
            q.setParameter("to", to);
            if (excludeId != null) q.setParameter("excludeId", excludeId);
            Long count = q.uniqueResult();
            return count != null && count > 0;
        }
    }

    /**
     * Vérifie s'il existe un rendez-vous pour le même patient dans la fenêtre (heure - minutesWindow, heure + minutesWindow)
     * Bords exclusifs : un RDV exactement à heure - minutesWindow ou heure + minutesWindow est autorisé.
     */
    public boolean existsPatientConflictWithin(Long patientId, LocalDate date, LocalTime heure, int minutesWindow, Long excludeId) {
        LocalDateTime dt = LocalDateTime.of(date, heure);
        LocalDateTime from = dt.minusMinutes(minutesWindow);
        LocalDateTime to = dt.plusMinutes(minutesWindow);
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "select count(rv) from RendezVous rv where rv.patient.id = :pid and rv.dateHeure > :from and rv.dateHeure < :to";
            if (excludeId != null) hql += " and rv.id <> :excludeId";
            org.hibernate.query.Query<Long> q = session.createQuery(hql, Long.class);
            q.setParameter("pid", patientId);
            q.setParameter("from", from);
            q.setParameter("to", to);
            if (excludeId != null) q.setParameter("excludeId", excludeId);
            Long count = q.uniqueResult();
            return count != null && count > 0;
        }
    }
}
