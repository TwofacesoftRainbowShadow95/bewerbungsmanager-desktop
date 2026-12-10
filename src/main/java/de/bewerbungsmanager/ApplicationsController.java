package de.bewerbungsmanager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.Parent;
import javafx.scene.Scene;

import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

public class ApplicationsController {

    @FXML
    private TableView<Bewerbung> applicationsTable;

    @FXML
    private ListView<BewerbungsDokument> dokumentenListe;

    @FXML
    private TableColumn<Bewerbung, String> unternehmenColumn;

    @FXML
    private TableColumn<Bewerbung, String> stelleColumn;

    @FXML
    private TableColumn<Bewerbung, String> statusColumn;

    @FXML
    private TableColumn<Bewerbung, Integer> erinnerungColumn;

    @FXML
    private TableColumn<Bewerbung, LocalDate> naechsteErinnColumn;

    @FXML
    private TableColumn<Bewerbung, Void> aktionenColumn;

    private ObservableList<Bewerbung> bewerbungen = FXCollections.observableArrayList();

    public void bewerbungHinzufuegen(Bewerbung bewerbung) {
        bewerbungen.add(bewerbung);
    }

    public void bewerbungAktualisieren(Bewerbung bewerbung) {
        applicationsTable.refresh();
    }

    private ApplicationsController applicationsController;

    public void setApplicationsController(ApplicationsController controller) {
        this.applicationsController = controller;
    }

    @FXML
    private void initialize() {
        bewerbungen.addAll(Datenbank.laden());

        applicationsTable.setItems(bewerbungen);

        dokumentenListe.setCellFactory(liste -> new ListCell<>() {
            @Override
            protected void updateItem(BewerbungsDokument dokument, boolean empty) {
                super.updateItem(dokument, empty);

                if (empty || dokument == null) {
                    setGraphic(null);
                    setText(null);
                } else {

                    Label dateiname = new Label(new File(dokument.getDateipfad()).getName());

                    Button loeschenButton = new Button("X");

                    loeschenButton.setStyle(
                            "-fx-text-fill: red; " +
                                    "-fx-background-color: transparent; " +
                                    "-fx-font-weight: bold; " +
                                    "-fx-cursor: hand;");

                    loeschenButton.setOnAction(event -> {

                        Alert bestaetigung = new Alert(Alert.AlertType.CONFIRMATION);

                        bestaetigung.setTitle("Dokument löschen");
                        bestaetigung.setHeaderText("Dokument wirklich entfernen?");
                        bestaetigung.setContentText(dateiname.getText());

                        if (bestaetigung.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                            boolean geloescht = Datenbank.dokumentLoeschen(dokument.getId());

                            if (geloescht) {
                                getListView().getItems().remove(dokument);
                            } else {
                                System.out.print("Dokument konnte nicht gelöscht werden!");
                            }
                        }
                    });

                    HBox zeile = new HBox(10, dateiname, loeschenButton);

                    setText(null);
                    setGraphic(zeile);
                }
            }
        });

        unternehmenColumn.setCellValueFactory(new PropertyValueFactory<>("unternehmen"));

        stelleColumn.setCellValueFactory(new PropertyValueFactory<>("stelle"));

        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        erinnerungColumn.setCellValueFactory(new PropertyValueFactory<>("erinnerungsIntervall"));

        naechsteErinnColumn.setCellValueFactory(new PropertyValueFactory<>("naechsteErinnerung"));

        aktionenColumn.setCellFactory(spalte -> new TableCell<Bewerbung, Void>() {

            private final Button loeschenButton = new Button("X");

            {
                loeschenButton.setStyle("-fx-text-fill: red;" + "-fx-background-color: transparent;"
                        + "-fx-font-size: 16px" + "-fx-font-weight: bold;" + "-fx-cursor: hand;");
                loeschenButton.setOnAction(event -> {
                    Bewerbung bewerbung = getTableView().getItems().get(getIndex());
                    bewerbungEntfernen(bewerbung);
                });
            }

            @Override
            protected void updateItem(Void item, boolean leer) {
                super.updateItem(item, leer);

                if (leer || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }

                Bewerbung ausgewaehlteBewerbung = getTableView().getSelectionModel().getSelectedItem();

                if (getTableRow().getItem() == ausgewaehlteBewerbung) {
                    setGraphic(loeschenButton);
                } else {
                    setGraphic(null);
                }
            }
        });

        applicationsTable.getSelectionModel().selectedItemProperty()
                .addListener((observable, alteBewerbung, neueBewerbung) -> {
                    applicationsTable.refresh();
                    dokumentenListe.getItems().clear();
                    System.out.println("Dokumentenliste verbunden: " + dokumentenListe);
                    System.out.println("Listeneinträge nach dem Leeren: " + dokumentenListe.getItems());

                    if (neueBewerbung != null) {
                        for (BewerbungsDokument dokument : Datenbank.dokumenteLaden(neueBewerbung.getId())) {
                            dokumentenListe.getItems().add(dokument);
                        }
                    }
                });
    }

