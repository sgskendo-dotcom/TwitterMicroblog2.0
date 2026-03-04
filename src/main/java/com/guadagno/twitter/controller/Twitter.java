package com.guadagno.twitter.controller;

import com.guadagno.twitter.modello.Messaggio;
import com.guadagno.twitter.modello.Utente;
import com.guadagno.twitter.singleton.GestoreDatabase;

import java.util.ArrayList;
import java.util.List;

public class Twitter implements com.guadagno.twitter.mediator.TwitterMediator {

    private static Twitter istanza;

    private List<Utente> iscritti = new ArrayList<>();
    private List<Messaggio> libroneMessaggi = new ArrayList<>();

    private Twitter() {
        // ========================================================
        // LA MAGIA DEL MATTINO: Il Direttore si fa portare i Tweet!
        // ========================================================
        this.libroneMessaggi = GestoreDatabase.getInstance().caricaTuttiIMessaggi();
    }

    public static Twitter getIstanza() {
        if (istanza == null) {
            istanza = new Twitter();
        }
        return istanza;
    }

    // ==========================================
    // CONNESSIONE AL DATABASE: REGISTRAZIONE
    // ==========================================
    public Utente registraUtente(String nickname, String password, String email) {
        nickname = nickname.trim();
        password = password.trim();
        email = email.trim();

        boolean successo = GestoreDatabase.getInstance().registraUtente(nickname, password, email);

        if (successo) {
            Utente nuovoIscritto = new Utente(nickname, password, email);
            iscritti.add(nuovoIscritto);
            return nuovoIscritto;
        }
        return null;
    }

    // ==========================================
    // CONNESSIONE AL DATABASE: ACCESSO (LOGIN)
    // ==========================================
    public Utente eseguiLogin(String nickname, String password) {
        nickname = nickname.trim();
        password = password.trim();

        Utente trovato = GestoreDatabase.getInstance().faiLogin(nickname, password);

        if (trovato != null) {
            if(!iscritti.contains(trovato)) {
                iscritti.add(trovato);
            }
            return trovato;
        }
        return null;
    }

    // ==========================================
    // I DETECTIVE CERCANO NEL DATABASE (STRATEGY)
    // ==========================================
    public Utente cercaUtente(String nickname) {
        return GestoreDatabase.getInstance().cercaUtenteNelDatabase(nickname.trim());
    }

    public List<Messaggio> cercaPerHashtag(String hashtag) {
        return GestoreDatabase.getInstance().cercaMessaggiPerHashtag(hashtag.trim());
    }

    // ==========================================
    // POTERE EXTRA: PERMETTE ALLA GRAFICA DI LEGGERE I VECCHI TWEET
    // ==========================================
    public List<Messaggio> getTuttiIMessaggi() {
        return this.libroneMessaggi;
    }

    // ==========================================
    // POTERE DEL VIGILE E SALVATAGGIO TWEET
    // ==========================================
    @Override
    public void smistaMessaggio(String testo, String hashtag, Utente autore) {
        Messaggio nuovoTweet = new Messaggio(autore, testo, hashtag);
        this.salvaNelLibrone(nuovoTweet);
        autore.notificaFollowers();
    }

    public void salvaNelLibrone(Messaggio tweet) {
        libroneMessaggi.add(tweet);

        // Passiamo all'Operaio l'intero "Pacco" (con l'orologio dentro!)
        GestoreDatabase.getInstance().salvaMessaggio(tweet);
    }

    // ==========================================
    // POTERI SPECIALI DELL'AMMINISTRATORE
    // ==========================================
    public void cancellaDalLibrone(Utente utenteDaCancellare) {
        iscritti.remove(utenteDaCancellare);
    }
}