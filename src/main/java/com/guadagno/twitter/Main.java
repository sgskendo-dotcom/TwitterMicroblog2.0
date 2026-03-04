package com.guadagno.twitter;

import com.guadagno.twitter.singleton.GestoreDatabase;
import com.guadagno.twitter.grafica.SchermataAccesso;

public class Main {

    // Questo è il VERO interruttore di accensione di tutto il programma!
    public static void main(String[] args) {

        // 1. PRIMA COSA IN ASSOLUTO: Svegliamo L'UNICO Operaio Singleton e costruiamo il Database!
        // Bussiamo allo sportellino con getInstance() per farci dare l'operaio giusto.
        GestoreDatabase.getInstance().costruisciScaffali();

        // 2. DOPO aver preparato il magazzino, apriamo la porta d'ingresso della grafica!
        new SchermataAccesso();

    }
}