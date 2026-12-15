module de.bewerbungsmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;
    requires transitive java.sql;
    requires org.xerial.sqlitejdbc;
    requires java.desktop;
    requires java.prefs;

    opens de.bewerbungsmanager to javafx.fxml;

    exports de.bewerbungsmanager;
}
