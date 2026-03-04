package com.guadagno.twitter.modello;

import com.guadagno.twitter.controller.Twitter;

public class Amministratore {
    private Twitter cervelloCentrale;
    private Utente profiloAdmin;

    public Amministratore() {
        this.cervelloCentrale = Twitter.getIstanza();

        // LA CORREZIONE: Ora diamo al Boss Nickname, un'Email finta e la sua Password!
        this.profiloAdmin = new Utente("AMMINISTRATORE", "admin@twitter.com", "supersegreta");
    }

    public void eliminaUtente(Utente sfortunato) {
        Messaggio avviso = new Messaggio(this.profiloAdmin, "ATTENZIONE: L'utente " + sfortunato.getNickname() + " è stato eliminato dal sistema.", "AvvisoDiSistema");

        for (Utente follower : sfortunato.getFollowers()) {
            follower.riceviMessaggio(avviso);
        }

        this.cervelloCentrale.cancellaDalLibrone(sfortunato);
    }
}