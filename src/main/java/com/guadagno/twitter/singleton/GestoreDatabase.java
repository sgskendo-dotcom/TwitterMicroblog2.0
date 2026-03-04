package com.guadagno.twitter.singleton;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import com.guadagno.twitter.modello.Messaggio;
import com.guadagno.twitter.modello.Utente;
import com.guadagno.twitter.modello.Commento;
import com.guadagno.twitter.modello.Notifica;
import com.guadagno.twitter.modello.MessaggioPrivato;

public class GestoreDatabase {

    private static GestoreDatabase instance;
    private static final String INDIRIZZO_DB = "jdbc:sqlite:twitter_definitivo.db";

    public String immagineAttesa = null;

    private GestoreDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            this.costruisciScaffali();
        } catch (Exception e) {
            System.out.println("Errore accensione motore: " + e.getMessage());
        }
    }

    public static GestoreDatabase getInstance() {
        if (instance == null) {
            instance = new GestoreDatabase();
        }
        return instance;
    }

    public Connection connetti() {
        try {
            return DriverManager.getConnection(INDIRIZZO_DB);
        } catch (Exception e) {
            return null;
        }
    }

    public void costruisciScaffali() {
        String sqlUtenti = "CREATE TABLE IF NOT EXISTS utenti (nickname TEXT PRIMARY KEY, password TEXT NOT NULL, email TEXT NOT NULL);";
        String sqlMessaggi = "CREATE TABLE IF NOT EXISTS messaggi (id INTEGER PRIMARY KEY AUTOINCREMENT, autore TEXT NOT NULL, testo TEXT NOT NULL, hashtag TEXT, data_pubblicazione TEXT NOT NULL);";
        String sqlFollowers = "CREATE TABLE IF NOT EXISTS followers (vip TEXT NOT NULL, fan TEXT NOT NULL);";
        String sqlLikes = "CREATE TABLE IF NOT EXISTS likes (id_messaggio INTEGER, utente TEXT);";
        String sqlCommenti = "CREATE TABLE IF NOT EXISTS commenti (id INTEGER PRIMARY KEY AUTOINCREMENT, id_messaggio INTEGER, autore TEXT, testo TEXT, data_pubblicazione TEXT);";
        String sqlLikesCommenti = "CREATE TABLE IF NOT EXISTS likes_commenti (id_commento INTEGER, utente TEXT);";
        String sqlNotifiche = "CREATE TABLE IF NOT EXISTS notifiche (id INTEGER PRIMARY KEY AUTOINCREMENT, destinatario TEXT, messaggio TEXT, data TEXT, letta INTEGER);";
        String sqlSalvati = "CREATE TABLE IF NOT EXISTS salvati (id_messaggio INTEGER, utente TEXT);";
        String sqlChat = "CREATE TABLE IF NOT EXISTS chat_privata (id INTEGER PRIMARY KEY AUTOINCREMENT, mittente TEXT, destinatario TEXT, testo TEXT, data TEXT);";

        try (Connection cavo = this.connetti(); Statement attrezzo = cavo.createStatement()) {
            attrezzo.execute(sqlUtenti);
            attrezzo.execute(sqlMessaggi);
            attrezzo.execute(sqlFollowers);
            attrezzo.execute(sqlLikes);
            attrezzo.execute(sqlCommenti);
            attrezzo.execute(sqlLikesCommenti);
            attrezzo.execute(sqlNotifiche);
            attrezzo.execute(sqlSalvati);
            attrezzo.execute(sqlChat);

            try { attrezzo.execute("ALTER TABLE messaggi ADD COLUMN immagine TEXT;"); } catch (Exception ignorato) {}
            try { attrezzo.execute("ALTER TABLE utenti ADD COLUMN avatar TEXT DEFAULT 'DEFAULT';"); } catch (Exception ignorato) {}

        } catch (Exception e) { }
    }

    public boolean registraUtente(String nickname, String password, String email) {
        String comandoSQL = "INSERT INTO utenti(nickname, password, email, avatar) VALUES(?, ?, ?, 'DEFAULT')";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nickname); attrezzo.setString(2, password); attrezzo.setString(3, email);
            attrezzo.executeUpdate(); return true;
        } catch (Exception e) { return false; }
    }

    public Utente faiLogin(String nickname, String password) {
        String comandoSQL = "SELECT * FROM utenti WHERE nickname = ? AND password = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nickname); attrezzo.setString(2, password);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            if (risultati.next()) return new Utente(nickname, password, risultati.getString("email"), risultati.getString("avatar"));
        } catch (Exception e) { }
        return null;
    }

    public Utente cercaUtenteNelDatabase(String nickname) {
        String comandoSQL = "SELECT * FROM utenti WHERE LOWER(nickname) = LOWER(?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nickname);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            if (risultati.next()) return new Utente(risultati.getString("nickname"), risultati.getString("password"), risultati.getString("email"), risultati.getString("avatar"));
        } catch (Exception e) { }
        return null;
    }

    public void salvaFollow(String nomeVip, String nomeFan) {
        if (sonoGiaAmici(nomeVip, nomeFan)) return;
        String comandoSQL = "INSERT INTO followers(vip, fan) VALUES(?, ?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nomeVip); attrezzo.setString(2, nomeFan); attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public void rimuoviFollow(String nomeVip, String nomeFan) {
        String comandoSQL = "DELETE FROM followers WHERE vip = ? AND fan = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nomeVip); attrezzo.setString(2, nomeFan); attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    private boolean sonoGiaAmici(String vip, String fan) {
        String comandoSQL = "SELECT * FROM followers WHERE vip = ? AND fan = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, vip); attrezzo.setString(2, fan);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            return risultati.next();
        } catch (Exception e) { return false; }
    }

    public List<String> caricaNomiFollowersDi(String nomeVip) {
        List<String> nomiFans = new ArrayList<>();
        String comandoSQL = "SELECT fan FROM followers WHERE LOWER(vip) = LOWER(?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nomeVip);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            while (risultati.next()) nomiFans.add(risultati.getString("fan"));
        } catch (Exception e) { }
        return nomiFans;
    }

    public void salvaMessaggio(Messaggio tweet) {
        String fotoDaSalvare = this.immagineAttesa;
        this.immagineAttesa = null;

        String comandoSQL = "INSERT INTO messaggi(autore, testo, hashtag, data_pubblicazione, immagine) VALUES(?, ?, ?, ?, ?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL, Statement.RETURN_GENERATED_KEYS)) {
            attrezzo.setString(1, tweet.getAutore().getNickname());
            attrezzo.setString(2, tweet.getTesto());
            attrezzo.setString(3, tweet.getHashtag());
            attrezzo.setString(4, tweet.getDataPubblicazione());
            attrezzo.setString(5, fotoDaSalvare);
            attrezzo.executeUpdate();

            java.sql.ResultSet chiavi = attrezzo.getGeneratedKeys();
            if(chiavi.next()) tweet.setId(chiavi.getInt(1));
        } catch (Exception e) { }
    }

    public List<Messaggio> caricaTuttiIMessaggi() {
        List<Messaggio> lista = new ArrayList<>();
        String comandoSQL = "SELECT * FROM messaggi ORDER BY id DESC";
        try (Connection cavo = this.connetti(); Statement attrezzo = cavo.createStatement(); java.sql.ResultSet risultati = attrezzo.executeQuery(comandoSQL)) {
            while (risultati.next()) {
                Utente autoreVero = cercaUtenteNelDatabase(risultati.getString("autore"));
                if (autoreVero == null) autoreVero = new Utente(risultati.getString("autore"), "", "");
                String imgSalvata = risultati.getString("immagine");
                Messaggio msg = new Messaggio(risultati.getInt("id"), autoreVero, risultati.getString("testo"), risultati.getString("hashtag"), risultati.getString("data_pubblicazione"), imgSalvata);
                lista.add(msg);
            }
        } catch (Exception e) { }
        return lista;
    }

    public List<Messaggio> cercaMessaggiPerHashtag(String hashtag) {
        List<Messaggio> lista = new ArrayList<>();
        String comandoSQL = "SELECT * FROM messaggi WHERE LOWER(hashtag) = LOWER(?) ORDER BY id DESC";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, hashtag);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            while (risultati.next()) {
                Utente autoreVero = cercaUtenteNelDatabase(risultati.getString("autore"));
                if (autoreVero == null) autoreVero = new Utente(risultati.getString("autore"), "", "");
                String imgSalvata = risultati.getString("immagine");
                Messaggio msg = new Messaggio(risultati.getInt("id"), autoreVero, risultati.getString("testo"), risultati.getString("hashtag"), risultati.getString("data_pubblicazione"), imgSalvata);
                lista.add(msg);
            }
        } catch (Exception e) { }
        return lista;
    }

    public void aggiungiLike(int idMessaggio, String nickname) {
        String comandoSQL = "INSERT INTO likes(id_messaggio, utente) VALUES(?, ?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idMessaggio); attrezzo.setString(2, nickname); attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public void rimuoviLike(int idMessaggio, String nickname) {
        String comandoSQL = "DELETE FROM likes WHERE id_messaggio = ? AND utente = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idMessaggio); attrezzo.setString(2, nickname); attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public boolean haMessoLike(int idMessaggio, String nickname) {
        String comandoSQL = "SELECT * FROM likes WHERE id_messaggio = ? AND utente = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idMessaggio); attrezzo.setString(2, nickname);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            return risultati.next();
        } catch (Exception e) { return false; }
    }

    public int contaLike(int idMessaggio) {
        String comandoSQL = "SELECT COUNT(*) AS totali FROM likes WHERE id_messaggio = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idMessaggio);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            if(risultati.next()) return risultati.getInt("totali");
        } catch (Exception e) { }
        return 0;
    }

    public void salvaCommento(int idMessaggio, Commento commento) {
        String comandoSQL = "INSERT INTO commenti(id_messaggio, autore, testo, data_pubblicazione) VALUES(?, ?, ?, ?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL, Statement.RETURN_GENERATED_KEYS)) {
            attrezzo.setInt(1, idMessaggio);
            attrezzo.setString(2, commento.getAutore().getNickname());
            attrezzo.setString(3, commento.getTesto());
            attrezzo.setString(4, commento.getDataPubblicazione());
            attrezzo.executeUpdate();
            java.sql.ResultSet chiavi = attrezzo.getGeneratedKeys();
            if(chiavi.next()) commento.setId(chiavi.getInt(1));
        } catch (Exception e) { }
    }

    public List<Commento> caricaCommentiDiUnMessaggio(int idMessaggio) {
        List<Commento> listaCommenti = new ArrayList<>();
        String comandoSQL = "SELECT * FROM commenti WHERE id_messaggio = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idMessaggio);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            while (risultati.next()) {
                Utente autoreVero = cercaUtenteNelDatabase(risultati.getString("autore"));
                if (autoreVero == null) autoreVero = new Utente(risultati.getString("autore"), "", "");
                Commento c = new Commento(risultati.getInt("id"), autoreVero, risultati.getString("testo"), risultati.getString("data_pubblicazione"));
                listaCommenti.add(c);
            }
        } catch (Exception e) { }
        return listaCommenti;
    }

    public void aggiungiLikeCommento(int idCommento, String nickname) {
        String comandoSQL = "INSERT INTO likes_commenti(id_commento, utente) VALUES(?, ?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idCommento); attrezzo.setString(2, nickname); attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public void rimuoviLikeCommento(int idCommento, String nickname) {
        String comandoSQL = "DELETE FROM likes_commenti WHERE id_commento = ? AND utente = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idCommento); attrezzo.setString(2, nickname); attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public boolean haMessoLikeCommento(int idCommento, String nickname) {
        String comandoSQL = "SELECT * FROM likes_commenti WHERE id_commento = ? AND utente = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idCommento); attrezzo.setString(2, nickname);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            return risultati.next();
        } catch (Exception e) { return false; }
    }

    public int contaLikeCommento(int idCommento) {
        String comandoSQL = "SELECT COUNT(*) AS totali FROM likes_commenti WHERE id_commento = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idCommento);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            if(risultati.next()) return risultati.getInt("totali");
        } catch (Exception e) { }
        return 0;
    }

    public void salvaTwit(int idMessaggio, String nickname) {
        String comandoSQL = "INSERT INTO salvati(id_messaggio, utente) VALUES(?, ?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idMessaggio); attrezzo.setString(2, nickname); attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public void rimuoviTwitSalvato(int idMessaggio, String nickname) {
        String comandoSQL = "DELETE FROM salvati WHERE id_messaggio = ? AND utente = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idMessaggio); attrezzo.setString(2, nickname); attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public boolean haSalvatoTwit(int idMessaggio, String nickname) {
        String comandoSQL = "SELECT * FROM salvati WHERE id_messaggio = ? AND utente = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setInt(1, idMessaggio); attrezzo.setString(2, nickname);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            return risultati.next();
        } catch (Exception e) { return false; }
    }

    public List<Messaggio> caricaMessaggiSalvatiDi(String nickname) {
        List<Messaggio> lista = new ArrayList<>();
        String comandoSQL = "SELECT m.* FROM messaggi m JOIN salvati s ON m.id = s.id_messaggio WHERE LOWER(s.utente) = LOWER(?) ORDER BY m.id DESC";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nickname);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            while (risultati.next()) {
                Utente autoreVero = cercaUtenteNelDatabase(risultati.getString("autore"));
                if (autoreVero == null) autoreVero = new Utente(risultati.getString("autore"), "", "");
                String imgSalvata = risultati.getString("immagine");
                Messaggio msg = new Messaggio(risultati.getInt("id"), autoreVero, risultati.getString("testo"), risultati.getString("hashtag"), risultati.getString("data_pubblicazione"), imgSalvata);
                lista.add(msg);
            }
        } catch (Exception e) { }
        return lista;
    }

    public void salvaNotifica(Notifica n) {
        String comandoSQL = "INSERT INTO notifiche(destinatario, messaggio, data, letta) VALUES(?, ?, ?, ?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, n.getDestinatario()); attrezzo.setString(2, n.getMessaggio());
            attrezzo.setString(3, n.getData()); attrezzo.setInt(4, n.isDaLeggere() ? 0 : 1);
            attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public List<Notifica> caricaNotificheDi(String nickname) {
        List<Notifica> lista = new ArrayList<>();
        String comandoSQL = "SELECT * FROM notifiche WHERE LOWER(destinatario) = LOWER(?) ORDER BY id DESC";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nickname);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            while (risultati.next()) {
                lista.add(new Notifica(risultati.getInt("id"), risultati.getString("destinatario"), risultati.getString("messaggio"), risultati.getString("data"), risultati.getInt("letta") == 0));
            }
        } catch (Exception e) { }
        return lista;
    }

    public void segnaNotificheComeLette(String nickname) {
        String comandoSQL = "UPDATE notifiche SET letta = 1 WHERE LOWER(destinatario) = LOWER(?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nickname); attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public int contaNotificheDaLeggere(String nickname) {
        String comandoSQL = "SELECT COUNT(*) AS non_lette FROM notifiche WHERE LOWER(destinatario) = LOWER(?) AND letta = 0";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nickname);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            if(risultati.next()) return risultati.getInt("non_lette");
        } catch (Exception e) { }
        return 0;
    }

    public int contaSeguiti(String nomeFan) {
        String comandoSQL = "SELECT COUNT(*) AS totali FROM followers WHERE LOWER(fan) = LOWER(?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nomeFan);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            if(risultati.next()) return risultati.getInt("totali");
        } catch (Exception e) { }
        return 0;
    }

    public int contaTweetDi(String autore) {
        String comandoSQL = "SELECT COUNT(*) AS totali FROM messaggi WHERE LOWER(autore) = LOWER(?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, autore);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            if(risultati.next()) return risultati.getInt("totali");
        } catch (Exception e) { }
        return 0;
    }

    public boolean emailGiaEsiste(String emailDaControllare) {
        String comandoSQL = "SELECT * FROM utenti WHERE LOWER(email) = LOWER(?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, emailDaControllare);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            return risultati.next();
        } catch (Exception e) { return false; }
    }

    public void aggiornaEmail(String nickname, String nuovaEmail) {
        String comandoSQL = "UPDATE utenti SET email = ? WHERE nickname = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nuovaEmail);
            attrezzo.setString(2, nickname);
            attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public void aggiornaPassword(String nickname, String nuovaPassword) {
        String comandoSQL = "UPDATE utenti SET password = ? WHERE nickname = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nuovaPassword);
            attrezzo.setString(2, nickname);
            attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public void aggiornaNickname(String vecchioNome, String nuovoNome) {
        try (Connection cavo = this.connetti()) {
            cavo.createStatement().executeUpdate("UPDATE utenti SET nickname = '" + nuovoNome + "' WHERE nickname = '" + vecchioNome + "'");
            cavo.createStatement().executeUpdate("UPDATE messaggi SET autore = '" + nuovoNome + "' WHERE autore = '" + vecchioNome + "'");
            cavo.createStatement().executeUpdate("UPDATE followers SET vip = '" + nuovoNome + "' WHERE vip = '" + vecchioNome + "'");
            cavo.createStatement().executeUpdate("UPDATE followers SET fan = '" + nuovoNome + "' WHERE fan = '" + vecchioNome + "'");
            cavo.createStatement().executeUpdate("UPDATE likes SET utente = '" + nuovoNome + "' WHERE utente = '" + vecchioNome + "'");
            cavo.createStatement().executeUpdate("UPDATE commenti SET autore = '" + nuovoNome + "' WHERE autore = '" + vecchioNome + "'");
            cavo.createStatement().executeUpdate("UPDATE likes_commenti SET utente = '" + nuovoNome + "' WHERE utente = '" + vecchioNome + "'");
            cavo.createStatement().executeUpdate("UPDATE notifiche SET destinatario = '" + nuovoNome + "' WHERE destinatario = '" + vecchioNome + "'");
            cavo.createStatement().executeUpdate("UPDATE salvati SET utente = '" + nuovoNome + "' WHERE utente = '" + vecchioNome + "'");
            cavo.createStatement().executeUpdate("UPDATE chat_privata SET mittente = '" + nuovoNome + "' WHERE mittente = '" + vecchioNome + "'");
            cavo.createStatement().executeUpdate("UPDATE chat_privata SET destinatario = '" + nuovoNome + "' WHERE destinatario = '" + vecchioNome + "'");
        } catch (Exception e) { }
    }

    public void aggiornaAvatar(String nickname, String nuovoAvatarPath) {
        String comandoSQL = "UPDATE utenti SET avatar = ? WHERE nickname = ?";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nuovoAvatarPath);
            attrezzo.setString(2, nickname);
            attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public void salvaMessaggioPrivato(MessaggioPrivato msg) {
        String comandoSQL = "INSERT INTO chat_privata(mittente, destinatario, testo, data) VALUES(?, ?, ?, ?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, msg.getMittente());
            attrezzo.setString(2, msg.getDestinatario());
            attrezzo.setString(3, msg.getTesto());
            attrezzo.setString(4, msg.getData());
            attrezzo.executeUpdate();
        } catch (Exception e) { }
    }

    public List<MessaggioPrivato> caricaChatTra(String utente1, String utente2) {
        List<MessaggioPrivato> cronologia = new ArrayList<>();
        String comandoSQL = "SELECT * FROM chat_privata WHERE (LOWER(mittente) = LOWER(?) AND LOWER(destinatario) = LOWER(?)) OR (LOWER(mittente) = LOWER(?) AND LOWER(destinatario) = LOWER(?)) ORDER BY id ASC";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, utente1);
            attrezzo.setString(2, utente2);
            attrezzo.setString(3, utente2);
            attrezzo.setString(4, utente1);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            while (risultati.next()) {
                cronologia.add(new MessaggioPrivato(
                        risultati.getString("mittente"),
                        risultati.getString("destinatario"),
                        risultati.getString("testo"),
                        risultati.getString("data")
                ));
            }
        } catch (Exception e) { }
        return cronologia;
    }

    public List<Messaggio> caricaTrendsDelMomento() {
        List<Messaggio> classifica = new ArrayList<>();
        String comandoSQL = "SELECT m.*, COUNT(l.utente) as numero_like FROM messaggi m LEFT JOIN likes l ON m.id = l.id_messaggio GROUP BY m.id ORDER BY numero_like DESC LIMIT 5";
        try (Connection cavo = this.connetti(); Statement attrezzo = cavo.createStatement(); java.sql.ResultSet risultati = attrezzo.executeQuery(comandoSQL)) {
            while (risultati.next()) {
                Utente autoreVero = cercaUtenteNelDatabase(risultati.getString("autore"));
                if (autoreVero == null) autoreVero = new Utente(risultati.getString("autore"), "", "");
                String imgSalvata = risultati.getString("immagine");
                // ECCO LA CORREZIONE DEL LAPSUS!
                Messaggio msg = new Messaggio(risultati.getInt("id"), autoreVero, risultati.getString("testo"), risultati.getString("hashtag"), risultati.getString("data_pubblicazione"), imgSalvata);
                classifica.add(msg);
            }
        } catch (Exception e) { }
        return classifica;
    }

    public void eliminaMessaggio(int idMessaggio) {
        try (Connection cavo = this.connetti()) {
            cavo.createStatement().executeUpdate("DELETE FROM messaggi WHERE id = " + idMessaggio);
            cavo.createStatement().executeUpdate("DELETE FROM likes WHERE id_messaggio = " + idMessaggio);
            cavo.createStatement().executeUpdate("DELETE FROM salvati WHERE id_messaggio = " + idMessaggio);
            cavo.createStatement().executeUpdate("DELETE FROM commenti WHERE id_messaggio = " + idMessaggio);
        } catch (Exception e) { }
    }

    public List<Utente> caricaUtentiConMessaggi(String mioNickname) {
        List<Utente> rubrica = new ArrayList<>();
        String comandoSQL = "SELECT DISTINCT mittente AS nome FROM chat_privata WHERE LOWER(destinatario) = LOWER(?) " +
                "UNION " +
                "SELECT DISTINCT destinatario AS nome FROM chat_privata WHERE LOWER(mittente) = LOWER(?)";
        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, mioNickname);
            attrezzo.setString(2, mioNickname);
            java.sql.ResultSet risultati = attrezzo.executeQuery();
            while (risultati.next()) {
                String nomeAmico = risultati.getString("nome");
                Utente u = cercaUtenteNelDatabase(nomeAmico);
                if (u != null && !u.getNickname().equalsIgnoreCase(mioNickname)) {
                    rubrica.add(u);
                }
            }
        } catch (Exception e) { }
        return rubrica;
    }

    // IL NUOVO MOTORE CALAMITA PER LA RICERCA AMICI (PUNTO 2) 🧲
    public List<Utente> cercaUtentiSimili(String nicknameParziale) {
        List<Utente> utentiTrovati = new ArrayList<>();
        // Usa la magia "LIKE" con il jolly "%" per trovare tutti quelli che iniziano con quel nome
        String comandoSQL = "SELECT * FROM utenti WHERE LOWER(nickname) LIKE LOWER(?) ORDER BY " +
                "CASE WHEN LOWER(nickname) = LOWER(?) THEN 1 ELSE 2 END, nickname ASC";

        try (Connection cavo = this.connetti(); java.sql.PreparedStatement attrezzo = cavo.prepareStatement(comandoSQL)) {
            attrezzo.setString(1, nicknameParziale + "%"); // Il jolly che attira tutti
            attrezzo.setString(2, nicknameParziale); // Serve per mettere l'originale in cima

            java.sql.ResultSet risultati = attrezzo.executeQuery();
            while (risultati.next()) {
                utentiTrovati.add(new Utente(
                        risultati.getString("nickname"),
                        risultati.getString("password"),
                        risultati.getString("email"),
                        risultati.getString("avatar")
                ));
            }
        } catch (Exception e) {
            System.out.println("Errore Calamita: " + e.getMessage());
        }
        return utentiTrovati;
    }
}