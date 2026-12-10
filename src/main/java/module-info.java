module de.bewerbungsmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;

    opens de.bewerbungsmanager to javafx.fxml;

    exports de.bewerbungsmanager;
}