    @FXML
    private void backToHome() throws IOException {
        App.setRoot("primary");
    }

    @FXML
    private void bewerbungEntfernen(Bewerbung bewerbung) {
        Alert meldung = new Alert(AlertType.CONFIRMATION);

        meldung.setTitle("Bewerbung entfernen");
        meldung.setHeaderText("Möchtest du diese Bewerbung wirklich entfernen?");
        meldung.setContentText("Unternehmen: " + bewerbung.getUnternehmen() + "\nstelle: " + bewerbung.getStelle());

        java.util.Optional<javafx.scene.control.ButtonType> ergebnis = meldung.showAndWait();

        if (ergebnis.isPresent() && ergebnis.get() == javafx.scene.control.ButtonType.OK) {

            boolean geloescht = Datenbank.loeschen(bewerbung.getId());

            if (geloescht) {
                bewerbungen.remove(bewerbung);
                dokumentenListe.getItems().clear();
                applicationsTable.getSelectionModel().clearSelection();

                System.out.println("Bewerbung wurde entfernt.");
            } else {
                System.out.println("Bewerbung konnte nicht gelöscht werden!");
            }
        }
    }

    @FXML
    private void neueBewerbung() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("new-application.fxml"));

        Parent root = loader.load();

        NewApplicationController controller = loader.getController();
        controller.setApplicationsController(this);

        Stage fenster = new Stage();
        fenster.setTitle("Neue Bewerbung anlegen");
        fenster.setScene(new Scene(root));
        fenster.show();
    }

    @FXML
    private void bewerbungBearbeiten() throws IOException {
        Bewerbung ausgewaehlteBewerbung = applicationsTable.getSelectionModel().getSelectedItem();

        if (ausgewaehlteBewerbung == null) {
            System.out.println("Bitte zuerst eine Bewerbung auswählen!");
            return;
        }

        FXMLLoader loader = new FXMLLoader(App.class.getResource("new-application.fxml"));

        Parent root = loader.load();

        NewApplicationController controller = loader.getController();
        controller.setApplicationsController(this);
        controller.bearbeiten(ausgewaehlteBewerbung);

        Stage fenster = new Stage();
        fenster.setTitle("Bewerbung bearbeiten");
        fenster.setScene(new Scene(root));
        fenster.show();
    }

    @FXML
    private void dokumentHinzufuegen() {
        Bewerbung ausgewaehlteBewerbung = applicationsTable.getSelectionModel().getSelectedItem();

        if (ausgewaehlteBewerbung == null) {
            System.out.println("Bitte zuerst eine Bewerbung auswählen!");
            return;
        }

        System.out.println("Ausgewählt: " + ausgewaehlteBewerbung.getUnternehmen());

        FileChooser dateiauswahl = new FileChooser();

        dateiauswahl.setTitle("Dokument auswählen");

        File ausgewaehlteDatei = dateiauswahl.showOpenDialog(applicationsTable.getScene().getWindow());

        if (ausgewaehlteDatei == null) {
            return;
        }

        System.out.println("Datei ausgewählt" + ausgewaehlteDatei.getAbsolutePath());

        String dateipfad = ausgewaehlteDatei.getAbsolutePath();

        int dokumentId = Datenbank.dokumentSpeichern(ausgewaehlteBewerbung.getId(), dateipfad);

        if (dokumentId == -1) {
            System.out.println("Dokument konnte nicht gespeichert werden!");
            return;
        }

        ausgewaehlteBewerbung.dokumentHinzufuegen(dateipfad);

        BewerbungsDokument dokument = new BewerbungsDokument(dokumentId, dateipfad);

        dokumentenListe.getItems().add(dokument);

        System.out.println("Einträge in der Liste: " + dokumentenListe.getItems());
    }
}
