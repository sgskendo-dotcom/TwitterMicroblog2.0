package com.guadagno.twitter.mediator;

import com.guadagno.twitter.modello.Utente;

public class CanaleSMS extends CanaleColleague {

    public CanaleSMS(TwitterMediator vigile) {
        super(vigile);
    }

    @Override
    public void invia(String testo, String hashtag, Utente autore) {
        this.vigileCentrale.smistaMessaggio(testo + " [via SMS]", hashtag, autore);
    }
}