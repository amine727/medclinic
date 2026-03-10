package com.clinic.service;

import com.clinic.dao.GenericDAOImpl;
import com.clinic.entity.Medecin;

import java.util.List;

public class MedecinService {

    private final GenericDAOImpl<Medecin> dao = new GenericDAOImpl<>(Medecin.class);

    public List<Medecin> findAll() {
        return dao.findAll();
    }

    public void save(Medecin medecin) {
        dao.save(medecin);
    }

    public void update(Medecin medecin) {
        dao.update(medecin);
    }

    public void delete(Medecin medecin) {
        dao.delete(medecin);
    }
}

