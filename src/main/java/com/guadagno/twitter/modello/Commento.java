package com.guadagno.twitter.modello;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Commento {

    // LA NUOVA TARGHETTA! Servirà per mettere i Like ai commenti ❤️
    private int id;

    private Utente autore;
    private String testo;
    private String dataPubblicazione;

    // Costruttore 1: Quando tu scrivi un NUOVO commento
    public Commento(Utente autore, String testo) {
        this.autore = autore;
        this.testo = testo;

        DateTimeFormatter orologio = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        this.dataPubblicazione = LocalDateTime.now().format(orologio);
    }

    // Costruttore 2: Quando l'Operaio ripesca il commento (e ci riattacca la targhetta!)
    public Commento(int id, Utente autore, String testo, String dataGiaSalvata) {
        this.id = id; // La targhetta di ferro
        this.autore = autore;
        this.testo = testo;
        this.dataPubblicazione = dataGiaSalvata;
    }

    // I poteri per leggere la targhetta
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // I poteri per leggere il post-it
    public Utente getAutore() { return autore; }
    public String getTesto() { return testo; }
    public String getDataPubblicazione() { return dataPubblicazione; }
}