package com.guadagno.twitter.strategy;

import com.guadagno.twitter.controller.Twitter;

// Questa è la scatola "ConcreteStrategyA" dello schema del prof.
// È l'investigatore specializzato nel trovare le persone!
public class RicercaPerUtente implements StrategiaRicerca {

    @Override
    public Object eseguiRicerca(String parolaDaCercare) {
        // Cerca la persona nel librone centrale e la riporta in base!
        return Twitter.getIstanza().cercaUtente(parolaDaCercare);
    }
}