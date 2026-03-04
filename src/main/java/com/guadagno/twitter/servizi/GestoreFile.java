package com.guadagno.twitter.servizi;

import com.guadagno.twitter.modello.Messaggio;

public class GestoreFile {

    // L'Azione con cui l'Archivista salva un messaggio per sempre
    public static void salva(Messaggio bigliettino) {

        // Il "try" significa: "PROVA a fare questa cosa..."
        try {
            // 1. Prende il foglio di carta (il file "messaggi_twitter.txt").
            // La parolina 'true' significa: "Aggiungi alla fine, non cancellare i messaggi vecchi!"
            java.io.FileWriter foglio = new java.io.FileWriter("messaggi_twitter.txt", true);

            // 2. Prende la penna per scrivere
            java.io.PrintWriter penna = new java.io.PrintWriter(foglio);

            // 3. Scrive chi è l'autore, cosa ha detto e il suo hashtag
            penna.println(bigliettino.getAutore().getNickname() + " ha scritto: " + bigliettino.getTesto() + " #" + bigliettino.getHashtag());

            // 4. Rimette il tappo alla penna (importantissimo, altrimenti non salva!)
            penna.close();

        }
        // Il "catch" scatta se c'è un Errore (Gestione delle Eccezioni!).
        // Ad esempio, se il computer ha il disco pieno o il file è bloccato.
        catch (java.io.IOException errore) {
            System.out.println("🚨 Errore dell'Archivista: Non riesco a salvare sul file!");
        }
    }

}
