package com.clinic.service;

import com.clinic.dao.GenericDAOImpl;
import com.clinic.entity.Patient;

import java.util.List;

public class PatientService {

    private GenericDAOImpl<Patient> dao = new GenericDAOImpl<>(Patient.class);

    public List<Patient> findAll() {
        return dao.findAll();
    }

    public void save(Patient patient) {
        dao.save(patient);
    }

    public void update(Patient patient) {
        dao.update(patient);
    }

    public void delete(Patient patient) {
        dao.delete(patient);
    }
}
