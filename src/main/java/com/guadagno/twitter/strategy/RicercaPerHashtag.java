package com.guadagno.twitter.strategy;

import com.guadagno.twitter.controller.Twitter;

// Questa è la scatola "ConcreteStrategyB" dello schema del prof.
// È l'investigatore specializzato nel cercare gli Hashtag (#)
public class RicercaPerHashtag implements StrategiaRicerca {

    @Override
    public Object eseguiRicerca(String parolaDaCercare) {
        // Cerca i messaggi con quell'hashtag e li riporta in base!
        return Twitter.getIstanza().cercaPerHashtag(parolaDaCercare);
    }
}