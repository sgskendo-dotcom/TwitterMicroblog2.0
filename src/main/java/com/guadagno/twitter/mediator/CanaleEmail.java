package com.guadagno.twitter.mediator;

import com.guadagno.twitter.modello.Utente;

public class CanaleEmail extends CanaleColleague {

    public CanaleEmail(TwitterMediator vigile) {
        super(vigile);
    }

    @Override
    public void invia(String testo, String hashtag, Utente autore) {
        this.vigileCentrale.smistaMessaggio(testo + " [via Email]", hashtag, autore);
    }
}