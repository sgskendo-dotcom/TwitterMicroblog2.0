package com.guadagno.twitter.strategy;

public interface StrategiaRicerca {
    // Usiamo "Object" così un detective restituisce l'Utente, l'altro la Lista dei Messaggi!
    Object eseguiRicerca(String parolaDaCercare);
}