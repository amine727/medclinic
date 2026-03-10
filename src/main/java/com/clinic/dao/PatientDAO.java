package com.clinic.dao;

import com.clinic.entity.Patient;

public class PatientDAO extends GenericDAOImpl<Patient> {
    public PatientDAO() {
        super(Patient.class);
    }
}
