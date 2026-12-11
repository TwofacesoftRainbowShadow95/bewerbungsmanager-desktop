package de.bewerbungsmanager;

import java.time.LocalDate;
import java.util.ArrayList;

public class Bewerbung {
    private int id;
    private String unternehmen;
    private String stelle;
    private String status;
    private int erinnerungsIntervall;
    private LocalDate naechsteErinnerung;
    private ArrayList<String> dokumente = new ArrayList<>();
    private boolean erinnerungAktiv = true;

    public Bewerbung(int id, String unternehmen, String stelle, String status, int erinnerungsIntervall,
            LocalDate naechsteErinnerung) {
        this.id = id;
        this.unternehmen = unternehmen;
        this.stelle = stelle;
        this.status = status;
        this.erinnerungsIntervall = erinnerungsIntervall;
        this.naechsteErinnerung = naechsteErinnerung;

    }

    public Bewerbung(String unternehmen, String stelle, String status, int erinnerungs_intervall,
            LocalDate naechsteErinnerung) {
        this(0, unternehmen, stelle, status, erinnerungs_intervall, naechsteErinnerung);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUnternehmen() {
        return unternehmen;
    }

    public void setUnternehmen(String unternehmen) {
        this.unternehmen = unternehmen;
    }

    public String getStelle() {
        return stelle;
    }

    public void setStelle(String stelle) {
        this.stelle = stelle;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getErinnerungsIntervall() {
        return erinnerungsIntervall;
    }

    public void setErinnerungsIntervall(int erinnerungsIntervall) {
        this.erinnerungsIntervall = erinnerungsIntervall;
    }

    public LocalDate getNaechsteErinnerung() {
        return naechsteErinnerung;
    }

    public void setNaechsteErinnerung(LocalDate naechsteErinnerung) {
        this.naechsteErinnerung = naechsteErinnerung;
    }

    public void dokumentHinzufuegen(String dateipfad) {
        dokumente.add(dateipfad);
    }

    public ArrayList<String> getDokumente() {
        return dokumente;
    }

    public boolean isErinnerungAktiv() {
        return erinnerungAktiv;
    }

    public void setErinnerungAktiv(boolean erinnerungAktiv) {
        this.erinnerungAktiv = erinnerungAktiv;
    }
}
