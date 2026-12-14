package de.bewerbungsmanager;

import java.awt.AWTException;
import java.awt.image.BufferedImage;
import java.awt.SystemTray;
import java.awt.TrayIcon;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.time.LocalDate;
import java.util.List;

public class ErinnerungsDienst {
    private ScheduledExecutorService scheduler;
    private SystemTray tray;
    private TrayIcon trayIcon;

    public void starten() {
        scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(this::erinnerungenPruefen, 0, 1, TimeUnit.HOURS);
    }

    private void erinnerungenPruefen() {

        System.out.println("Erinnerungsdienst läuft!");

        List<Bewerbung> bewerbungen = Datenbank.laden();

        LocalDate heute = LocalDate.now();

        for (Bewerbung bewerbung : bewerbungen) {

            LocalDate erinnerung = bewerbung.getNaechsteErinnerung();

            if (bewerbung.isErinnerungAktiv() && erinnerung != null && !erinnerung.isAfter(heute)) {
                benachrichtigungAnzeigen("Bewerbungserinnerung",
                        "Von " + bewerbung.getUnternehmen() + " ist eine Rückmeldung fällig.");

                int intervall = bewerbung.getErinnerungsIntervall();

                if (intervall <= 0) {
                    intervall = 1;
                }

                LocalDate neuerTermin = heute.plusDays(intervall);

                bewerbung.setNaechsteErinnerung(neuerTermin);

                Datenbank.aktualisieren(bewerbung);
            }
        }
    }

    public void stoppen() {
        if (scheduler != null) {
            scheduler.shutdown();
        }

        if (tray != null && trayIcon != null) {
            tray.remove(trayIcon);
        }
    }

    private void benachrichtigungAnzeigen(String titel, String nachricht) {
        if (!SystemTray.isSupported()) {
            System.out.println("Systembenachrichtigungen werden nicht unterstützt!");
            return;
        }

        try {
            tray = SystemTray.getSystemTray();

            BufferedImage bild = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);

            trayIcon = new TrayIcon(bild, "BewerbungsManager");

            trayIcon.setImageAutoSize(true);
            tray.add(trayIcon);

            trayIcon.displayMessage(titel, nachricht, TrayIcon.MessageType.INFO);

        } catch (AWTException e) {
            e.printStackTrace();
        }
    }
}
