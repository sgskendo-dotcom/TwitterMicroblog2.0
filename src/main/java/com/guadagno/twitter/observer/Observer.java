package com.guadagno.twitter.observer;

// Questa è l'Interfaccia in ALTO A DESTRA dello schema del prof.
// Rappresenta chi "ascolta" (Il Follower).
public interface Observer {

    // Il prof nello schema l'ha chiamato "update()".
    // Noi aggiungiamo l'argomento "vip" tra le parentesi, così quando il follower
    // riceve la notifica, sa esattamente QUALE utente ha appena pubblicato il Tweet!
    void update(Observable vip);

}