package de.bewerbungsmanager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Datenbank {

    public static Connection verbinden() throws SQLException, java.io.IOException {
        Path datenOrdner = Path.of(System.getProperty("user.home"), "BewerbungsManager");
        Files.createDirectories(datenOrdner);
        Path datenbankDatei = datenOrdner.resolve("bewerbungsmanager.db");
        String url = "jdbc:sqlite:" + datenbankDatei;
        Connection verbindung = DriverManager.getConnection(url);

        Statement statement = verbindung.createStatement();
        statement.execute("PRAGMA foreign_keys = ON;");
        statement.close();

        return verbindung;
    }

    public static void verbindungTesten() {

        try (Connection verbindung = verbinden()) {
            System.out.println("SQLite-Verbindung erfolgreich!");
            System.out.println("Datenbank ist geöffnet.");

        } catch (Exception e) {
            System.out.println("Verbindung fehlgeschlagen!");
            e.printStackTrace();
        }
    }

    public static void tabellenErstellen() {

        try (Connection verbindung = verbinden(); Statement statement = verbindung.createStatement()) {
            String sql = """
                    CREATE TABLE IF NOT EXISTS bewerbungen (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    unternehmen TEXT NOT NULL,
                    stelle TEXT NOT NULL,
                    status TEXT,
                    erinnerungs_intervall INTEGER,
                    naechste_erinnerung TEXT,
                    kontakt TEXT,
                    notizen TEXT,
                    erinnerung_aktiv INTEGER DEFAULT 1)""";

            statement.execute(sql);

            try (ResultSet spalten = verbindung.getMetaData().getColumns(null, null, "bewerbungen",
                    "naechste_erinnerung")) {
                if (!spalten.next()) {
                    statement.execute("ALTER TABLE bewerbungen ADD COLUMN naechste_erinnerung TEXT");
                }
            }

            try (ResultSet spalten = verbindung.getMetaData().getColumns(null, null, "bewerbungen",
                    "erinnerung_aktiv")) {
                if (!spalten.next()) {
                    statement.execute("ALTER TABLE bewerbungen ADD COLUMN erinnerung_aktiv INTEGER DEFAULT 1");
                }
            }

            String dokumenteSql = """
                    CREATE TABLE IF NOT EXISTS bewerbungsdokumente (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    bewerbung_id INTEGER NOT NULL,
                    dateipfad TEXT NOT NULL,
                    FOREIGN KEY (bewerbung_id) REFERENCES bewerbungen(id)
                    )
                    """;
            statement.execute(dokumenteSql);
            System.out.println("Tabelle bewerbungen wurde erstellt!");

        } catch (Exception e) {
            System.out.println("Fehler beim Erstellen der Tabelle!");
            e.printStackTrace();
        }
    }

    public static boolean speichern(Bewerbung bewerbung) {
        String sql = """
                INSERT INTO bewerbungen
                (unternehmen, stelle, status, erinnerungs_intervall, naechste_erinnerung, erinnerung_aktiv)
                VALUES(?, ?, ?, ?, ?, ?)
                """;

        try (Connection verbindung = verbinden();
                PreparedStatement statement = verbindung.prepareStatement(sql)) {

            statement.setString(1, bewerbung.getUnternehmen());
            statement.setString(2, bewerbung.getStelle());
            statement.setString(3, bewerbung.getStatus());
            statement.setInt(4, bewerbung.getErinnerungsIntervall());
            statement.setString(5,
                    bewerbung.getNaechsteErinnerung() == null ? null : bewerbung.getNaechsteErinnerung().toString());
            statement.setInt(6, bewerbung.isErinnerungAktiv() ? 1 : 0);

            statement.executeUpdate();

            try (Statement idAbfrage = verbindung.createStatement();
                    ResultSet ergebnis = idAbfrage.executeQuery("SELECT last_insert_rowid()")) {

                if (ergebnis.next()) {
                    int neueId = ergebnis.getInt(1);
                    bewerbung.setId(neueId);
                }
            }

            System.out.println("Bewerbung wurde gespeichert!");
            return true;

        } catch (Exception e) {
            e.printStackTrace();

            javafx.application.Platform.runLater(() -> {
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.ERROR);
                alert.setTitle("Datenbankfehler");
                alert.setHeaderText("Speichern fehlgeschlagen");
                alert.setContentText(e.toString());
                alert.showAndWait();
            });
            return false;
        }
    }

    public static int dokumentSpeichern(int bewerbungId, String dateipfad) {
        String sql = """
                INSERT INTO bewerbungsdokumente (bewerbung_id, dateipfad)
                VALUES(?, ?)
                """;
        try (Connection verbindung = verbinden();
                PreparedStatement statement = verbindung.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, bewerbungId);
            statement.setString(2, dateipfad);

            statement.executeUpdate();

            try (ResultSet ergebnis = statement.getGeneratedKeys()) {
                if (ergebnis.next()) {
                    return ergebnis.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1;
    }

    public static List<BewerbungsDokument> dokumenteLaden(int bewerbungId) {

        List<BewerbungsDokument> dokumente = new ArrayList<>();

        String spl = """
                SELECT id, dateipfad
                FROM bewerbungsdokumente
                WHERE bewerbung_id = ?
                """;
        try (Connection verbindung = verbinden();
                PreparedStatement statement = verbindung.prepareStatement(spl)) {

            statement.setInt(1, bewerbungId);

            ResultSet ergebnis = statement.executeQuery();

            while (ergebnis.next()) {

                int id = ergebnis.getInt("id");
                String dateipfad = ergebnis.getString("dateipfad");

                BewerbungsDokument dokument = new BewerbungsDokument(id, dateipfad);

                dokumente.add(dokument);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return dokumente;
    }

    public static boolean dokumentLoeschen(int dokumentId) {

        String sql = """
                DELETE FROM bewerbungsdokumente
                WHERE id = ?
                """;

        try (Connection verbindung = verbinden();
                PreparedStatement statement = verbindung.prepareStatement(sql)) {

            statement.setInt(1, dokumentId);

            int betroffeneZeilen = statement.executeUpdate();

            return betroffeneZeilen > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean aktualisieren(Bewerbung bewerbung) {
        String sql = """
                UPDATE bewerbungen
                SET unternehmen = ?,
                    stelle = ?,
                    status = ?,
                    erinnerungs_intervall = ?,
                    naechste_erinnerung = ?,
                    erinnerung_aktiv = ?
                WHERE id = ?
                """;

        try (Connection verbindung = verbinden();
                PreparedStatement statement = verbindung.prepareStatement(sql)) {

            statement.setString(1, bewerbung.getUnternehmen());
            statement.setString(2, bewerbung.getStelle());
            statement.setString(3, bewerbung.getStatus());
            statement.setInt(4, bewerbung.getErinnerungsIntervall());
            statement.setString(5,
                    bewerbung.getNaechsteErinnerung() == null ? null : bewerbung.getNaechsteErinnerung().toString());
            statement.setInt(6, bewerbung.isErinnerungAktiv() ? 1 : 0);
            statement.setInt(7, bewerbung.getId());

            statement.executeUpdate();
            System.out.println("Bewerbung wurde aktualisiert!");
            return true;

        } catch (Exception e) {
            System.out.println("Fehler beim Aktualisieren der Bewerbung!");
            e.printStackTrace();
            return false;
        }
    }

    public static boolean loeschen(int id) {
        String dokumenteSql = "DELETE FROM bewerbungsdokumente WHERE bewerbung_id = ?";
        String bewerbungSql = "DELETE FROM bewerbungen WHERE id = ?";

        try (Connection verbindung = verbinden()) {

            verbindung.setAutoCommit(false);

            try (PreparedStatement dokuStatement = verbindung.prepareStatement(dokumenteSql);
                    PreparedStatement bewerbungStatement = verbindung.prepareStatement(bewerbungSql)) {

                dokuStatement.setInt(1, id);
                dokuStatement.executeUpdate();

                bewerbungStatement.setInt(1, id);
                int betroffeneZeilen = bewerbungStatement.executeUpdate();

                verbindung.commit();

                return betroffeneZeilen > 0;
            } catch (Exception e) {
                verbindung.rollback();
                throw e;
            }

        } catch (Exception e) {
            System.out.println("Fehler beim Löschen der Bewerbung!");
            e.printStackTrace();
            return false;
        }

    }

    public static List<Bewerbung> laden() {
        List<Bewerbung> bewerbungen = new ArrayList<>();

        String sql = "SELECT * FROM bewerbungen";

        try (Connection verbindung = verbinden();
                PreparedStatement statement = verbindung.prepareStatement(sql);
                ResultSet ergebnis = statement.executeQuery()) {

            while (ergebnis.next()) { // next gehört zu dem Java-Paket SQL
                int id = ergebnis.getInt("id");
                String unternehmen = ergebnis.getString("unternehmen");
                String stelle = ergebnis.getString("stelle");
                String status = ergebnis.getString("status");
                int intervall = ergebnis.getInt("erinnerungs_intervall");
                String erinnerungText = ergebnis.getString("naechste_erinnerung");
                LocalDate naechsteErinnerung = erinnerungText == null ? null : LocalDate.parse(erinnerungText);
                int erinnerungAktiv = ergebnis.getInt("erinnerung_aktiv");

                Bewerbung neueBewerbung = new Bewerbung(id, unternehmen, stelle, status, intervall, naechsteErinnerung); // hier
                                                                                                                         // werden
                // Java-Objekte erstellt (für die graphische Oberfläche zur Darstellung der
                // Objekte der SQLite?) für die ArrayList als Ausgabe.
                neueBewerbung.setErinnerungAktiv(erinnerungAktiv == 1);

                bewerbungen.add(neueBewerbung);
            }

        } catch (Exception e) {
            System.out.println("Fehler beim Laden der Bewerbungen!");
            e.printStackTrace();
        }

        return bewerbungen;
    }

}
