package com.guadagno.twitter.modello;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MessaggioPrivato {

    private String mittente;
    private String destinatario;
    private String testo;
    private String data;

    // COSTRUTTORE 1: Quando scrivi un nuovo messaggio segreto
    public MessaggioPrivato(String mittente, String destinatario, String testo) {
        this.mittente = mittente;
        this.destinatario = destinatario;
        this.testo = testo;

        // Mettiamo l'orologio sul bigliettino
        DateTimeFormatter orologio = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        this.data = LocalDateTime.now().format(orologio);
    }

    // COSTRUTTORE 2: Quando l'Operaio ripesca il bigliettino dalla cassaforte
    public MessaggioPrivato(String mittente, String destinatario, String testo, String dataGiaSalvata) {
        this.mittente = mittente;
        this.destinatario = destinatario;
        this.testo = testo;
        this.data = dataGiaSalvata;
    }

    // --- I POTERI PER LEGGERE IL BIGLIETTINO ---
    public String getMittente() { return mittente; }
    public String getDestinatario() { return destinatario; }
    public String getTesto() { return testo; }
    public String getData() { return data; }
}