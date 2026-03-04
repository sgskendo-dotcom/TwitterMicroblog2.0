package com.guadagno.twitter.mediator;

import com.guadagno.twitter.modello.Utente;

// Questa è la scatolina in ALTO A DESTRA dello schema del prof ("Colleague")
public abstract class CanaleColleague {

    // Questo è il "filo" che collega il canale direttamente al Vigile Urbano
    // (nello schema del prof è la freccia che va da Colleague a Mediator)
    protected TwitterMediator vigileCentrale;

    // Costruttore: quando compriamo un telefono, dobbiamo dirgli a quale Vigile rivolgersi
    public CanaleColleague(TwitterMediator vigile) {
        this.vigileCentrale = vigile;
    }

    // L'azione generica che ogni canale dovrà fare: Inviare!
    public abstract void invia(String testo, String hashtag, Utente autore);
}