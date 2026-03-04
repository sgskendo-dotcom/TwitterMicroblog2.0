package com.guadagno.twitter.modello;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Messaggio {
    private int id;
    private Utente autore;
    private String testo;
    private String hashtag;
    private String dataPubblicazione;

    // LA NUOVA AGGIUNTA! Lo spazio per salvare il percorso della foto sul computer 🖼️
    private String immagine;

    // Costruttore originale (Lasciato intatto per non rompere i Canali di comunicazione!)
    public Messaggio(Utente autore, String testo, String hashtag) {
        this.autore = autore;
        this.testo = testo;
        this.hashtag = hashtag;
        this.immagine = null; // Di base un tweet non ha foto

        DateTimeFormatter orologio = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        this.dataPubblicazione = LocalDateTime.now().format(orologio);
    }

    // Costruttore per quando l'Operaio ripesca i Tweet (ora legge anche la foto!)
    public Messaggio(int id, Utente autore, String testo, String hashtag, String dataGiaSalvata, String immagine) {
        this.id = id;
        this.autore = autore;
        this.testo = testo;
        this.hashtag = hashtag;
        this.dataPubblicazione = dataGiaSalvata;
        this.immagine = immagine;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Utente getAutore() { return autore; }
    public String getTesto() { return testo; }
    public String getHashtag() { return hashtag; }
    public String getDataPubblicazione() { return dataPubblicazione; }

    // I nuovi poteri per leggere l'immagine
    public String getImmagine() { return immagine; }
    public void setImmagine(String immagine) { this.immagine = immagine; }
}