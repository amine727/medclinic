package com.clinic.service;

import com.clinic.dao.GenericDAOImpl;
import com.clinic.entity.Dossier;

import java.util.List;

public class DossierService {
    private final GenericDAOImpl<Dossier> dao = new GenericDAOImpl<>(Dossier.class);

    public List<Dossier> findAll() {
        return dao.findAll();
    }

    public void save(Dossier d) {
        dao.save(d);
    }

    public void update(Dossier d) {
        dao.update(d);
    }

    public void delete(Dossier d) {
        dao.delete(d);
    }
}

