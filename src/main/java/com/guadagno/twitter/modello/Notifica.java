package com.guadagno.twitter.modello;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Notifica {

    private int id; // La targhetta della busta
    private String destinatario; // A chi è rivolta? (Es. al Capitano)
    private String messaggio; // Cosa c'è scritto? (Es. Pippo ha messo Like!)
    private String data; // Quando è arrivata?
    private boolean daLeggere; // Il trucco per il pallino rosso! Vero=Nuova, Falso=Già letta

    // COSTRUTTORE 1: Quando nasce una NUOVA notifica
    public Notifica(String destinatario, String messaggio) {
        this.destinatario = destinatario;
        this.messaggio = messaggio;

        DateTimeFormatter orologio = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        this.data = LocalDateTime.now().format(orologio);

        // Appena nasce, ovviamente è ancora da leggere!
        this.daLeggere = true;
    }

    // COSTRUTTORE 2: Quando l'Operaio ripesca una VECCHIA notifica dal magazzino
    public Notifica(int id, String destinatario, String messaggio, String data, boolean daLeggere) {
        this.id = id;
        this.destinatario = destinatario;
        this.messaggio = messaggio;
        this.data = data;
        this.daLeggere = daLeggere;
    }

    // --- I POTERI PER LEGGERE LA BUSTA ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDestinatario() { return destinatario; }
    public String getMessaggio() { return messaggio; }
    public String getData() { return data; }

    public boolean isDaLeggere() { return daLeggere; }
    public void setDaLeggere(boolean daLeggere) { this.daLeggere = daLeggere; }
}