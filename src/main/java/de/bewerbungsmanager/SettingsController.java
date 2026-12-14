package de.bewerbungsmanager;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import java.io.IOException;
import java.util.prefs.Preferences;

public class SettingsController {
    @FXML
    private void backToHome() throws IOException {
        App.setRoot("primary");
    }

    @FXML
    private TextField intervallField;
    private final Preferences einstellungen = Preferences.userNodeForPackage(SettingsController.class);

    @FXML
    public void initialize() {
        int intervall = einstellungen.getInt("standardIntervall", 7);
        intervallField.setText(String.valueOf(intervall));
    }

    @FXML
    private void einstellungenSpeichern() {
        try {
            int intervall = Integer.parseInt(intervallField.getText());

            if (intervall < 0) {
                throw new NumberFormatException();
            }

            einstellungen.putInt("standardIntervall", intervall);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Einstellungen");
            alert.setHeaderText(null);
            alert.setContentText("Einstellungen wurden gespeichert!");
            alert.showAndWait();

        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ungültige Eingabe");
            alert.setHeaderText(null);
            alert.setContentText("Bitte gib eine gültige Zahl ab 0 ein.");
            alert.showAndWait();
        }
    }
}
