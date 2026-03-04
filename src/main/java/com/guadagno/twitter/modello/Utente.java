package com.guadagno.twitter.modello;

import com.guadagno.twitter.singleton.GestoreDatabase;
import java.util.ArrayList;
import java.util.List;

public class Utente extends com.guadagno.twitter.observer.Observable implements com.guadagno.twitter.observer.Observer {

    private String nickname;
    private String password;
    private String email;
    private String avatar;

    private Object grafica;

    public Utente(String nickname, String password, String email) {
        this.nickname = nickname;
        this.password = password;
        this.email = email;
        this.avatar = "DEFAULT";
    }

    public Utente(String nickname, String password, String email, String avatar) {
        this.nickname = nickname;
        this.password = password;
        this.email = email;
        this.avatar = (avatar == null || avatar.isEmpty()) ? "DEFAULT" : avatar;
    }

    public String getNickname() { return nickname; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public void impostaGrafica(Object grafica) {
        this.grafica = grafica;
    }

    public List<Utente> getFollowers() {
        List<String> nomiFans = GestoreDatabase.getInstance().caricaNomiFollowersDi(this.nickname);
        List<Utente> fansVeri = new ArrayList<>();
        for(String nome : nomiFans) {
            fansVeri.add(new Utente(nome, "", ""));
        }
        return fansVeri;
    }

    public void segui(Utente vip) {
        GestoreDatabase.getInstance().salvaFollow(vip.getNickname(), this.nickname);
        Notifica nuovoAvviso = new Notifica(vip.getNickname(), this.nickname + ": ha iniziato a seguirti!");
        GestoreDatabase.getInstance().salvaNotifica(nuovoAvviso);
    }

    // ==========================================
    // ECCO LA MAGIA CHE MANCAVA! L'UNFOLLOW! ✂️
    // ==========================================
    public void smettiDiSeguire(Utente vip) {
        GestoreDatabase.getInstance().rimuoviFollow(vip.getNickname(), this.nickname);
    }

    public void attach(Utente fan) {}

    public void notificaFollowers() {
        for (Utente follower : getFollowers()) {
            follower.update(this);
        }
    }

    public void riceviMessaggio(Messaggio messaggioInArrivo) {
        String avviso = "Hai un nuovo messaggio da " + messaggioInArrivo.getAutore().getNickname() + "!";
        GestoreDatabase.getInstance().salvaNotifica(new Notifica(this.nickname, avviso));
    }

    public List<Notifica> getBachecaNotifiche() {
        return GestoreDatabase.getInstance().caricaNotificheDi(this.nickname);
    }

    @Override
    public void update(com.guadagno.twitter.observer.Observable vip) {
        Utente autore = (Utente) vip;
        String avviso = "Il VIP " + autore.getNickname() + " ha pubblicato un nuovo Tweet!";
        GestoreDatabase.getInstance().salvaNotifica(new Notifica(this.nickname, avviso));
    }
}