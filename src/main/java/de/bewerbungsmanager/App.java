package de.bewerbungsmanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {

        Datenbank.verbindungTesten();
        Datenbank.tabellenErstellen();

        List<Bewerbung> bewerbungen = Datenbank.laden();

        Bewerbung test = new Bewerbung(3, "Test GmbH", "Java-Entwicklerin", "Vorstellungsgespräch", 7);
        Datenbank.aktualisieren(test);

        for (Bewerbung bewerbung : bewerbungen) {
            System.out.println(bewerbung.getUnternehmen());
            System.out.println(bewerbung.getStelle());
        }

        scene = new Scene(loadFXML("primary"), 640, 480);
        stage.setTitle("Mein BewerbungsManager");
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

}