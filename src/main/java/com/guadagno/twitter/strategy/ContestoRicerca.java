package com.guadagno.twitter.strategy;

// Questa è la scatola "Context" dello schema del prof.
// È il Capo della Polizia che decide quale investigatore mandare in missione.
public class ContestoRicerca {

    // -strategy: IStrategy (Il distintivo sulla scrivania del Capo)
    private StrategiaRicerca investigatoreScelto;

    // Metodo per assegnare il caso a un detective specifico
    public void impostaStrategia(StrategiaRicerca strategia) {
        this.investigatoreScelto = strategia;
    }

    // +some_method(): void (Il Capo urla: "Esegui le indagini!")
    public Object avviaRicerca(String parola) {
        return this.investigatoreScelto.eseguiRicerca(parola);
    }
}