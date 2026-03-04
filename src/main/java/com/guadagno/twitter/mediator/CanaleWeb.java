package com.guadagno.twitter.mediator;

import com.guadagno.twitter.modello.Utente;

// Questa è una scatolina in BASSO A DESTRA dello schema del prof (ConcreteColleague)
public class CanaleWeb extends CanaleColleague {

    public CanaleWeb(TwitterMediator vigile) {
        super(vigile); // Passiamo il vigile allo stampino base
    }

    @Override
    public void invia(String testo, String hashtag, Utente autore) {
        // Il telefono "Sito Web" passa il messaggio al Vigile!
        this.vigileCentrale.smistaMessaggio(testo + " [via Sito Web]", hashtag, autore);
    }
}