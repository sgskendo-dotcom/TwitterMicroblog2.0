package com.guadagno.twitter.mediator;

import com.guadagno.twitter.modello.Utente;

// Questa è la scatolina in ALTO A SINISTRA dello schema del prof ("Mediator")
public interface TwitterMediator {

    // Il vigile ha un solo compito: smistare i messaggi che arrivano dai vari canali
    void smistaMessaggio(String testo, String hashtag, Utente autore);

}