package com.guadagno.twitter.mediator;

import com.guadagno.twitter.modello.Utente;

public class CanaleMessaggistica extends CanaleColleague {

    public CanaleMessaggistica(TwitterMediator vigile) {
        super(vigile);
    }

    @Override
    public void invia(String testo, String hashtag, Utente autore) {
        this.vigileCentrale.smistaMessaggio(testo + " [via Messaggistica]", hashtag, autore);
    }
}