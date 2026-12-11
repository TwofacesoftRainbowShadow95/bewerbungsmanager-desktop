package de.bewerbungsmanager;

import java.time.LocalDate;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

public class NewApplicationController {

    @FXML
    private TextField unternehmenField;

    @FXML
    private TextField stelleField;

    @FXML
    private ComboBox<String> statusBox;

    @FXML
    private TextField erinnerungsIntervallField;

    @FXML
    private CheckBox erinnerungAktivBox;

    private ApplicationsController applicationsController;

    private Bewerbung zuBearbeitendeBewerbung;

    @FXML
    private void initialize() {
        statusBox.getItems().addAll(
                "Noch nicht versendet",
                "Bewerbung versendet",
                "Rückmeldung ausstehend",
                "Vorstellungsgespräch",
                "Absage",
                "Zusage");

        statusBox.setValue("Noch nicht versendet");
    }

    public void setApplicationsController(ApplicationsController controller) {
        this.applicationsController = controller;
    }

    public void bearbeiten(Bewerbung bewerbung) {
        zuBearbeitendeBewerbung = bewerbung;

        unternehmenField.setText(bewerbung.getUnternehmen());
        stelleField.setText(bewerbung.getStelle());
        statusBox.setValue(bewerbung.getStatus());

        erinnerungsIntervallField.setText(String.valueOf(bewerbung.getErinnerungsIntervall()));
        erinnerungAktivBox.setSelected(bewerbung.isErinnerungAktiv());
    }

    @FXML
    private void abbrechen() {
        unternehmenField.getScene().getWindow().hide();
    }

    @FXML
    private void speichern() {
        String unternehmen = unternehmenField.getText().trim();
        String stelle = stelleField.getText().trim();
        String status = statusBox.getValue();
        String erinnerungsText = erinnerungsIntervallField.getText().trim();

        if (unternehmen.isEmpty() || stelle.isEmpty() || erinnerungsText.isEmpty() || status == null) {
            Alert meldung = new Alert(AlertType.WARNING);
            meldung.setTitle("Fehlende Angaben");
            meldung.setHeaderText("Bitte alle Pflichtfelder ausfüllen");
            meldung.setContentText("Unternehmen, Stelle, Status und Erinnerungsintervall werden benötigt.");
            meldung.showAndWait();
            return;
        }

        int erinnerungsIntervall;

        try {
            erinnerungsIntervall = Integer.parseInt(erinnerungsText);

            if (erinnerungsIntervall < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Alert meldung = new Alert(AlertType.WARNING);
            meldung.setTitle("Ungültiges Erinnerungsintervall");
            meldung.setHeaderText("Bitte gib eine gültige Zahl ein.");
            meldung.setContentText("Das Erinnerungsintervall muss eine Zahl ab 0 sein.");
            meldung.showAndWait();
            return;
        }

        LocalDate naechsteErinnerung = erinnerungAktivBox.isSelected() ? LocalDate.now().plusDays(erinnerungsIntervall)
                : null;

        if (zuBearbeitendeBewerbung == null) {
            Bewerbung neueBewerbung = new Bewerbung(unternehmen, stelle, status, erinnerungsIntervall,
                    naechsteErinnerung);
            neueBewerbung.setErinnerungAktiv(erinnerungAktivBox.isSelected());
            Datenbank.speichern(neueBewerbung);
            applicationsController.bewerbungHinzufuegen(neueBewerbung);
        } else {
            zuBearbeitendeBewerbung.setUnternehmen(unternehmen);
            zuBearbeitendeBewerbung.setStelle(stelle);
            zuBearbeitendeBewerbung.setStatus(status);
            zuBearbeitendeBewerbung.setErinnerungsIntervall(erinnerungsIntervall);
            zuBearbeitendeBewerbung.setNaechsteErinnerung(naechsteErinnerung);
            zuBearbeitendeBewerbung.setErinnerungAktiv(erinnerungAktivBox.isSelected());

            Datenbank.aktualisieren(zuBearbeitendeBewerbung);
            applicationsController.bewerbungAktualisieren(zuBearbeitendeBewerbung);
        }

        unternehmenField.getScene().getWindow().hide();
    }
}
