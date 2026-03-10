package com.clinic.service;

import com.clinic.dao.GenericDAOImpl;
import com.clinic.entity.Facture;

import java.util.List;

public class FactureService {
    private final GenericDAOImpl<Facture> dao = new GenericDAOImpl<>(Facture.class);

    public List<Facture> findAll() {
        return dao.findAll();
    }

    public void save(Facture f) {
        dao.save(f);
    }

    public void update(Facture f) {
        dao.update(f);
    }

    public void delete(Facture f) {
        dao.delete(f);
    }
}

