package de.bewerbungsmanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.Image;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    private ErinnerungsDienst erinnerungsDienst;

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {

        Datenbank.verbindungTesten();
        Datenbank.tabellenErstellen();

        erinnerungsDienst = new ErinnerungsDienst();
        erinnerungsDienst.starten();

        scene = new Scene(loadFXML("primary"), 700, 650);
        stage.setTitle("Mein BewerbungsManager");
        Image icon = new Image(getClass().getResourceAsStream("/icons/bewerbungsmanager-icon.png"));
        stage.getIcons().add(icon);
        stage.setScene(scene);
        stage.show();
        stage.setOnHidden(event -> System.out.println("DEBUG: Das Hauptfenster wurde ausgeblendet!"));
    }

    @Override
    public void stop() {
        if (erinnerungsDienst != null) {
            erinnerungsDienst.stoppen();
        }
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