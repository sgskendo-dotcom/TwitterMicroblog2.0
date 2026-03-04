package com.guadagno.twitter.observer;

import java.util.ArrayList;
import java.util.List;

// Questa è la scatola in ALTO A SINISTRA dello schema del prof.
// Rappresenta chi "viene seguito" (Il VIP).
public abstract class Observable {

    // La lista dei nostri Fan (i Follower)
    protected List<Observer> observers = new ArrayList<>();

    // Metodo "attach" dello schema: Aggiunge un follower
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    // Metodo "detach" dello schema: Rimuove un follower
    public void detach(Observer observer) {
        observers.remove(observer);
    }

    // Metodo "notify" dello schema: Il Megafono!
    public void notificaFollowers() {
        // Guarda il post-it giallo del prof: "for all o in observers { o.update(); }"
        // Stiamo facendo ESATTAMENTE QUELLO!
        for (Observer o : observers) {
            o.update(this); // Passiamo "this" (noi stessi) per dire: "Ehi, sono io che ti notifico!"
        }
    }
}