package com.guadagno.twitter.grafica;

import com.guadagno.twitter.controller.Twitter;
import com.guadagno.twitter.modello.Amministratore;
import com.guadagno.twitter.modello.Messaggio;
import com.guadagno.twitter.modello.Utente;

public class FinestraAmministratore {

    // I pezzi della plancia di comando
    private javax.swing.JFrame finestraAdmin;
    private javax.swing.JTextArea schermoRisultati;
    private Amministratore ilBoss;

    /**
     * COSTRUTTORE JAVADOC: Crea l'interfaccia grafica per l'Amministratore.
     * Permette la ricerca dei messaggi per hashtag e l'eliminazione degli utenti.
     */
    public FinestraAmministratore() {
        // Chiamiamo il Boss (il "dietro le quinte" che avevamo già creato)
        this.ilBoss = new Amministratore();

        // 1. Il telaio della finestra
        this.finestraAdmin = new javax.swing.JFrame("Pannello di Controllo - BOSS");
        this.finestraAdmin.setSize(500, 400);

        // 2. Lo schermo grande al centro per leggere i risultati delle ricerche
        this.schermoRisultati = new javax.swing.JTextArea();
        this.schermoRisultati.setEditable(false);
        javax.swing.JScrollPane barra = new javax.swing.JScrollPane(this.schermoRisultati);
        this.finestraAdmin.add(barra, java.awt.BorderLayout.CENTER);

        // 3. Il pannello IN ALTO per cercare gli Hashtag
        javax.swing.JPanel pannelloSu = new javax.swing.JPanel();
        javax.swing.JTextField campoHashtag = new javax.swing.JTextField(10);
        javax.swing.JButton bottoneCerca = new javax.swing.JButton("Cerca Hashtag");
        pannelloSu.add(new javax.swing.JLabel("Cerca # :"));
        pannelloSu.add(campoHashtag);
        pannelloSu.add(bottoneCerca);
        this.finestraAdmin.add(pannelloSu, java.awt.BorderLayout.NORTH);

        // 4. Il pannello IN BASSO per eliminare gli utenti
        javax.swing.JPanel pannelloGiu = new javax.swing.JPanel();
        javax.swing.JTextField campoElimina = new javax.swing.JTextField(10);
        javax.swing.JButton bottoneElimina = new javax.swing.JButton("ELIMINA Utente");
        pannelloGiu.add(new javax.swing.JLabel("Nome Utente:"));
        pannelloGiu.add(campoElimina);
        pannelloGiu.add(bottoneElimina);
        this.finestraAdmin.add(pannelloGiu, java.awt.BorderLayout.SOUTH);

        // --- I FILI ELETTRICI DEI BOTTONI ---

        // Cavo del bottone "Cerca"
        bottoneCerca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String parolina = campoHashtag.getText();
                // Il Cervello Centrale ci dà lo zainetto con i messaggi trovati
                java.util.List<Messaggio> trovati = Twitter.getIstanza().cercaPerHashtag(parolina);

                schermoRisultati.setText("--- Risultati per #" + parolina + " ---\n");
                for (Messaggio m : trovati) {
                    schermoRisultati.append(m.getAutore().getNickname() + " dice: " + m.getTesto() + "\n");
                }
            }
        });

        // Cavo del bottone "Elimina"
        bottoneElimina.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String nome = campoElimina.getText();
                // Il Cervello Centrale cerca lo sfortunato
                Utente sfortunato = Twitter.getIstanza().cercaUtente(nome);

                if (sfortunato != null) {
                    // Se lo trova, il Boss lo fa fuori!
                    ilBoss.eliminaUtente(sfortunato);
                    schermoRisultati.setText("Utente " + nome + " eliminato per sempre!\n");
                    campoElimina.setText("");
                } else {
                    schermoRisultati.setText("Errore: Utente " + nome + " non trovato.\n");
                }
            }
        });

        // 5. Accendiamo le luci!
        this.finestraAdmin.setVisible(true);
    }

}
