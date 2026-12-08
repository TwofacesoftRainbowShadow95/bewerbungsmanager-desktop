package de.bewerbungsmanager;

public class BewerbungsDokument {

    private int id;
    private String dateipfad;

    public BewerbungsDokument(int id, String dateipfad) {
        this.id = id;
        this.dateipfad = dateipfad;
    }

    public int getId() {
        return id;
    }

    public String getDateipfad() {
        return dateipfad;
    }
}
