package com.clinic.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "rendezvous")
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "medecin_id")
    private Medecin medecin;

    @Column(name = "dateHeure")
    private LocalDateTime dateHeure;

    private String motif;

    public RendezVous() {}

    // Getters et setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Medecin getMedecin() {
        return medecin;
    }

    public void setMedecin(Medecin medecin) {
        this.medecin = medecin;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    // Compatibilité avec l'ancien modèle (getDate/getHeure)
    public LocalDate getDate() {
        return dateHeure != null ? dateHeure.toLocalDate() : null;
    }

    public LocalTime getHeure() {
        return dateHeure != null ? dateHeure.toLocalTime() : null;
    }

    public void setDate(LocalDate date) {
        if (date == null) {
            this.dateHeure = null;
            return;
        }
        LocalTime time = this.dateHeure != null ? this.dateHeure.toLocalTime() : LocalTime.of(0, 0);
        this.dateHeure = LocalDateTime.of(date, time);
    }

    public void setHeure(LocalTime heure) {
        if (heure == null) {
            this.dateHeure = null;
            return;
        }
        LocalDate date = this.dateHeure != null ? this.dateHeure.toLocalDate() : LocalDate.now();
        this.dateHeure = LocalDateTime.of(date, heure);
    }
}
