package com.guadagno.twitter.grafica;

import com.guadagno.twitter.controller.Twitter;
import com.guadagno.twitter.modello.Utente;

import javax.swing.*;
import java.awt.*;

public class SchermataAccesso {

    private JFrame finestraPrincipale;
    private JPanel contenitorePrincipale;
    private CardLayout gestoreSchede;

    // I nostri colori moderni (uguali alla Home)
    private Color bluPrimario = new Color(29, 155, 240);
    private Color sfondoApp = new Color(255, 255, 255);
    private Color sfondoSecondario = new Color(247, 249, 249);
    private Color testoPrincipale = new Color(15, 20, 25);
    private Color bordoGrigio = new Color(239, 243, 244);

    public SchermataAccesso() {
        this.finestraPrincipale = new JFrame("Benvenuto su Twitter");
        this.finestraPrincipale.setSize(1000, 700); // Stessa grandezza della Home!
        this.finestraPrincipale.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Font fontLogo = new Font("SansSerif", Font.BOLD, 36); // Più grande e d'impatto
        Font fontEtichette = new Font("SansSerif", Font.BOLD, 14);
        Font fontCampi = new Font("SansSerif", Font.PLAIN, 16);

        this.gestoreSchede = new CardLayout();
        this.contenitorePrincipale = new JPanel(this.gestoreSchede);
        this.contenitorePrincipale.setBackground(sfondoSecondario);

        // ==========================================
        // CARTA 1: LA SCHERMATA DI LOGIN ELEGANTE
        // ==========================================
        JPanel pannelloLogin = new JPanel(new GridBagLayout());
        pannelloLogin.setBackground(sfondoSecondario);

        JPanel scatolaLogin = new JPanel(new GridLayout(0, 1, 10, 10));
        scatolaLogin.setPreferredSize(new Dimension(350, 400));
        scatolaLogin.setBackground(sfondoApp);
        scatolaLogin.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bordoGrigio, 1, true),
                BorderFactory.createEmptyBorder(30, 30, 30, 30) // Margine interno bello largo
        ));

        JLabel logoLogin = new JLabel("Twitter", SwingConstants.CENTER);
        logoLogin.setFont(fontLogo);
        logoLogin.setForeground(bluPrimario);

        JLabel labelEmail = new JLabel("Email");
        labelEmail.setFont(fontEtichette);
        labelEmail.setForeground(testoPrincipale);
        JTextField campoEmailLogin = new JTextField();
        campoEmailLogin.setFont(fontCampi);

        JLabel labelPass = new JLabel("Password");
        labelPass.setFont(fontEtichette);
        labelPass.setForeground(testoPrincipale);
        JPasswordField campoPassLogin = new JPasswordField();
        campoPassLogin.setFont(fontCampi);

        JButton bottoneLogin = creaBottonePrimario("Accedi");
        JButton bottoneVaiARegistrati = creaBottoneLink("Non hai un account? Registrati");

        scatolaLogin.add(logoLogin);
        scatolaLogin.add(new JLabel("")); // Spazio vuoto
        scatolaLogin.add(labelEmail);
        scatolaLogin.add(campoEmailLogin);
        scatolaLogin.add(labelPass);
        scatolaLogin.add(campoPassLogin);
        scatolaLogin.add(new JLabel("")); // Spazio vuoto
        scatolaLogin.add(bottoneLogin);
        scatolaLogin.add(bottoneVaiARegistrati);

        pannelloLogin.add(scatolaLogin);

        // ==========================================
        // CARTA 2: LA SCHERMATA DI REGISTRAZIONE
        // ==========================================
        JPanel pannelloReg = new JPanel(new GridBagLayout());
        pannelloReg.setBackground(sfondoSecondario);

        JPanel scatolaReg = new JPanel(new GridLayout(0, 1, 5, 5));
        scatolaReg.setPreferredSize(new Dimension(350, 550));
        scatolaReg.setBackground(sfondoApp);
        scatolaReg.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bordoGrigio, 1, true),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));

        JLabel logoReg = new JLabel("Crea Account", SwingConstants.CENTER);
        logoReg.setFont(new Font("SansSerif", Font.BOLD, 28));
        logoReg.setForeground(testoPrincipale);

        JLabel labelNickReg = new JLabel("Nickname");
        labelNickReg.setFont(fontEtichette);
        JTextField campoNickReg = new JTextField();
        campoNickReg.setFont(fontCampi);

        JLabel labelEmailReg = new JLabel("Email");
        labelEmailReg.setFont(fontEtichette);
        JTextField campoEmailReg = new JTextField();
        campoEmailReg.setFont(fontCampi);

        JLabel labelPassReg = new JLabel("Password");
        labelPassReg.setFont(fontEtichette);
        JPasswordField campoPassReg = new JPasswordField();
        campoPassReg.setFont(fontCampi);

        JLabel labelPassConf = new JLabel("Ripeti Password");
        labelPassConf.setFont(fontEtichette);
        JPasswordField campoPassConferma = new JPasswordField();
        campoPassConferma.setFont(fontCampi);

        JButton bottoneRegistrati = creaBottonePrimario("Registrati");
        JButton bottoneVaiALogin = creaBottoneLink("Hai già un account? Accedi");

        scatolaReg.add(logoReg);
        scatolaReg.add(labelNickReg);
        scatolaReg.add(campoNickReg);
        scatolaReg.add(labelEmailReg);
        scatolaReg.add(campoEmailReg);
        scatolaReg.add(labelPassReg);
        scatolaReg.add(campoPassReg);
        scatolaReg.add(labelPassConf);
        scatolaReg.add(campoPassConferma);
        scatolaReg.add(new JLabel(""));
        scatolaReg.add(bottoneRegistrati);
        scatolaReg.add(bottoneVaiALogin);

        pannelloReg.add(scatolaReg);

        this.contenitorePrincipale.add(pannelloLogin, "SchermataLogin");
        this.contenitorePrincipale.add(pannelloReg, "SchermataRegistrazione");

        this.finestraPrincipale.add(this.contenitorePrincipale);

        // ==========================================
        // I FILI ELETTRICI (Nessuna modifica logica qui!)
        // ==========================================
        bottoneVaiARegistrati.addActionListener(e -> gestoreSchede.show(contenitorePrincipale, "SchermataRegistrazione"));
        bottoneVaiALogin.addActionListener(e -> gestoreSchede.show(contenitorePrincipale, "SchermataLogin"));

        bottoneRegistrati.addActionListener(e -> {
            String nick = campoNickReg.getText();
            String email = campoEmailReg.getText();
            String pass1 = new String(campoPassReg.getPassword());
            String pass2 = new String(campoPassConferma.getPassword());

            if (!pass1.equals(pass2)) {
                JOptionPane.showMessageDialog(finestraPrincipale, "Errore: Le due password non corrispondono!");
                return;
            }
            if (!nick.isEmpty() && !email.isEmpty() && !pass1.isEmpty()) {
                Utente nuovo = Twitter.getIstanza().registraUtente(nick, email, pass1);
                if (nuovo != null) {
                    JOptionPane.showMessageDialog(finestraPrincipale, "Registrazione completata! Ora effettua l'accesso.");
                    campoNickReg.setText(""); campoEmailReg.setText("");
                    campoPassReg.setText(""); campoPassConferma.setText("");
                    gestoreSchede.show(contenitorePrincipale, "SchermataLogin");
                } else {
                    JOptionPane.showMessageDialog(finestraPrincipale, "Errore: Email o Nickname già in uso!");
                }
            } else {
                JOptionPane.showMessageDialog(finestraPrincipale, "Compila tutti i campi!");
            }
        });

        bottoneLogin.addActionListener(e -> {
            String email = campoEmailLogin.getText();
            String pass = new String(campoPassLogin.getPassword());

            if (email.equals("admin@twitter.com") && pass.equals("admin")) {
                new FinestraAmministratore();
                finestraPrincipale.dispose();
                return;
            }

            Utente trovato = Twitter.getIstanza().eseguiLogin(email, pass);
            if (trovato != null) {
                new FinestraTwitter(trovato);
                finestraPrincipale.dispose();
            } else {
                JOptionPane.showMessageDialog(finestraPrincipale, "Errore: Email o Password sbagliati!");
            }
        });

        this.finestraPrincipale.setVisible(true);
    }

    // Macchinette per i bottoni in stile "Silicon Valley"
    private JButton creaBottonePrimario(String testo) {
        JButton b = new JButton(testo);
        b.setBackground(bluPrimario);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 16));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        b.setOpaque(true);
        b.setBorderPainted(false);

        return b;
    }

    private JButton creaBottoneLink(String testo) {
        JButton b = new JButton(testo);
        b.setForeground(bluPrimario);
        b.setFont(new Font("SansSerif", Font.PLAIN, 14));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        b.setOpaque(false);

        return b;
    }
}