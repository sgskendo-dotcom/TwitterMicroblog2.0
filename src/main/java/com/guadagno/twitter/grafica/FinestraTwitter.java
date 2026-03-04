package com.guadagno.twitter.grafica;

import com.guadagno.twitter.modello.*;
import com.guadagno.twitter.controller.Twitter;
import com.guadagno.twitter.singleton.GestoreDatabase;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Clipboard;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URI;
import java.util.List;

public class FinestraTwitter {

    private JFrame finestraPrincipale;
    private CardLayout mazziereCentro;
    private JPanel contenitoreCentro;
    private JPanel contenitoreDestra;

    private JPanel pannelloHomeMessaggi;
    private JPanel pannelloProfiloMessaggi;
    private JPanel pannelloSalvatiMessaggi;
    private JPanel pannelloVisitaProfilo;
    private JPanel pannelloEsploraRisultati;
    private JPanel pannelloInbox;
    private JPanel pannelloPaginaChat;
    private JPanel pannelloContenutoChat;
    private JLabel titoloChat;
    private String interlocutoreAttuale;

    private JPanel pannelloElencoNotifiche;
    private JLabel etichettaStatistiche;
    private JPanel testataProfilo;
    private Utente utenteAttuale;

    private JButton bottoneHome, bottoneEsplora, bottoneNotifiche, bottoneMessaggi;
    private JButton bottoneSalvati, bottoneTrovaAmici, bottoneProfilo, bottoneDiPiu, bottoneEsci;

    private boolean impSuoni = true;
    private boolean impNotificheFollower = true;
    private boolean impNotificheTweet = true;
    private boolean impNotificheCommenti = true;
    private boolean impSuoniMessaggi = true;
    private boolean impNotificheMessaggi = true;

    private Color bluPrimario = new Color(29, 155, 240);
    private Color sfondoApp = new Color(255, 255, 255);
    private Color sfondoSecondario = new Color(247, 249, 249);
    private Color grigioTesto = new Color(83, 100, 113);
    private Color bordoGrigio = new Color(235, 238, 240);
    private Color verdeBollaMio = new Color(220, 248, 198);

    private Font fontLogo = new Font("SansSerif", Font.BOLD, 28);
    private Font fontMenu = new Font("SansSerif", Font.BOLD, 20);
    private Font fontTesto = new Font("SansSerif", Font.PLAIN, 16);
    private Font fontPiccolo = new Font("SansSerif", Font.PLAIN, 14);

    public FinestraTwitter(Utente proprietario) {
        this.utenteAttuale = proprietario;
        this.utenteAttuale.impostaGrafica(this);

        this.finestraPrincipale = new JFrame("Twitter - " + this.utenteAttuale.getNickname());
        this.finestraPrincipale.setSize(1400, 850);
        this.finestraPrincipale.setLocationRelativeTo(null);
        this.finestraPrincipale.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.finestraPrincipale.getContentPane().setBackground(sfondoSecondario);
        this.finestraPrincipale.setLayout(new BorderLayout(0, 0));

        // ==========================================
        // MENU LATERALE: COMPATTO E ALLINEATO (STEP 2 e 3)
        // ==========================================
        JPanel contenitoreMenuEsterno = new JPanel(new BorderLayout());
        contenitoreMenuEsterno.setPreferredSize(new Dimension(280, 0));
        contenitoreMenuEsterno.setBackground(sfondoApp);
        contenitoreMenuEsterno.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, bordoGrigio));

        // GridLayout con gap verticale ridotto (2 pixel) per renderlo compatto
        JPanel pannelloMenuInterno = new JPanel(new GridLayout(10, 1, 0, 2));
        pannelloMenuInterno.setBackground(sfondoApp);

        JLabel logoTwitter = new JLabel("Twitter", SwingConstants.CENTER);
        logoTwitter.setFont(fontLogo);
        logoTwitter.setForeground(bluPrimario);
        try {
            logoTwitter.setIcon(new ImageIcon(new ImageIcon(new URI("https://upload.wikimedia.org/wikipedia/commons/thumb/6/6f/Logo_of_Twitter.svg/512px-Logo_of_Twitter.svg.png").toURL()).getImage().getScaledInstance(35, 35, Image.SCALE_SMOOTH)));
            logoTwitter.setIconTextGap(10);
        } catch (Exception ex) {}

        // Uso la nuova Fabbrica che accetta le Icone Disegnate su Misura!
        this.bottoneHome = creaBottoneMenu("Home", new IconaMenu("HOME", Color.BLACK));
        this.bottoneEsplora = creaBottoneMenu("Esplora", new IconaMenu("ESPLORA", Color.BLACK));
        this.bottoneNotifiche = creaBottoneMenu("Notifiche", new IconaMenu("NOTIFICHE", Color.BLACK));
        this.bottoneMessaggi = creaBottoneMenu("Messaggi", new IconaMenu("MESSAGGI", Color.BLACK));
        this.bottoneSalvati = creaBottoneMenu("Salvati", new IconaMenu("SALVATI", Color.BLACK));
        this.bottoneTrovaAmici = creaBottoneMenu("Trova Amici", new IconaMenu("RICERCA", Color.BLACK));

        // L'avatar è già un cerchio 28x28, quindi è perfettamente allineato!
        this.bottoneProfilo = creaBottoneMenu("Profilo", creaAvatar(utenteAttuale.getAvatar(), 28, 28));

        this.bottoneDiPiu = creaBottoneMenu("Impostazioni", new IconaMenu("IMPOSTAZIONI", Color.BLACK));
        this.bottoneEsci = creaBottoneLogout("Logout", new IconaMenu("LOGOUT", new Color(224, 36, 94)));

        pannelloMenuInterno.add(logoTwitter);
        pannelloMenuInterno.add(this.bottoneHome);
        pannelloMenuInterno.add(this.bottoneEsplora);
        pannelloMenuInterno.add(this.bottoneNotifiche);
        pannelloMenuInterno.add(this.bottoneMessaggi);
        pannelloMenuInterno.add(this.bottoneSalvati);
        pannelloMenuInterno.add(this.bottoneTrovaAmici);
        pannelloMenuInterno.add(this.bottoneProfilo);
        pannelloMenuInterno.add(this.bottoneDiPiu);
        pannelloMenuInterno.add(this.bottoneEsci);

        // Aggiungiamo il menu nella parte NORD (in alto) così non si "spalma"
        contenitoreMenuEsterno.add(pannelloMenuInterno, BorderLayout.NORTH);
        this.finestraPrincipale.add(contenitoreMenuEsterno, BorderLayout.WEST);

        this.mazziereCentro = new CardLayout();
        this.contenitoreCentro = new JPanel(mazziereCentro);
        this.contenitoreCentro.setBackground(sfondoApp);

        // --- CARTA: HOME ---
        JPanel pannelloHome = new JPanel(new BorderLayout());
        pannelloHome.setBackground(sfondoApp);
        JPanel zonaScrittura = new JPanel(new BorderLayout(5, 5));
        zonaScrittura.setBackground(sfondoApp);
        zonaScrittura.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, bordoGrigio), BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JPanel pannelloScritturaSuperiore = new JPanel(new BorderLayout(15, 0));
        pannelloScritturaSuperiore.setBackground(sfondoApp);
        JLabel facciaHome = new JLabel(creaAvatar(utenteAttuale.getAvatar(), 45, 45));
        facciaHome.setVerticalAlignment(SwingConstants.TOP);
        JTextArea casellaDiTesto = new JTextArea(3, 20);
        casellaDiTesto.setFont(fontTesto);
        casellaDiTesto.setLineWrap(true);
        casellaDiTesto.setWrapStyleWord(true);
        JScrollPane scrollScrittura = new JScrollPane(casellaDiTesto);
        scrollScrittura.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(sfondoApp), "Cosa c'è di nuovo?", 0, 0, fontTesto, grigioTesto));

        JPanel pannelloContenutoScrittura = new JPanel(new BorderLayout(0, 10));
        pannelloContenutoScrittura.setBackground(sfondoApp);
        pannelloContenutoScrittura.add(scrollScrittura, BorderLayout.CENTER);
        JLabel anteprimaFoto = new JLabel();
        anteprimaFoto.setVisible(false);
        pannelloContenutoScrittura.add(anteprimaFoto, BorderLayout.SOUTH);

        pannelloScritturaSuperiore.add(facciaHome, BorderLayout.WEST);
        pannelloScritturaSuperiore.add(pannelloContenutoScrittura, BorderLayout.CENTER);

        JPanel rigaSotto = new JPanel(new BorderLayout());
        rigaSotto.setBackground(sfondoApp);
        JPanel zonaAccessori = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        zonaAccessori.setBackground(sfondoApp);
        JButton bottoneFoto = new JButton("Immagine", new IconaMenu("IMMAGINE_MINI", bluPrimario, 20));
        bottoneFoto.setFont(fontPiccolo);
        bottoneFoto.setForeground(bluPrimario);
        bottoneFoto.setContentAreaFilled(false);
        bottoneFoto.setBorderPainted(false);
        bottoneFoto.setCursor(new Cursor(Cursor.HAND_CURSOR));

        bottoneFoto.addActionListener(e -> {
            FileDialog selettore = new FileDialog(finestraPrincipale, "Scegli una bella foto!", FileDialog.LOAD);
            selettore.setFile("*.jpg;*.png;*.jpeg"); selettore.setVisible(true);
            if (selettore.getFile() != null && selettore.getDirectory() != null) {
                File fotoOriginale = new File(selettore.getDirectory(), selettore.getFile());
                try {
                    File cartellaUpload = new File("immagini_twitter");
                    if(!cartellaUpload.exists()) cartellaUpload.mkdir();
                    File destinazione = new File(cartellaUpload, System.currentTimeMillis() + "_" + fotoOriginale.getName());
                    java.nio.file.Files.copy(fotoOriginale.toPath(), destinazione.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    GestoreDatabase.getInstance().immagineAttesa = destinazione.getAbsolutePath();
                    ImageIcon previewIcon = new ImageIcon(destinazione.getAbsolutePath());
                    Image imgPreview = previewIcon.getImage().getScaledInstance(200, 150, Image.SCALE_SMOOTH);
                    anteprimaFoto.setIcon(new ImageIcon(imgPreview));
                    anteprimaFoto.setVisible(true);
                    zonaScrittura.revalidate();
                } catch(Exception ex) {}
            }
        });

        JPopupMenu tendinaEmoji = new JPopupMenu();
        String[] faccine = {"😀", "😂", "😍", "😎", "🤔", "🔥", "❤️", "🚀", "🎉", "👍"};
        for (String faccina : faccine) {
            JMenuItem elemento = new JMenuItem(faccina);
            elemento.setFont(new Font("SansSerif", Font.PLAIN, 20));
            elemento.addActionListener(e -> casellaDiTesto.setText(casellaDiTesto.getText() + faccina));
            tendinaEmoji.add(elemento);
        }
        JButton bottoneEmoji = new JButton("Emoji", new IconaMenu("EMOJI_MINI", bluPrimario, 20));
        bottoneEmoji.setFont(fontPiccolo);
        bottoneEmoji.setForeground(bluPrimario);
        bottoneEmoji.setContentAreaFilled(false);
        bottoneEmoji.setBorderPainted(false);
        bottoneEmoji.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bottoneEmoji.addActionListener(e -> tendinaEmoji.show(bottoneEmoji, 0, bottoneEmoji.getHeight()));
        zonaAccessori.add(bottoneFoto); zonaAccessori.add(bottoneEmoji);

        JPanel zonaInvio = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        zonaInvio.setBackground(sfondoApp);
        JTextField casellaHashtag = new JTextField(7);
        casellaHashtag.setText("Generale");
        casellaHashtag.setBorder(BorderFactory.createCompoundBorder(new BordoCurvoPiccolo(), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        String[] modi = {"Sito Web", "SMS", "Messaggistica", "Email"};
        JComboBox<String> tendinaInvio = new JComboBox<>(modi);
        tendinaInvio.setBackground(sfondoApp);
        JButton bottoneInvia = creaBottonePrimario("Pubblica");

        bottoneInvia.addActionListener(e -> {
            String testo = casellaDiTesto.getText();
            String tag = casellaHashtag.getText().replace("#", "").trim();
            String mezzo = (String) tendinaInvio.getSelectedItem();
            if (!testo.isEmpty() || GestoreDatabase.getInstance().immagineAttesa != null) {
                try {
                    com.guadagno.twitter.mediator.CanaleColleague telefonoDaUsare = null;
                    if (mezzo.equals("Sito Web")) telefonoDaUsare = new com.guadagno.twitter.mediator.CanaleWeb(Twitter.getIstanza());
                    else if (mezzo.equals("SMS")) telefonoDaUsare = new com.guadagno.twitter.mediator.CanaleSMS(Twitter.getIstanza());
                    else if (mezzo.equals("Messaggistica")) telefonoDaUsare = new com.guadagno.twitter.mediator.CanaleMessaggistica(Twitter.getIstanza());
                    else if (mezzo.equals("Email")) telefonoDaUsare = new com.guadagno.twitter.mediator.CanaleEmail(Twitter.getIstanza());

                    if (telefonoDaUsare != null) telefonoDaUsare.invia(testo.isEmpty() ? " " : testo, tag, utenteAttuale);
                    casellaDiTesto.setText(""); anteprimaFoto.setIcon(null); anteprimaFoto.setVisible(false); zonaScrittura.revalidate();
                    caricaVecchiMessaggi(); aggiornaTestataMioProfilo(); aggiornaTrendsDestra();
                } catch (Exception allarme) { JOptionPane.showMessageDialog(finestraPrincipale, allarme.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE); }
            }
        });

        zonaInvio.add(new JLabel("♯"));
        zonaInvio.add(casellaHashtag);
        zonaInvio.add(tendinaInvio);
        zonaInvio.add(bottoneInvia);
        rigaSotto.add(zonaAccessori, BorderLayout.WEST);
        rigaSotto.add(zonaInvio, BorderLayout.EAST);
        zonaScrittura.add(pannelloScritturaSuperiore, BorderLayout.CENTER);
        zonaScrittura.add(rigaSotto, BorderLayout.SOUTH);

        this.pannelloHomeMessaggi = new JPanel();
        this.pannelloHomeMessaggi.setLayout(new BoxLayout(this.pannelloHomeMessaggi, BoxLayout.Y_AXIS));
        this.pannelloHomeMessaggi.setBackground(sfondoApp);
        JPanel scatolaRigidaHome = new JPanel(new BorderLayout());
        scatolaRigidaHome.setBackground(sfondoApp);
        scatolaRigidaHome.add(this.pannelloHomeMessaggi, BorderLayout.NORTH);
        JScrollPane scrollHome = new JScrollPane(scatolaRigidaHome);
        scrollHome.getVerticalScrollBar().setUnitIncrement(16);
        scrollHome.setBorder(BorderFactory.createEmptyBorder());
        pannelloHome.add(zonaScrittura, BorderLayout.NORTH);
        pannelloHome.add(scrollHome, BorderLayout.CENTER);

        // --- CARTA: ESPLORA ---
        JPanel pannelloEsplora = new JPanel(new BorderLayout());
        pannelloEsplora.setBackground(sfondoApp);
        JPanel testataEsplora = new JPanel(new BorderLayout(10, 0));
        testataEsplora.setBackground(sfondoApp);
        testataEsplora.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        JLabel titoloEsplora = new JLabel("Esplora Hashtag");
        titoloEsplora.setFont(fontLogo);
        JPanel zonaRicercaE = new JPanel(new BorderLayout(10, 0));
        zonaRicercaE.setBackground(sfondoApp);
        JLabel etichettaCancellettoE = new JLabel("♯ ");
        etichettaCancellettoE.setFont(fontLogo); etichettaCancellettoE.setForeground(Color.GRAY);
        JTextField campoCercaTagE = new JTextField();
        campoCercaTagE.setFont(fontTesto);
        campoCercaTagE.setBorder(BorderFactory.createCompoundBorder(new BordoCurvoPiccolo(), BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JButton bottoneCercaTagE = creaBottonePrimario("Cerca");

        bottoneCercaTagE.addActionListener(e -> {
            String tag = campoCercaTagE.getText().replace("#", "").trim();
            if (!tag.isEmpty()) {
                com.guadagno.twitter.strategy.ContestoRicerca capoPolizia = new com.guadagno.twitter.strategy.ContestoRicerca();
                capoPolizia.impostaStrategia(new com.guadagno.twitter.strategy.RicercaPerHashtag());
                java.util.List scatolaGrezza = (java.util.List) capoPolizia.avviaRicerca(tag);

                pannelloEsploraRisultati.removeAll();
                JLabel titoloTrovati = new JLabel("Risultati per #" + tag + ":");
                titoloTrovati.setFont(fontMenu);
                titoloTrovati.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
                pannelloEsploraRisultati.add(titoloTrovati);

                if (scatolaGrezza.isEmpty()) {
                    pannelloEsploraRisultati.add(new JLabel("Nessun messaggio trovato."));
                } else {
                    for (Object obj : scatolaGrezza) {
                        Messaggio m = (Messaggio) obj;
                        pannelloEsploraRisultati.add(creaPannelloTweet(m));
                        pannelloEsploraRisultati.add(Box.createRigidArea(new Dimension(0, 15)));
                    }
                }
                pannelloEsploraRisultati.revalidate();
                pannelloEsploraRisultati.repaint();
                campoCercaTagE.setText("");
            }
        });

        zonaRicercaE.add(etichettaCancellettoE, BorderLayout.WEST);
        zonaRicercaE.add(campoCercaTagE, BorderLayout.CENTER);
        zonaRicercaE.add(bottoneCercaTagE, BorderLayout.EAST);
        testataEsplora.add(titoloEsplora, BorderLayout.NORTH);
        testataEsplora.add(Box.createRigidArea(new Dimension(0, 15)), BorderLayout.CENTER);
        testataEsplora.add(zonaRicercaE, BorderLayout.SOUTH);

        this.pannelloEsploraRisultati = new JPanel();
        this.pannelloEsploraRisultati.setLayout(new BoxLayout(this.pannelloEsploraRisultati, BoxLayout.Y_AXIS));
        this.pannelloEsploraRisultati.setBackground(sfondoApp);
        JPanel scatolaRigidaEsplora = new JPanel(new BorderLayout());
        scatolaRigidaEsplora.setBackground(sfondoApp);
        scatolaRigidaEsplora.add(this.pannelloEsploraRisultati, BorderLayout.NORTH);
        JScrollPane scrollEsplora = new JScrollPane(scatolaRigidaEsplora);
        scrollEsplora.getVerticalScrollBar().setUnitIncrement(16);
        scrollEsplora.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        pannelloEsplora.add(testataEsplora, BorderLayout.NORTH);
        pannelloEsplora.add(scrollEsplora, BorderLayout.CENTER);

        // --- CARTA: NOTIFICHE ---
        JPanel pannelloNotifiche = new JPanel(new BorderLayout());
        pannelloNotifiche.setBackground(sfondoApp);
        JPanel testataNotifiche = new JPanel(new BorderLayout());
        testataNotifiche.setBackground(sfondoApp);
        testataNotifiche.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, bordoGrigio), BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        JLabel titoloNotifiche = new JLabel("Notifiche");
        titoloNotifiche.setFont(fontLogo);
        testataNotifiche.add(titoloNotifiche, BorderLayout.WEST);

        this.pannelloElencoNotifiche = new JPanel();
        this.pannelloElencoNotifiche.setLayout(new BoxLayout(this.pannelloElencoNotifiche, BoxLayout.Y_AXIS));
        this.pannelloElencoNotifiche.setBackground(sfondoApp);
        JPanel scatolaRigidaNotifiche = new JPanel(new BorderLayout());
        scatolaRigidaNotifiche.setBackground(sfondoApp);
        scatolaRigidaNotifiche.add(this.pannelloElencoNotifiche, BorderLayout.NORTH);
        JScrollPane scrollNotifiche = new JScrollPane(scatolaRigidaNotifiche);
        scrollNotifiche.getVerticalScrollBar().setUnitIncrement(16);
        scrollNotifiche.setBorder(BorderFactory.createEmptyBorder());
        pannelloNotifiche.add(testataNotifiche, BorderLayout.NORTH);
        pannelloNotifiche.add(scrollNotifiche, BorderLayout.CENTER);

        // --- CARTA: MESSAGGI (INBOX) ---
        this.pannelloInbox = new JPanel(new BorderLayout());
        this.pannelloInbox.setBackground(sfondoApp);

        // --- CARTA: SALVATI ---
        JPanel pannelloPaginaSalvati = new JPanel(new BorderLayout());
        pannelloPaginaSalvati.setBackground(sfondoApp);
        JLabel titoloSalvati = new JLabel("I Tuoi Tweet Salvati");
        titoloSalvati.setFont(fontLogo);
        titoloSalvati.setBorder(BorderFactory.createEmptyBorder(30, 30, 20, 30));
        pannelloPaginaSalvati.add(titoloSalvati, BorderLayout.NORTH);
        this.pannelloSalvatiMessaggi = new JPanel();
        this.pannelloSalvatiMessaggi.setLayout(new BoxLayout(this.pannelloSalvatiMessaggi, BoxLayout.Y_AXIS));
        this.pannelloSalvatiMessaggi.setBackground(sfondoApp);
        JPanel scatolaRigidaSalvati = new JPanel(new BorderLayout());
        scatolaRigidaSalvati.setBackground(sfondoApp);
        scatolaRigidaSalvati.add(this.pannelloSalvatiMessaggi, BorderLayout.NORTH);
        JScrollPane scrollSalvati = new JScrollPane(scatolaRigidaSalvati);
        scrollSalvati.getVerticalScrollBar().setUnitIncrement(16);
        scrollSalvati.setBorder(BorderFactory.createEmptyBorder());
        pannelloPaginaSalvati.add(scrollSalvati, BorderLayout.CENTER);

        // --- CARTA: PROFILO MIO ---
        JPanel pannelloProfilo = new JPanel(new BorderLayout());
        pannelloProfilo.setBackground(sfondoApp);

        this.testataProfilo = new JPanel(new BorderLayout(20, 0));
        this.testataProfilo.setBackground(sfondoApp);
        this.testataProfilo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, bordoGrigio), BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        this.pannelloProfiloMessaggi = new JPanel();
        this.pannelloProfiloMessaggi.setLayout(new BoxLayout(this.pannelloProfiloMessaggi, BoxLayout.Y_AXIS));
        this.pannelloProfiloMessaggi.setBackground(sfondoApp);

        JPanel contenutoProfiloIntero = new JPanel();
        contenutoProfiloIntero.setLayout(new BoxLayout(contenutoProfiloIntero, BoxLayout.Y_AXIS));
        contenutoProfiloIntero.setBackground(sfondoApp);
        contenutoProfiloIntero.add(this.testataProfilo);
        contenutoProfiloIntero.add(this.pannelloProfiloMessaggi);

        JPanel scatolaRigidaProfilo = new JPanel(new BorderLayout());
        scatolaRigidaProfilo.setBackground(sfondoApp);
        scatolaRigidaProfilo.add(contenutoProfiloIntero, BorderLayout.NORTH);

        JScrollPane scrollProfilo = new JScrollPane(scatolaRigidaProfilo);
        scrollProfilo.getVerticalScrollBar().setUnitIncrement(16);
        scrollProfilo.setBorder(BorderFactory.createEmptyBorder());

        pannelloProfilo.add(scrollProfilo, BorderLayout.CENTER);

        // --- CARTA: IMPOSTAZIONI ---
        JPanel pannelloImpostazioni = creaPannelloImpostazioni();

        // --- CARTA: VISITA PROFILO ---
        this.pannelloVisitaProfilo = new JPanel(new BorderLayout());
        this.pannelloVisitaProfilo.setBackground(sfondoApp);

        // --- CARTA: CHAT ---
        this.pannelloPaginaChat = new JPanel(new BorderLayout());
        this.pannelloPaginaChat.setBackground(sfondoApp);
        JPanel testataChat = new JPanel(new BorderLayout(10, 0));
        testataChat.setBackground(sfondoApp);
        testataChat.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, bordoGrigio), BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        JButton btnIndietroChat = creaBottoneSecondario("← Indietro");
        btnIndietroChat.addActionListener(e -> { aggiornaStanzaInbox(); mazziereCentro.show(contenitoreCentro, "PaginaInbox"); });
        this.titoloChat = new JLabel("Chat Privata");
        this.titoloChat.setFont(fontMenu);
        testataChat.add(btnIndietroChat, BorderLayout.WEST);
        testataChat.add(titoloChat, BorderLayout.CENTER);
        this.pannelloContenutoChat = new JPanel();
        this.pannelloContenutoChat.setLayout(new BoxLayout(this.pannelloContenutoChat, BoxLayout.Y_AXIS));
        this.pannelloContenutoChat.setBackground(sfondoSecondario);
        JPanel scatolaRigidaChat = new JPanel(new BorderLayout());
        scatolaRigidaChat.setBackground(sfondoSecondario);
        scatolaRigidaChat.add(this.pannelloContenutoChat, BorderLayout.NORTH);
        JScrollPane scrollChat = new JScrollPane(scatolaRigidaChat);
        scrollChat.getVerticalScrollBar().setUnitIncrement(16);
        scrollChat.setBorder(BorderFactory.createEmptyBorder());
        JPanel zonaScritturaChat = new JPanel(new BorderLayout(10, 0));
        zonaScritturaChat.setBackground(sfondoApp);
        zonaScritturaChat.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, bordoGrigio), BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        JTextField campoTestoChat = new JTextField();
        campoTestoChat.setFont(fontTesto);
        campoTestoChat.setBorder(BorderFactory.createCompoundBorder(new BordoCurvoPiccolo(), BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JButton btnInviaChat = creaBottonePrimario("Invia");

        btnInviaChat.addActionListener(e -> {
            String testo = campoTestoChat.getText().trim();
            if(!testo.isEmpty()){
                MessaggioPrivato mp = new MessaggioPrivato(utenteAttuale.getNickname(), interlocutoreAttuale, testo);
                GestoreDatabase.getInstance().salvaMessaggioPrivato(mp);
                GestoreDatabase.getInstance().salvaNotifica(new Notifica(interlocutoreAttuale, utenteAttuale.getNickname() + ": ti ha inviato un messaggio privato."));
                campoTestoChat.setText("");
                aggiornaMessaggiChat();
            }
        });
        campoTestoChat.addActionListener(e -> btnInviaChat.doClick());
        this.pannelloPaginaChat.add(testataChat, BorderLayout.NORTH);
        this.pannelloPaginaChat.add(scrollChat, BorderLayout.CENTER);
        this.pannelloPaginaChat.add(zonaScritturaChat, BorderLayout.SOUTH);

        // --- CARTA: TROVA AMICI 🔍 ---
        JPanel pannelloTrovaAmici = new JPanel(new BorderLayout());
        pannelloTrovaAmici.setBackground(sfondoApp);
        JPanel testataRicerca = new JPanel(new BorderLayout(10, 10));
        testataRicerca.setBackground(sfondoApp);
        testataRicerca.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        JLabel titoloRicerca = new JLabel("Trova Amici");
        titoloRicerca.setFont(fontLogo);
        JPanel rigaRicercaAmici = new JPanel(new BorderLayout(10, 0));
        rigaRicercaAmici.setBackground(sfondoApp);
        JLabel etichettaLente = new JLabel(new IconaMenu("RICERCA", Color.GRAY, 28)); // Lente disegnata!
        JTextField campoCercaAmici = new JTextField();
        campoCercaAmici.setFont(fontTesto);
        campoCercaAmici.setBorder(BorderFactory.createCompoundBorder(new BordoCurvoPiccolo(), BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JButton btnEseguiRicerca = creaBottonePrimario("Cerca");
        rigaRicercaAmici.add(etichettaLente, BorderLayout.WEST);
        rigaRicercaAmici.add(campoCercaAmici, BorderLayout.CENTER);
        rigaRicercaAmici.add(btnEseguiRicerca, BorderLayout.EAST);
        testataRicerca.add(titoloRicerca, BorderLayout.NORTH);
        testataRicerca.add(rigaRicercaAmici, BorderLayout.CENTER);

        JPanel risultatiAmici = new JPanel();
        risultatiAmici.setLayout(new BoxLayout(risultatiAmici, BoxLayout.Y_AXIS));
        risultatiAmici.setBackground(sfondoApp);
        JPanel scatolaRisultatiAmici = new JPanel(new BorderLayout());
        scatolaRisultatiAmici.setBackground(sfondoApp);
        scatolaRisultatiAmici.add(risultatiAmici, BorderLayout.NORTH);
        JScrollPane scrollRicercaAmici = new JScrollPane(scatolaRisultatiAmici);
        scrollRicercaAmici.getVerticalScrollBar().setUnitIncrement(16);
        scrollRicercaAmici.setBorder(BorderFactory.createEmptyBorder());

        pannelloTrovaAmici.add(testataRicerca, BorderLayout.NORTH);
        pannelloTrovaAmici.add(scrollRicercaAmici, BorderLayout.CENTER);

        btnEseguiRicerca.addActionListener(e -> {
            String nome = campoCercaAmici.getText().trim();
            if (!nome.isEmpty()) {
                Utente amico = GestoreDatabase.getInstance().cercaUtenteNelDatabase(nome);
                risultatiAmici.removeAll();
                if (amico != null && !amico.getNickname().equals(utenteAttuale.getNickname())) {

                    JPanel schedaTrovato = new JPanel(new BorderLayout(15, 0));
                    schedaTrovato.setBackground(sfondoSecondario);
                    schedaTrovato.setBorder(BorderFactory.createCompoundBorder(new BordoCurvoPiccolo(), BorderFactory.createEmptyBorder(10, 15, 10, 15)));

                    JLabel avatarLabel = new JLabel(creaAvatar(amico.getAvatar(), 45, 45));
                    JPanel pnlAvatar = new JPanel(new GridBagLayout());
                    pnlAvatar.setBackground(sfondoSecondario);
                    pnlAvatar.add(avatarLabel);
                    schedaTrovato.add(pnlAvatar, BorderLayout.WEST);

                    JPanel bloccoCentro = new JPanel();
                    bloccoCentro.setLayout(new BoxLayout(bloccoCentro, BoxLayout.Y_AXIS));
                    bloccoCentro.setOpaque(false);

                    JButton nomeUtenteBtn = new JButton("<html><b>" + amico.getNickname() + "</b></html>");
                    nomeUtenteBtn.setForeground(Color.BLACK);
                    nomeUtenteBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
                    nomeUtenteBtn.setBorder(null);
                    nomeUtenteBtn.setBorderPainted(false);
                    nomeUtenteBtn.setContentAreaFilled(false);
                    nomeUtenteBtn.setHorizontalAlignment(SwingConstants.LEFT);
                    nomeUtenteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    nomeUtenteBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
                    nomeUtenteBtn.addActionListener(ev -> visitaProfilo(amico.getNickname()));

                    JLabel emailLabel = new JLabel(amico.getEmail());
                    emailLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
                    emailLabel.setForeground(Color.GRAY);
                    emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                    bloccoCentro.add(nomeUtenteBtn);
                    bloccoCentro.add(emailLabel);

                    JPanel pnlCentroAlign = new JPanel(new GridBagLayout());
                    pnlCentroAlign.setBackground(sfondoSecondario);
                    GridBagConstraints gbc = new GridBagConstraints();
                    gbc.anchor = GridBagConstraints.WEST;
                    gbc.weightx = 1.0;
                    pnlCentroAlign.add(bloccoCentro, gbc);

                    schedaTrovato.add(pnlCentroAlign, BorderLayout.CENTER);

                    JPanel bloccoDestra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
                    bloccoDestra.setBackground(sfondoSecondario);

                    JButton btnMexMini = new JButton("✉");
                    btnMexMini.setFont(new Font("SansSerif", Font.PLAIN, 28));
                    btnMexMini.setForeground(bluPrimario);
                    btnMexMini.setContentAreaFilled(false);
                    btnMexMini.setBorderPainted(false);
                    btnMexMini.setBorder(null);
                    btnMexMini.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    btnMexMini.addActionListener(ev -> apriChat(amico.getNickname()));

                    boolean loSeguoGia = GestoreDatabase.getInstance().caricaNomiFollowersDi(amico.getNickname()).contains(utenteAttuale.getNickname());
                    JButton btnSeguiMini = creaBottonePrimario(loSeguoGia ? "Segui già" : "Segui");
                    btnSeguiMini.setFont(new Font("SansSerif", Font.BOLD, 14));
                    btnSeguiMini.setPreferredSize(new Dimension(110, 35));
                    if(loSeguoGia) btnSeguiMini.setBackground(Color.GRAY);

                    btnSeguiMini.addActionListener(ev -> {
                        if (btnSeguiMini.getText().equals("Segui già")) {
                            if (JOptionPane.showConfirmDialog(finestraPrincipale, "Sei sicuro di non voler smettere di seguire " + amico.getNickname() + "?", "Smetti di seguire", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                                utenteAttuale.smettiDiSeguire(amico);
                                btnSeguiMini.setText("Segui");
                                btnSeguiMini.setBackground(bluPrimario);
                            }
                        } else {
                            utenteAttuale.segui(amico);
                            btnSeguiMini.setText("Segui già");
                            btnSeguiMini.setBackground(Color.GRAY);
                        }
                    });

                    bloccoDestra.add(btnMexMini);
                    bloccoDestra.add(btnSeguiMini);

                    JPanel pnlDestraAlign = new JPanel(new GridBagLayout());
                    pnlDestraAlign.setBackground(sfondoSecondario);
                    pnlDestraAlign.add(bloccoDestra);

                    schedaTrovato.add(pnlDestraAlign, BorderLayout.EAST);

                    JButton btnChiudi = creaBottoneSecondario("Chiudi Ricerca");
                    btnChiudi.setFont(fontPiccolo);
                    btnChiudi.addActionListener(ev -> { risultatiAmici.removeAll(); risultatiAmici.revalidate(); risultatiAmici.repaint(); });

                    JPanel contenitoreRisultato = new JPanel(new BorderLayout(0, 5));
                    contenitoreRisultato.setBackground(sfondoApp);
                    contenitoreRisultato.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
                    contenitoreRisultato.add(schedaTrovato, BorderLayout.CENTER);
                    contenitoreRisultato.add(btnChiudi, BorderLayout.SOUTH);

                    risultatiAmici.add(contenitoreRisultato);
                } else {
                    JLabel errore = new JLabel("Nessun utente trovato.", SwingConstants.CENTER);
                    errore.setFont(fontMenu); errore.setForeground(Color.GRAY);
                    errore.setBorder(BorderFactory.createEmptyBorder(20,0,0,0));
                    risultatiAmici.add(errore);
                }
                risultatiAmici.revalidate(); risultatiAmici.repaint(); campoCercaAmici.setText("");
            }
        });

        this.contenitoreCentro.add(pannelloHome, "PaginaHome");
        this.contenitoreCentro.add(pannelloEsplora, "PaginaEsplora");
        this.contenitoreCentro.add(pannelloNotifiche, "PaginaNotifiche");
        this.contenitoreCentro.add(this.pannelloInbox, "PaginaInbox");
        this.contenitoreCentro.add(pannelloPaginaSalvati, "PaginaSalvati");
        this.contenitoreCentro.add(pannelloProfilo, "PaginaProfilo");
        this.contenitoreCentro.add(pannelloImpostazioni, "PaginaImpostazioni");
        this.contenitoreCentro.add(pannelloVisitaProfilo, "PaginaVisitaProfilo");
        this.contenitoreCentro.add(pannelloPaginaChat, "PaginaChat");
        this.contenitoreCentro.add(pannelloTrovaAmici, "PaginaTrovaAmici");

        this.finestraPrincipale.add(this.contenitoreCentro, BorderLayout.CENTER);

        // ==========================================
        // 3. ZONA DESTRA (SOLO TRENDS!)
        // ==========================================
        this.contenitoreDestra = new JPanel(new BorderLayout());
        this.contenitoreDestra.setPreferredSize(new Dimension(340, 0));
        this.contenitoreDestra.setBackground(sfondoSecondario);
        this.contenitoreDestra.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, bordoGrigio));

        this.finestraPrincipale.add(this.contenitoreDestra, BorderLayout.EAST);

        // FILI ELETTRICI DEI BOTTONI DEL MENU
        this.bottoneHome.addActionListener(e -> { aggiornaContatoriPalliniRossi(); mazziereCentro.show(contenitoreCentro, "PaginaHome"); });
        this.bottoneEsplora.addActionListener(e -> mazziereCentro.show(contenitoreCentro, "PaginaEsplora"));
        this.bottoneTrovaAmici.addActionListener(e -> mazziereCentro.show(contenitoreCentro, "PaginaTrovaAmici"));

        this.bottoneNotifiche.addActionListener(e -> {
            GestoreDatabase.getInstance().segnaNotificheComeLette(utenteAttuale.getNickname());
            aggiornaContatoriPalliniRossi();
            pannelloElencoNotifiche.removeAll();
            java.util.List<Notifica> mieNotifiche = utenteAttuale.getBachecaNotifiche();
            if (mieNotifiche.isEmpty()) {
                JLabel vuoto = new JLabel("Nessuna nuova notifica.");
                vuoto.setFont(fontTesto); vuoto.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                pannelloElencoNotifiche.add(vuoto);
            } else {
                for (Notifica n : mieNotifiche) {
                    JPanel rigaNotifica = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
                    rigaNotifica.setBackground(sfondoApp); rigaNotifica.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, bordoGrigio));
                    String msg = n.getMessaggio(); String mittenteNome = "Sistema"; String testoAzione = msg;
                    if (msg.contains(":")) {
                        String[] parti = msg.split(":", 2); mittenteNome = parti[0].trim(); testoAzione = parti[1].trim();
                    } else if (msg.contains(" ha ")) {
                        String[] parti = msg.split(" ha ", 2); mittenteNome = parti[0].replace("Il VIP", "").replace("Hai un nuovo messaggio da", "").replace("!", "").trim(); testoAzione = "ha " + parti[1].trim();
                    }
                    Utente mittente = GestoreDatabase.getInstance().cercaUtenteNelDatabase(mittenteNome);
                    String pathAvatar = (mittente != null) ? mittente.getAvatar() : "DEFAULT";
                    JLabel avatarNotifica = new JLabel(creaAvatar(pathAvatar, 35, 35));
                    JLabel testoLabel = new JLabel("<html><b>" + mittenteNome + "</b> " + testoAzione + " <span style='color:gray; font-size:12px;'> &nbsp;&nbsp;" + n.getData() + "</span></html>");
                    testoLabel.setFont(fontTesto); rigaNotifica.add(avatarNotifica); rigaNotifica.add(testoLabel);
                    pannelloElencoNotifiche.add(rigaNotifica);
                }
            }
            pannelloElencoNotifiche.revalidate(); pannelloElencoNotifiche.repaint();
            mazziereCentro.show(contenitoreCentro, "PaginaNotifiche");
        });

        this.bottoneMessaggi.addActionListener(e -> {
            GestoreDatabase.getInstance().segnaNotificheComeLette(utenteAttuale.getNickname());
            aggiornaContatoriPalliniRossi(); aggiornaStanzaInbox(); mazziereCentro.show(contenitoreCentro, "PaginaInbox");
        });

        this.bottoneSalvati.addActionListener(e -> { caricaMessaggiSalvati(); mazziereCentro.show(contenitoreCentro, "PaginaSalvati"); });
        this.bottoneProfilo.addActionListener(e -> { aggiornaTestataMioProfilo(); mazziereCentro.show(contenitoreCentro, "PaginaProfilo"); });
        this.bottoneDiPiu.addActionListener(e -> mazziereCentro.show(contenitoreCentro, "PaginaImpostazioni"));
        this.bottoneEsci.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(finestraPrincipale, "Vuoi davvero uscire dal tuo account?", "Conferma Logout", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) forzaLogout();
        });

        // ESECUZIONI INIZIALI
        aggiornaTestataMioProfilo();
        aggiornaTrendsDestra();
        aggiornaContatoriPalliniRossi();
        caricaVecchiMessaggi();

        this.finestraPrincipale.setVisible(true);
    }

    // =======================================================
    // I MOTORI E LE FABBRICHE (FUNZIONI DI SERVIZIO)
    // =======================================================

    private void aggiornaTrendsDestra() {
        this.contenitoreDestra.removeAll();

        JPanel pannelloTrends = new JPanel(new BorderLayout());
        pannelloTrends.setBackground(sfondoSecondario);
        pannelloTrends.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel titoloTrends = new JLabel("🔥 Trends");
        titoloTrends.setFont(fontLogo);
        titoloTrends.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        pannelloTrends.add(titoloTrends, BorderLayout.NORTH);

        JPanel listaTrends = new JPanel();
        listaTrends.setLayout(new BoxLayout(listaTrends, BoxLayout.Y_AXIS));
        listaTrends.setBackground(sfondoSecondario);

        java.util.List scatolaTrends = GestoreDatabase.getInstance().caricaTrendsDelMomento();

        if(scatolaTrends.isEmpty()){
            listaTrends.add(new JLabel("Nessun trend oggi."));
        } else {
            int posizione = 1;
            for(Object o : scatolaTrends) {
                Messaggio m = (Messaggio) o; // Cast Sicuro

                JPanel miniCard = new JPanel(new BorderLayout(5, 5)); miniCard.setBackground(sfondoApp);
                miniCard.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(0,0,15,0),
                        BorderFactory.createCompoundBorder(new BordoCurvoPiccolo(), BorderFactory.createEmptyBorder(15,15,15,15))));

                // VASSOIO CON FOTO E NOME!
                JPanel testataTrend = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
                testataTrend.setBackground(sfondoApp);
                JLabel avatarTrend = new JLabel(creaAvatar(m.getAutore().getAvatar(), 35, 35));
                String etichettaTop = "<html><span style='color:#1d9bf0; font-weight:bold; font-size:12px;'>TOP " + posizione + "</span> <span style='color:gray; font-size:11px;'>• Trend</span><br><b>" + m.getAutore().getNickname() + "</b></html>";
                JLabel autore = new JLabel(etichettaTop);
                testataTrend.add(avatarTrend);
                testataTrend.add(autore);

                int likes = GestoreDatabase.getInstance().contaLike(m.getId());
                int numCommenti = GestoreDatabase.getInstance().caricaCommentiDiUnMessaggio(m.getId()).size();

                JPanel rigaStatsTrend = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0)); rigaStatsTrend.setBackground(sfondoApp);
                JLabel cuori = new JLabel("♥ " + likes); cuori.setForeground(new Color(224, 36, 94)); cuori.setFont(fontPiccolo);
                JLabel comm = new JLabel(" " + numCommenti); comm.setIcon(new IconaCommento(14, grigioTesto)); comm.setForeground(grigioTesto); comm.setFont(fontPiccolo);
                rigaStatsTrend.add(cuori); rigaStatsTrend.add(comm);

                JPanel centroTrend = new JPanel(new BorderLayout()); centroTrend.setBackground(sfondoApp);

                JTextArea testoTrend = new JTextArea(m.getTesto());
                testoTrend.setEditable(false);
                testoTrend.setLineWrap(true);
                testoTrend.setWrapStyleWord(true);
                testoTrend.setBackground(sfondoApp);
                testoTrend.setFont(new Font("SansSerif", Font.PLAIN, 13));
                centroTrend.add(testoTrend, BorderLayout.NORTH);

                if (m.getImmagine() != null && !m.getImmagine().isEmpty()) {
                    try {
                        Image imgRidimensionata = new ImageIcon(m.getImmagine()).getImage().getScaledInstance(240, 140, Image.SCALE_SMOOTH);
                        JLabel etichettaFotoTrend = new JLabel(new ImageIcon(imgRidimensionata));
                        etichettaFotoTrend.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
                        centroTrend.add(etichettaFotoTrend, BorderLayout.CENTER);
                    } catch (Exception ex) {}
                }

                miniCard.add(testataTrend, BorderLayout.NORTH); // AGGIUNTO QUI!
                miniCard.add(centroTrend, BorderLayout.CENTER);
                miniCard.add(rigaStatsTrend, BorderLayout.SOUTH);
                miniCard.setCursor(new Cursor(Cursor.HAND_CURSOR));
                miniCard.addMouseListener(new java.awt.event.MouseAdapter() { public void mouseClicked(java.awt.event.MouseEvent evt) { visitaProfilo(m.getAutore().getNickname()); } });
                listaTrends.add(miniCard);
                posizione++;
            }
        }
        JScrollPane scrollTrends = new JScrollPane(listaTrends);
        scrollTrends.getVerticalScrollBar().setUnitIncrement(16);
        scrollTrends.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollTrends.setBorder(BorderFactory.createEmptyBorder());

        pannelloTrends.add(scrollTrends, BorderLayout.CENTER);
        this.contenitoreDestra.add(pannelloTrends, BorderLayout.CENTER);
        this.contenitoreDestra.revalidate(); this.contenitoreDestra.repaint();
    }

    private void aggiornaStatisticheProfilo() {
        int numTwit = GestoreDatabase.getInstance().contaTweetDi(utenteAttuale.getNickname());
        int numFollowers = utenteAttuale.getFollowers().size();
        int numSeguiti = GestoreDatabase.getInstance().contaSeguiti(utenteAttuale.getNickname());
        if (this.etichettaStatistiche != null) {
            this.etichettaStatistiche.setText("Twit: " + numTwit + "   |   Followers: " + numFollowers + "   |   Seguiti: " + numSeguiti);
        }
    }

    private void aggiornaContatoriPalliniRossi() {
        int conteggioNotifiche = 0;
        int conteggioMessaggi = 0;

        for (Notifica n : utenteAttuale.getBachecaNotifiche()) {
            if (n.isDaLeggere()) {
                String msg = n.getMessaggio().toLowerCase();
                if (msg.contains("messaggio privato")) { if (impNotificheMessaggi) conteggioMessaggi++; }
                else if (msg.contains("seguirti")) { if (impNotificheFollower) conteggioNotifiche++; }
                else if (msg.contains("nuovo tweet")) { if (impNotificheTweet) conteggioNotifiche++; }
                else if (msg.contains("commentato") || msg.contains("messo ♥")) { if (impNotificheCommenti) conteggioNotifiche++; }
                else { conteggioNotifiche++; }
            }
        }

        // AGGIORNA TESTO E ICONA
        if (conteggioNotifiche > 0) {
            this.bottoneNotifiche.setText("Notifiche ● " + conteggioNotifiche);
            this.bottoneNotifiche.setForeground(Color.RED);
            this.bottoneNotifiche.setIcon(new IconaMenu("NOTIFICHE", Color.RED));
        } else {
            this.bottoneNotifiche.setText("Notifiche");
            this.bottoneNotifiche.setForeground(Color.BLACK);
            this.bottoneNotifiche.setIcon(new IconaMenu("NOTIFICHE", Color.BLACK));
        }

        if (conteggioMessaggi > 0) {
            this.bottoneMessaggi.setText("Messaggi ● " + conteggioMessaggi);
            this.bottoneMessaggi.setForeground(Color.RED);
            this.bottoneMessaggi.setIcon(new IconaMenu("MESSAGGI", Color.RED));
        } else {
            this.bottoneMessaggi.setText("Messaggi");
            this.bottoneMessaggi.setForeground(Color.BLACK);
            this.bottoneMessaggi.setIcon(new IconaMenu("MESSAGGI", Color.BLACK));
        }
    }

    private void visitaProfilo(String nomeDaVisitare) {
        if (nomeDaVisitare.equalsIgnoreCase(utenteAttuale.getNickname())) { aggiornaTestataMioProfilo(); mazziereCentro.show(contenitoreCentro, "PaginaProfilo"); return; }
        Utente amico = GestoreDatabase.getInstance().cercaUtenteNelDatabase(nomeDaVisitare);
        if (amico == null) return;
        pannelloVisitaProfilo.removeAll();
        JPanel testata = new JPanel(new BorderLayout(20, 0)); testata.setBackground(sfondoApp); testata.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, bordoGrigio), BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        JLabel avatarGrandeOspite = new JLabel(creaAvatar(amico.getAvatar(), 100, 100)); avatarGrandeOspite.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        JPanel pannelloInfoOspite = new JPanel(new GridLayout(4, 1, 0, 5)); pannelloInfoOspite.setBackground(sfondoApp);
        JLabel lblNome = new JLabel(amico.getNickname()); lblNome.setFont(new Font("SansSerif", Font.BOLD, 26));
        JLabel lblEmail = new JLabel(amico.getEmail()); lblEmail.setFont(fontTesto); lblEmail.setForeground(grigioTesto);
        int tTwit = GestoreDatabase.getInstance().contaTweetDi(amico.getNickname());
        int tFollowers = amico.getFollowers().size();
        int tSeguiti = GestoreDatabase.getInstance().contaSeguiti(amico.getNickname());
        JLabel lblStats = new JLabel("Twit: " + tTwit + "   |   Followers: " + tFollowers + "   |   Seguiti: " + tSeguiti); lblStats.setFont(fontMenu);
        JPanel bottoniOspite = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); bottoniOspite.setBackground(sfondoApp);
        boolean loSeguoGia = GestoreDatabase.getInstance().caricaNomiFollowersDi(amico.getNickname()).contains(utenteAttuale.getNickname());
        JButton btnSegui = creaBottonePrimario(loSeguoGia ? "Segui già" : "Segui");
        if(loSeguoGia) btnSegui.setBackground(Color.GRAY);
        btnSegui.addActionListener(ev -> {
            boolean follows = GestoreDatabase.getInstance().caricaNomiFollowersDi(amico.getNickname()).contains(utenteAttuale.getNickname());
            if (follows) {
                if (JOptionPane.showConfirmDialog(finestraPrincipale, "Sei sicuro di non voler smettere di seguire " + amico.getNickname() + "?", "Smetti di seguire", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    utenteAttuale.smettiDiSeguire(amico); visitaProfilo(amico.getNickname());
                }
            } else { utenteAttuale.segui(amico); visitaProfilo(amico.getNickname()); }
        });
        JButton btnMessaggio = creaBottoneSecondario("✉ Messaggio"); btnMessaggio.addActionListener(ev -> apriChat(amico.getNickname()));
        bottoniOspite.add(btnSegui); bottoniOspite.add(Box.createRigidArea(new Dimension(10, 0))); bottoniOspite.add(btnMessaggio);
        pannelloInfoOspite.add(lblNome); pannelloInfoOspite.add(lblEmail); pannelloInfoOspite.add(lblStats); pannelloInfoOspite.add(bottoniOspite);
        testata.add(avatarGrandeOspite, BorderLayout.WEST); testata.add(pannelloInfoOspite, BorderLayout.CENTER);
        JPanel bachecaAmico = new JPanel(); bachecaAmico.setLayout(new BoxLayout(bachecaAmico, BoxLayout.Y_AXIS)); bachecaAmico.setBackground(sfondoApp);

        java.util.List tuttiIMessaggi = GestoreDatabase.getInstance().caricaTuttiIMessaggi();
        for (Object obj : tuttiIMessaggi) {
            Messaggio m = (Messaggio) obj;
            if (m.getAutore().getNickname().equalsIgnoreCase(amico.getNickname())) {
                bachecaAmico.add(creaPannelloTweet(m));
                bachecaAmico.add(Box.createRigidArea(new Dimension(0,15)));
            }
        }
        JPanel scatolaRigida = new JPanel(new BorderLayout()); scatolaRigida.setBackground(sfondoApp); scatolaRigida.add(bachecaAmico, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(scatolaRigida); scroll.getVerticalScrollBar().setUnitIncrement(16); scroll.setBorder(BorderFactory.createEmptyBorder());
        pannelloVisitaProfilo.add(testata, BorderLayout.NORTH); pannelloVisitaProfilo.add(scroll, BorderLayout.CENTER);
        pannelloVisitaProfilo.revalidate(); pannelloVisitaProfilo.repaint();
        mazziereCentro.show(contenitoreCentro, "PaginaVisitaProfilo");
    }

    private Image disegnaOminoDefault(int larghezza, int altezza) {
        BufferedImage img = new BufferedImage(larghezza, altezza, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(200, 204, 211)); g2.fillOval(0, 0, larghezza, altezza);
        g2.setColor(Color.WHITE); g2.fillOval(larghezza/4, altezza/4 - altezza/10, larghezza/2, altezza/2);
        g2.fillOval(larghezza/10, altezza/2 + altezza/10, larghezza - larghezza/5, altezza);
        g2.dispose(); return img;
    }

    private ImageIcon creaAvatar(String percorso, int larghezza, int altezza) {
        try {
            Image imgOriginale;
            if (percorso == null || percorso.equals("DEFAULT") || percorso.isEmpty() || !(new File(percorso).exists())) {
                return new ImageIcon(disegnaOminoDefault(larghezza, altezza));
            } else { imgOriginale = new ImageIcon(percorso).getImage(); }
            BufferedImage cerchio = new BufferedImage(larghezza, altezza, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = cerchio.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.fillOval(0, 0, larghezza, altezza);
            g2.setComposite(AlphaComposite.SrcIn);
            g2.drawImage(imgOriginale, 0, 0, larghezza, altezza, null);
            g2.dispose(); return new ImageIcon(cerchio);
        } catch (Exception e) { return new ImageIcon(disegnaOminoDefault(larghezza, altezza)); }
    }

    private class IconaCommento implements Icon {
        private int size; private Color color;
        public IconaCommento(int size, Color color) { this.size = size; this.color = color; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 1, y + 2, size - 2, size - 6, 8, 8);
            g2.drawLine(x + 6, y + size - 4, x + 6, y + size);
            g2.drawLine(x + 6, y + size, x + 10, y + size - 4); g2.dispose();
        }
        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }

    private class PannelloBolla extends JPanel {
        private Color coloreSfondo;
        public PannelloBolla(Color c) { this.coloreSfondo = c; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(coloreSfondo); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20); g2.dispose();
        }
    }

    private void apriChat(String interlocutore) {
        this.interlocutoreAttuale = interlocutore;
        Utente amicoInfo = GestoreDatabase.getInstance().cercaUtenteNelDatabase(interlocutore);
        this.titoloChat.setIcon(creaAvatar(amicoInfo.getAvatar(), 35, 35));
        this.titoloChat.setText("  Chat Privata con " + interlocutore);
        aggiornaMessaggiChat(); mazziereCentro.show(contenitoreCentro, "PaginaChat");
    }

    private void aggiornaMessaggiChat() {
        pannelloContenutoChat.removeAll();
        java.util.List<MessaggioPrivato> messaggi = GestoreDatabase.getInstance().caricaChatTra(utenteAttuale.getNickname(), interlocutoreAttuale);
        Utente amicoInfo = GestoreDatabase.getInstance().cercaUtenteNelDatabase(interlocutoreAttuale);

        for (MessaggioPrivato mp : messaggi) {
            boolean sonoIoIlMittente = mp.getMittente().equalsIgnoreCase(utenteAttuale.getNickname());
            JPanel rigaBollaBase = new JPanel(new FlowLayout(sonoIoIlMittente ? FlowLayout.RIGHT : FlowLayout.LEFT));
            rigaBollaBase.setBackground(sfondoSecondario);

            JLabel facciaChat = new JLabel(creaAvatar(sonoIoIlMittente ? utenteAttuale.getAvatar() : amicoInfo.getAvatar(), 30, 30));
            PannelloBolla bollaSenzaSpigoli = new PannelloBolla(sonoIoIlMittente ? verdeBollaMio : sfondoApp);
            bollaSenzaSpigoli.setLayout(new BorderLayout()); bollaSenzaSpigoli.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));

            JTextArea testoBolla = new JTextArea(mp.getTesto()); testoBolla.setEditable(false); testoBolla.setOpaque(false); testoBolla.setFont(fontTesto);

            JLabel orarioSussurrato = new JLabel(mp.getData()); orarioSussurrato.setFont(new Font("SansSerif", Font.PLAIN, 10));
            orarioSussurrato.setForeground(Color.GRAY); orarioSussurrato.setHorizontalAlignment(sonoIoIlMittente ? SwingConstants.RIGHT : SwingConstants.LEFT);

            bollaSenzaSpigoli.add(testoBolla, BorderLayout.CENTER); bollaSenzaSpigoli.add(orarioSussurrato, BorderLayout.SOUTH);

            if (sonoIoIlMittente) { rigaBollaBase.add(bollaSenzaSpigoli); rigaBollaBase.add(facciaChat); }
            else { rigaBollaBase.add(facciaChat); rigaBollaBase.add(bollaSenzaSpigoli); }
            pannelloContenutoChat.add(rigaBollaBase);
        }
        pannelloContenutoChat.revalidate(); pannelloContenutoChat.repaint();
    }

    private void aggiornaStanzaInbox() {
        this.pannelloInbox.removeAll();
        JPanel testataInbox = new JPanel(new BorderLayout(0, 10)); testataInbox.setBackground(sfondoApp);
        testataInbox.setBorder(BorderFactory.createEmptyBorder(30, 30, 20, 30));
        JLabel titoloInbox = new JLabel("I Tuoi Messaggi"); titoloInbox.setFont(fontLogo); testataInbox.add(titoloInbox, BorderLayout.NORTH);
        this.pannelloInbox.add(testataInbox, BorderLayout.NORTH);

        java.util.List<Utente> amiciChat = GestoreDatabase.getInstance().caricaUtentiConMessaggi(utenteAttuale.getNickname());
        if (amiciChat.isEmpty()) {
            JLabel vuoto = new JLabel("Nessuna conversazione iniziata", SwingConstants.CENTER);
            vuoto.setFont(fontMenu); vuoto.setForeground(Color.GRAY); this.pannelloInbox.add(vuoto, BorderLayout.CENTER);
        } else {
            JPanel listaChat = new JPanel(); listaChat.setLayout(new BoxLayout(listaChat, BoxLayout.Y_AXIS)); listaChat.setBackground(sfondoApp);
            for (Utente amico : amiciChat) {
                JPanel rigaChat = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15)); rigaChat.setBackground(sfondoApp); rigaChat.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, bordoGrigio));
                JLabel avatarAmico = new JLabel(creaAvatar(amico.getAvatar(), 45, 45));
                JLabel nomeAmico = new JLabel("<html><b>" + amico.getNickname() + "</b></html>"); nomeAmico.setFont(fontMenu);
                JButton btnApri = creaBottoneSecondario("Apri Chat"); btnApri.addActionListener(e -> apriChat(amico.getNickname()));
                JPanel centroRiga = new JPanel(new BorderLayout()); centroRiga.setBackground(sfondoApp); centroRiga.add(nomeAmico, BorderLayout.CENTER);
                rigaChat.add(avatarAmico); rigaChat.add(centroRiga); rigaChat.add(btnApri); listaChat.add(rigaChat);
            }
            JPanel scatolaLista = new JPanel(new BorderLayout()); scatolaLista.setBackground(sfondoApp); scatolaLista.add(listaChat, BorderLayout.NORTH);
            JScrollPane scrollInbox = new JScrollPane(scatolaLista); scrollInbox.getVerticalScrollBar().setUnitIncrement(16); scrollInbox.setBorder(BorderFactory.createEmptyBorder());
            this.pannelloInbox.add(scrollInbox, BorderLayout.CENTER);
        }
        this.pannelloInbox.revalidate(); this.pannelloInbox.repaint();
    }

    private void aggiornaTestataMioProfilo() {
        if(this.testataProfilo == null) return;
        testataProfilo.removeAll();
        JLabel avatarGrande = new JLabel(creaAvatar(utenteAttuale.getAvatar(), 100, 100));
        avatarGrande.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        JPanel pannelloInfo = new JPanel(new GridLayout(4, 1, 0, 5)); pannelloInfo.setBackground(sfondoApp);
        JLabel nomeProfilo = new JLabel(utenteAttuale.getNickname()); nomeProfilo.setFont(new Font("SansSerif", Font.BOLD, 26));
        JLabel emailProfilo = new JLabel(utenteAttuale.getEmail()); emailProfilo.setFont(fontTesto); emailProfilo.setForeground(grigioTesto);

        this.etichettaStatistiche = new JLabel(); this.etichettaStatistiche.setFont(fontMenu);
        aggiornaStatisticheProfilo();

        JPanel bottoniMioProfilo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); bottoniMioProfilo.setBackground(sfondoApp);
        JButton btnModificaProfilo = creaBottoneSecondario("✎ Modifica");
        btnModificaProfilo.addActionListener(e -> mazziereCentro.show(contenitoreCentro, "PaginaImpostazioni"));
        JButton btnCondividi = creaBottoneSecondario("↱ Condividi");
        btnCondividi.addActionListener(e -> {
            String url = "https://twitter.com/" + utenteAttuale.getNickname();
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(new StringSelection(url), null);
            JOptionPane.showMessageDialog(finestraPrincipale, "Link copiato!");
        });
        bottoniMioProfilo.add(btnModificaProfilo); bottoniMioProfilo.add(Box.createRigidArea(new Dimension(10, 0))); bottoniMioProfilo.add(btnCondividi);
        pannelloInfo.add(nomeProfilo); pannelloInfo.add(emailProfilo); pannelloInfo.add(this.etichettaStatistiche); pannelloInfo.add(bottoniMioProfilo);
        testataProfilo.add(avatarGrande, BorderLayout.WEST); testataProfilo.add(pannelloInfo, BorderLayout.CENTER);
        testataProfilo.revalidate(); testataProfilo.repaint();
    }

    private JToggleButton creaInterruttoreONOFF(boolean stato) {
        JToggleButton btn = new JToggleButton(stato ? "ON" : "OFF", stato);
        btn.setBackground(stato ? bluPrimario : new Color(200, 204, 211));
        btn.setForeground(stato ? Color.WHITE : Color.DARK_GRAY);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel creaPannelloImpostazioni() {
        JPanel pannelloBase = new JPanel(new BorderLayout()); pannelloBase.setBackground(sfondoApp);
        JLabel titolo = new JLabel("Impostazioni dell'Account"); titolo.setFont(fontLogo); titolo.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        pannelloBase.add(titolo, BorderLayout.NORTH);
        JPanel listaOpzioni = new JPanel(); listaOpzioni.setLayout(new BoxLayout(listaOpzioni, BoxLayout.Y_AXIS)); listaOpzioni.setBackground(sfondoApp); listaOpzioni.setBorder(BorderFactory.createEmptyBorder(0, 30, 30, 30));
        JLabel titoloNotifiche = new JLabel("Gestione Notifiche"); titoloNotifiche.setFont(fontMenu); listaOpzioni.add(titoloNotifiche); listaOpzioni.add(Box.createRigidArea(new Dimension(0, 10)));
        JPanel rigaSuoni = new JPanel(new FlowLayout(FlowLayout.LEFT)); rigaSuoni.setBackground(sfondoApp); JLabel lblS = new JLabel("Notifiche: Suoni"); lblS.setFont(fontTesto); lblS.setPreferredSize(new Dimension(280, 30));
        JToggleButton btnSuoni = creaInterruttoreONOFF(impSuoni);
        btnSuoni.addActionListener(e -> { impSuoni = btnSuoni.isSelected(); btnSuoni.setText(impSuoni ? "ON" : "OFF"); btnSuoni.setBackground(impSuoni ? bluPrimario : new Color(200, 204, 211)); btnSuoni.setForeground(impSuoni ? Color.WHITE : Color.DARK_GRAY); });
        rigaSuoni.add(lblS); rigaSuoni.add(btnSuoni); listaOpzioni.add(rigaSuoni);
        JPanel rigaFoll = new JPanel(new FlowLayout(FlowLayout.LEFT)); rigaFoll.setBackground(sfondoApp); JLabel lblF = new JLabel("Notifiche: Nuovi Follower"); lblF.setFont(fontTesto); lblF.setPreferredSize(new Dimension(280, 30));
        JToggleButton btnFoll = creaInterruttoreONOFF(impNotificheFollower);
        btnFoll.addActionListener(e -> { impNotificheFollower = btnFoll.isSelected(); btnFoll.setText(impNotificheFollower ? "ON" : "OFF"); btnFoll.setBackground(impNotificheFollower ? bluPrimario : new Color(200, 204, 211)); btnFoll.setForeground(impNotificheFollower ? Color.WHITE : Color.DARK_GRAY); aggiornaContatoriPalliniRossi(); });
        rigaFoll.add(lblF); rigaFoll.add(btnFoll); listaOpzioni.add(rigaFoll);
        JPanel rigaTw = new JPanel(new FlowLayout(FlowLayout.LEFT)); rigaTw.setBackground(sfondoApp); JLabel lblT = new JLabel("Notifiche: Nuovi Tweet"); lblT.setFont(fontTesto); lblT.setPreferredSize(new Dimension(280, 30));
        JToggleButton btnTw = creaInterruttoreONOFF(impNotificheTweet);
        btnTw.addActionListener(e -> { impNotificheTweet = btnTw.isSelected(); btnTw.setText(impNotificheTweet ? "ON" : "OFF"); btnTw.setBackground(impNotificheTweet ? bluPrimario : new Color(200, 204, 211)); btnTw.setForeground(impNotificheTweet ? Color.WHITE : Color.DARK_GRAY); aggiornaContatoriPalliniRossi(); });
        rigaTw.add(lblT); rigaTw.add(btnTw); listaOpzioni.add(rigaTw);
        JPanel rigaComm = new JPanel(new FlowLayout(FlowLayout.LEFT)); rigaComm.setBackground(sfondoApp); JLabel lblC = new JLabel("Notifiche: Nuovi Commenti/Like"); lblC.setFont(fontTesto); lblC.setPreferredSize(new Dimension(280, 30));
        JToggleButton btnComm = creaInterruttoreONOFF(impNotificheCommenti);
        btnComm.addActionListener(e -> { impNotificheCommenti = btnComm.isSelected(); btnComm.setText(impNotificheCommenti ? "ON" : "OFF"); btnComm.setBackground(impNotificheCommenti ? bluPrimario : new Color(200, 204, 211)); btnComm.setForeground(impNotificheCommenti ? Color.WHITE : Color.DARK_GRAY); aggiornaContatoriPalliniRossi(); });
        rigaComm.add(lblC); rigaComm.add(btnComm); listaOpzioni.add(rigaComm);
        listaOpzioni.add(Box.createRigidArea(new Dimension(0, 10))); JSeparator separatore = new JSeparator(); separatore.setForeground(bordoGrigio); separatore.setMaximumSize(new Dimension(800, 1)); listaOpzioni.add(separatore); listaOpzioni.add(Box.createRigidArea(new Dimension(0, 10)));
        JPanel rigaSuoniMess = new JPanel(new FlowLayout(FlowLayout.LEFT)); rigaSuoniMess.setBackground(sfondoApp); JLabel lblSM = new JLabel("Messaggi: Suoni"); lblSM.setFont(fontTesto); lblSM.setPreferredSize(new Dimension(280, 30));
        JToggleButton btnSuoniMess = creaInterruttoreONOFF(impSuoniMessaggi);
        btnSuoniMess.addActionListener(e -> { impSuoniMessaggi = btnSuoniMess.isSelected(); btnSuoniMess.setText(impSuoniMessaggi ? "ON" : "OFF"); btnSuoniMess.setBackground(impSuoniMessaggi ? bluPrimario : new Color(200, 204, 211)); btnSuoniMess.setForeground(impSuoniMessaggi ? Color.WHITE : Color.DARK_GRAY); });
        rigaSuoniMess.add(lblSM); rigaSuoniMess.add(btnSuoniMess); listaOpzioni.add(rigaSuoniMess);
        JPanel rigaMess = new JPanel(new FlowLayout(FlowLayout.LEFT)); rigaMess.setBackground(sfondoApp); JLabel lblM = new JLabel("Messaggi: Nuovi Messaggi Privati"); lblM.setFont(fontTesto); lblM.setPreferredSize(new Dimension(280, 30));
        JToggleButton btnMess = creaInterruttoreONOFF(impNotificheMessaggi);
        btnMess.addActionListener(e -> { impNotificheMessaggi = btnMess.isSelected(); btnMess.setText(impNotificheMessaggi ? "ON" : "OFF"); btnMess.setBackground(impNotificheMessaggi ? bluPrimario : new Color(200, 204, 211)); btnMess.setForeground(impNotificheMessaggi ? Color.WHITE : Color.DARK_GRAY); aggiornaContatoriPalliniRossi(); });
        rigaMess.add(lblM); rigaMess.add(btnMess); listaOpzioni.add(rigaMess);
        listaOpzioni.add(Box.createRigidArea(new Dimension(0, 30))); JLabel titoloAccount = new JLabel("Dati Personali"); titoloAccount.setFont(fontMenu); listaOpzioni.add(titoloAccount); listaOpzioni.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel rigaFoto = new JPanel(new FlowLayout(FlowLayout.LEFT)); rigaFoto.setBackground(sfondoApp);
        JPanel bloccoTestoFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); bloccoTestoFoto.setBackground(sfondoApp); bloccoTestoFoto.setPreferredSize(new Dimension(280, 40));
        JLabel lblFoto = new JLabel("Immagine Profilo:   "); lblFoto.setFont(fontTesto); JLabel miniaturaFoto = new JLabel(creaAvatar(utenteAttuale.getAvatar(), 35, 35)); bloccoTestoFoto.add(lblFoto); bloccoTestoFoto.add(miniaturaFoto);
        JButton btnFoto = creaBottoneSecondario("✎ Modifica");
        btnFoto.addActionListener(e -> {
            FileDialog selettore = new FileDialog(finestraPrincipale, "Scegli l'Immagine Profilo", FileDialog.LOAD); selettore.setFile("*.jpg;*.png;*.jpeg"); selettore.setVisible(true);
            if (selettore.getFile() != null && selettore.getDirectory() != null) {
                File fotoOriginale = new File(selettore.getDirectory(), selettore.getFile());
                try {
                    File cartellaUpload = new File("immagini_twitter"); if(!cartellaUpload.exists()) cartellaUpload.mkdir();
                    File destinazione = new File(cartellaUpload, System.currentTimeMillis() + "_" + fotoOriginale.getName());
                    java.nio.file.Files.copy(fotoOriginale.toPath(), destinazione.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    GestoreDatabase.getInstance().aggiornaAvatar(utenteAttuale.getNickname(), destinazione.getAbsolutePath());
                    utenteAttuale.setAvatar(destinazione.getAbsolutePath());
                    JOptionPane.showMessageDialog(finestraPrincipale, "Foto aggiornata con successo!"); finestraPrincipale.dispose(); new FinestraTwitter(utenteAttuale);
                } catch (Exception ex) {}
            }
        });
        rigaFoto.add(bloccoTestoFoto); rigaFoto.add(btnFoto); listaOpzioni.add(rigaFoto);
        JPanel rigaNick = new JPanel(new FlowLayout(FlowLayout.LEFT)); rigaNick.setBackground(sfondoApp); JLabel lblNickInfo = new JLabel("Nickname: " + utenteAttuale.getNickname()); lblNickInfo.setFont(fontTesto); lblNickInfo.setPreferredSize(new Dimension(280, 30));
        JButton btnNick = creaBottoneSecondario("✎ Modifica");
        btnNick.addActionListener(e -> {
            String nuovoNome = JOptionPane.showInputDialog(finestraPrincipale, "Inserisci il nuovo Nickname:");
            if (nuovoNome != null && !nuovoNome.trim().isEmpty()) {
                nuovoNome = nuovoNome.trim();
                if (nuovoNome.equalsIgnoreCase(utenteAttuale.getNickname())) return;
                if (GestoreDatabase.getInstance().cercaUtenteNelDatabase(nuovoNome) != null) { JOptionPane.showMessageDialog(finestraPrincipale, "Errore: Esiste già un utente con questo Nickname!", "Impossibile", JOptionPane.ERROR_MESSAGE); }
                else { GestoreDatabase.getInstance().aggiornaNickname(utenteAttuale.getNickname(), nuovoNome); JOptionPane.showMessageDialog(finestraPrincipale, "Nickname aggiornato! Effettua nuovamente il login."); forzaLogout(); }
            }
        });
        rigaNick.add(lblNickInfo); rigaNick.add(btnNick); listaOpzioni.add(rigaNick);
        JPanel rigaEmail = new JPanel(new FlowLayout(FlowLayout.LEFT)); rigaEmail.setBackground(sfondoApp); JLabel lblEmailInfo = new JLabel("Email: " + utenteAttuale.getEmail()); lblEmailInfo.setFont(fontTesto); lblEmailInfo.setPreferredSize(new Dimension(280, 30));
        JButton btnEmail = creaBottoneSecondario("✎ Modifica");
        btnEmail.addActionListener(e -> {
            String nuovaEmail = JOptionPane.showInputDialog(finestraPrincipale, "Inserisci la nuova Email:");
            if (nuovaEmail != null && !nuovaEmail.trim().isEmpty()) {
                nuovaEmail = nuovaEmail.trim();
                if (GestoreDatabase.getInstance().emailGiaEsiste(nuovaEmail)) { JOptionPane.showMessageDialog(finestraPrincipale, "Errore: Esiste già un utente con questa Email!", "Impossibile", JOptionPane.ERROR_MESSAGE); }
                else { GestoreDatabase.getInstance().aggiornaEmail(utenteAttuale.getNickname(), nuovaEmail); JOptionPane.showMessageDialog(finestraPrincipale, "Email aggiornata con successo! Effettua nuovamente il login."); forzaLogout(); }
            }
        });
        rigaEmail.add(lblEmailInfo); rigaEmail.add(btnEmail); listaOpzioni.add(rigaEmail);
        JPanel rigaPass = new JPanel(new FlowLayout(FlowLayout.LEFT)); rigaPass.setBackground(sfondoApp); JLabel lblPassInfo = new JLabel("Password: ••••••••"); lblPassInfo.setFont(fontTesto); lblPassInfo.setPreferredSize(new Dimension(280, 30));
        JButton btnPass = creaBottoneSecondario("✎ Modifica");
        btnPass.addActionListener(e -> {
            JPasswordField vP = new JPasswordField(10); JPasswordField nP = new JPasswordField(10); JPasswordField cP = new JPasswordField(10);
            JPanel moduloPass = new JPanel(new GridLayout(3, 2, 5, 5)); moduloPass.add(new JLabel("Password Attuale:")); moduloPass.add(vP); moduloPass.add(new JLabel("Nuova Password:")); moduloPass.add(nP); moduloPass.add(new JLabel("Ripeti Nuova:")); moduloPass.add(cP);
            if (JOptionPane.showConfirmDialog(finestraPrincipale, moduloPass, "Cambia Password", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                String v = new String(vP.getPassword()); String n = new String(nP.getPassword()); String c = new String(cP.getPassword());
                if (!v.equals(utenteAttuale.getPassword())) JOptionPane.showMessageDialog(finestraPrincipale, "Errore: Password attuale sbagliata!", "Negato", JOptionPane.ERROR_MESSAGE);
                else if (!n.equals(c)) JOptionPane.showMessageDialog(finestraPrincipale, "Errore: Le due password nuove non coincidono!", "Negato", JOptionPane.ERROR_MESSAGE);
                else { GestoreDatabase.getInstance().aggiornaPassword(utenteAttuale.getNickname(), n); JOptionPane.showMessageDialog(finestraPrincipale, "Password aggiornata! Effettua il login."); forzaLogout(); }
            }
        });
        rigaPass.add(lblPassInfo); rigaPass.add(btnPass); listaOpzioni.add(rigaPass);
        pannelloBase.add(new JScrollPane(listaOpzioni), BorderLayout.CENTER);
        return pannelloBase;
    }

    private void forzaLogout() { this.finestraPrincipale.dispose(); new SchermataAccesso(); }

    private JPanel creaPannelloTweet(Messaggio m) {
        JPanel scatola = new JPanel(new BorderLayout(5, 5)); scatola.setBackground(sfondoApp); scatola.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10), new BordoCurvoTondo()));
        JPanel zonaIntestazione = new JPanel(new BorderLayout()); zonaIntestazione.setBackground(sfondoApp);
        JPanel infoAutore = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); infoAutore.setBackground(sfondoApp);
        JLabel avatarTweet = new JLabel(creaAvatar(m.getAutore().getAvatar(), 35, 35));
        JButton bottoneNomeAutore = new JButton("<html><b>" + m.getAutore().getNickname() + "</b></html>");
        bottoneNomeAutore.setForeground(Color.BLACK); bottoneNomeAutore.setFont(fontTesto); bottoneNomeAutore.setBorderPainted(false); bottoneNomeAutore.setContentAreaFilled(false); bottoneNomeAutore.setMargin(new Insets(0, 0, 0, 5)); bottoneNomeAutore.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bottoneNomeAutore.addActionListener(e -> visitaProfilo(m.getAutore().getNickname()));
        JLabel etichettaData = new JLabel("<html><span style='color:gray; font-size:12px;'>• " + m.getDataPubblicazione() + "</span></html>");
        infoAutore.add(avatarTweet); infoAutore.add(Box.createRigidArea(new Dimension(8, 0))); infoAutore.add(bottoneNomeAutore); infoAutore.add(etichettaData);
        zonaIntestazione.add(infoAutore, BorderLayout.WEST);

        if (m.getAutore().getNickname().equals(utenteAttuale.getNickname())) {
            JButton btnElimina = new JButton("⋯"); btnElimina.setFont(new Font("SansSerif", Font.BOLD, 18)); btnElimina.setForeground(Color.GRAY); btnElimina.setContentAreaFilled(false); btnElimina.setBorderPainted(false); btnElimina.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnElimina.addActionListener(e -> {
                if (JOptionPane.showConfirmDialog(finestraPrincipale, "Vuoi davvero eliminare questo Tweet in modo permanente?", "Elimina Tweet", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                    GestoreDatabase.getInstance().eliminaMessaggio(m.getId()); caricaVecchiMessaggi(); aggiornaStatisticheProfilo(); aggiornaTrendsDestra(); caricaMessaggiSalvati();
                }
            });
            zonaIntestazione.add(btnElimina, BorderLayout.EAST);
        }

        JTextArea testoTweet = new JTextArea(m.getTesto() + " #" + m.getHashtag()); testoTweet.setFont(fontTesto); testoTweet.setEditable(false); testoTweet.setLineWrap(true); testoTweet.setWrapStyleWord(true); testoTweet.setBackground(sfondoApp); testoTweet.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        JPanel centroDati = new JPanel(new BorderLayout()); centroDati.setBackground(sfondoApp); centroDati.add(testoTweet, BorderLayout.NORTH);
        if (m.getImmagine() != null && !m.getImmagine().isEmpty()) {
            try {
                Image imgRidimensionata = new ImageIcon(m.getImmagine()).getImage().getScaledInstance(450, 350, Image.SCALE_SMOOTH);
                JLabel etichettaFoto = new JLabel(new ImageIcon(imgRidimensionata)); etichettaFoto.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0)); centroDati.add(etichettaFoto, BorderLayout.CENTER);
            } catch (Exception ex) {}
        }

        JPanel barraBottoni = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0)); barraBottoni.setBackground(sfondoApp);
        boolean haMessoLike = GestoreDatabase.getInstance().haMessoLike(m.getId(), utenteAttuale.getNickname());
        int numeroLike = GestoreDatabase.getInstance().contaLike(m.getId());
        JButton bottoneLike = new JButton(haMessoLike ? "♥ " + numeroLike : "♡ " + numeroLike); bottoneLike.setForeground(haMessoLike ? new Color(224, 36, 94) : grigioTesto); bottoneLike.setFont(fontMenu); bottoneLike.setFocusPainted(false); bottoneLike.setBorderPainted(false); bottoneLike.setContentAreaFilled(false); bottoneLike.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bottoneLike.addActionListener(e -> {
            boolean giaPiaciuto = GestoreDatabase.getInstance().haMessoLike(m.getId(), utenteAttuale.getNickname());
            if (giaPiaciuto) GestoreDatabase.getInstance().rimuoviLike(m.getId(), utenteAttuale.getNickname());
            else {
                GestoreDatabase.getInstance().aggiungiLike(m.getId(), utenteAttuale.getNickname());
                if (!m.getAutore().getNickname().equals(utenteAttuale.getNickname())) GestoreDatabase.getInstance().salvaNotifica(new Notifica(m.getAutore().getNickname(), utenteAttuale.getNickname() + ": ha messo ♥ al tuo Tweet."));
            }
            int nuoviLike = GestoreDatabase.getInstance().contaLike(m.getId());
            bottoneLike.setText((!giaPiaciuto) ? "♥ " + nuoviLike : "♡ " + nuoviLike); bottoneLike.setForeground((!giaPiaciuto) ? new Color(224, 36, 94) : grigioTesto); aggiornaTrendsDestra();
        });

        // ----------------------------------------------------
        // ICONA SEGNALIBRO (PUNTO 4 ESEGUITO!)
        // ----------------------------------------------------
        boolean salvatoGia = GestoreDatabase.getInstance().haSalvatoTwit(m.getId(), utenteAttuale.getNickname());
        JButton bottoneSalva = new JButton(salvatoGia ? "Salvato" : "Salva");
        bottoneSalva.setIcon(new IconaMenu("SALVATI", salvatoGia ? bluPrimario : grigioTesto, 18));
        bottoneSalva.setIconTextGap(5);
        bottoneSalva.setForeground(salvatoGia ? bluPrimario : grigioTesto);
        bottoneSalva.setFont(fontMenu);
        bottoneSalva.setFocusPainted(false);
        bottoneSalva.setBorderPainted(false);
        bottoneSalva.setContentAreaFilled(false);
        bottoneSalva.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bottoneSalva.addActionListener(e -> {
            boolean eraSalvato = GestoreDatabase.getInstance().haSalvatoTwit(m.getId(), utenteAttuale.getNickname());
            if (eraSalvato) GestoreDatabase.getInstance().rimuoviTwitSalvato(m.getId(), utenteAttuale.getNickname());
            else GestoreDatabase.getInstance().salvaTwit(m.getId(), utenteAttuale.getNickname());
            boolean oraSalvato = GestoreDatabase.getInstance().haSalvatoTwit(m.getId(), utenteAttuale.getNickname());
            bottoneSalva.setText(oraSalvato ? "Salvato" : "Salva");
            bottoneSalva.setIcon(new IconaMenu("SALVATI", oraSalvato ? bluPrimario : grigioTesto, 18));
            bottoneSalva.setForeground(oraSalvato ? bluPrimario : grigioTesto);
            caricaMessaggiSalvati();
        });

        JPanel tascaScomparsa = new JPanel(new BorderLayout()); tascaScomparsa.setBackground(sfondoApp); tascaScomparsa.setVisible(false);
        JPanel pannelloDeiPostIt = new JPanel(); pannelloDeiPostIt.setLayout(new BoxLayout(pannelloDeiPostIt, BoxLayout.Y_AXIS)); pannelloDeiPostIt.setBackground(sfondoApp); pannelloDeiPostIt.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 0));

        java.util.List commentiIniziali = GestoreDatabase.getInstance().caricaCommentiDiUnMessaggio(m.getId());
        JButton bottoneCommenti = new JButton(" " + commentiIniziali.size()); bottoneCommenti.setIcon(new IconaCommento(18, grigioTesto)); bottoneCommenti.setForeground(grigioTesto); bottoneCommenti.setFont(fontMenu); bottoneCommenti.setFocusPainted(false); bottoneCommenti.setBorderPainted(false); bottoneCommenti.setContentAreaFilled(false); bottoneCommenti.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bottoneCommenti.addActionListener(e -> { tascaScomparsa.setVisible(!tascaScomparsa.isVisible()); scatola.revalidate(); });
        barraBottoni.add(bottoneLike); barraBottoni.add(bottoneCommenti); barraBottoni.add(bottoneSalva); centroDati.add(barraBottoni, BorderLayout.SOUTH);

        JPanel scriviCommento = new JPanel(new BorderLayout(5, 0)); scriviCommento.setBackground(sfondoApp); scriviCommento.setBorder(BorderFactory.createEmptyBorder(10, 20, 0, 0));
        JTextField casellaScrittura = new JTextField(); casellaScrittura.setBorder(BorderFactory.createCompoundBorder(new BordoCurvoPiccolo(), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        JButton btnInvia = creaBottonePrimario("Invia");
        Runnable aggiornaLaTasca = () -> {
            pannelloDeiPostIt.removeAll();
            java.util.List aggiornati = GestoreDatabase.getInstance().caricaCommentiDiUnMessaggio(m.getId());
            bottoneCommenti.setText(" " + aggiornati.size());
            for (Object obj : aggiornati) {
                Commento postit = (Commento) obj;
                JPanel cartoncino = new JPanel(new BorderLayout()); cartoncino.setBackground(sfondoSecondario); cartoncino.setBorder(new BordoCurvoPiccolo());
                JPanel intestazioneC = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); intestazioneC.setBackground(sfondoSecondario);
                JLabel avatarComm = new JLabel(creaAvatar(postit.getAutore().getAvatar(), 20, 20));
                JButton btnNomeC = new JButton("<html><b>" + postit.getAutore().getNickname() + "</b></html>"); btnNomeC.setForeground(Color.BLACK); btnNomeC.setFont(fontTesto); btnNomeC.setBorderPainted(false); btnNomeC.setContentAreaFilled(false); btnNomeC.setMargin(new Insets(0, 0, 0, 5)); btnNomeC.setCursor(new Cursor(Cursor.HAND_CURSOR)); btnNomeC.addActionListener(ev -> visitaProfilo(postit.getAutore().getNickname()));
                JLabel dataC = new JLabel("<html><span style='color:gray; font-size:10px;'>• " + postit.getDataPubblicazione() + "</span></html>");
                intestazioneC.add(avatarComm); intestazioneC.add(Box.createRigidArea(new Dimension(5, 0))); intestazioneC.add(btnNomeC); intestazioneC.add(dataC);
                JTextArea testoC = new JTextArea(postit.getTesto()); testoC.setEditable(false); testoC.setBackground(sfondoSecondario); testoC.setLineWrap(true); testoC.setWrapStyleWord(true); testoC.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                boolean haMessoLikeC = GestoreDatabase.getInstance().haMessoLikeCommento(postit.getId(), utenteAttuale.getNickname());
                int numeroLikeC = GestoreDatabase.getInstance().contaLikeCommento(postit.getId());
                JButton btnLikeC = new JButton(haMessoLikeC ? "♥ " + numeroLikeC : "♡ " + numeroLikeC); btnLikeC.setForeground(haMessoLikeC ? new Color(224, 36, 94) : grigioTesto); btnLikeC.setFont(fontTesto); btnLikeC.setBorderPainted(false); btnLikeC.setContentAreaFilled(false); btnLikeC.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnLikeC.addActionListener(ev -> {
                    boolean giaPiaciuto = GestoreDatabase.getInstance().haMessoLikeCommento(postit.getId(), utenteAttuale.getNickname());
                    if (giaPiaciuto) GestoreDatabase.getInstance().rimuoviLikeCommento(postit.getId(), utenteAttuale.getNickname());
                    else {
                        GestoreDatabase.getInstance().aggiungiLikeCommento(postit.getId(), utenteAttuale.getNickname());
                        if (!postit.getAutore().getNickname().equals(utenteAttuale.getNickname())) { GestoreDatabase.getInstance().salvaNotifica(new Notifica(postit.getAutore().getNickname(), utenteAttuale.getNickname() + ": ha messo ♥ al tuo Commento.")); }
                    }
                    int nuoviLikeC = GestoreDatabase.getInstance().contaLikeCommento(postit.getId()); btnLikeC.setText((!giaPiaciuto) ? "♥ " + nuoviLikeC : "♡ " + nuoviLikeC); btnLikeC.setForeground((!giaPiaciuto) ? new Color(224, 36, 94) : grigioTesto);
                });
                JButton btnRispondi = new JButton("Rispondi"); btnRispondi.setFont(new Font("SansSerif", Font.PLAIN, 12)); btnRispondi.setForeground(grigioTesto); btnRispondi.setBorderPainted(false); btnRispondi.setContentAreaFilled(false); btnRispondi.setCursor(new Cursor(Cursor.HAND_CURSOR)); btnRispondi.addActionListener(ev -> { casellaScrittura.setText("@" + postit.getAutore().getNickname() + " "); casellaScrittura.requestFocus(); });
                JPanel barraBottoniCommento = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); barraBottoniCommento.setBackground(sfondoSecondario); barraBottoniCommento.add(btnLikeC); barraBottoniCommento.add(btnRispondi);
                cartoncino.add(intestazioneC, BorderLayout.NORTH); cartoncino.add(testoC, BorderLayout.CENTER); cartoncino.add(barraBottoniCommento, BorderLayout.SOUTH); pannelloDeiPostIt.add(cartoncino); pannelloDeiPostIt.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            pannelloDeiPostIt.revalidate(); pannelloDeiPostIt.repaint();
        };

        aggiornaLaTasca.run();
        btnInvia.addActionListener(e -> {
            String testoScritto = casellaScrittura.getText().trim();
            if (!testoScritto.isEmpty()) {
                GestoreDatabase.getInstance().salvaCommento(m.getId(), new Commento(utenteAttuale, testoScritto));
                if (!m.getAutore().getNickname().equals(utenteAttuale.getNickname())) GestoreDatabase.getInstance().salvaNotifica(new Notifica(m.getAutore().getNickname(), utenteAttuale.getNickname() + ": ha commentato il tuo Tweet."));
                casellaScrittura.setText(""); aggiornaLaTasca.run(); scatola.revalidate();
            }
        });
        scriviCommento.add(casellaScrittura, BorderLayout.CENTER); scriviCommento.add(btnInvia, BorderLayout.EAST);
        tascaScomparsa.add(pannelloDeiPostIt, BorderLayout.CENTER); tascaScomparsa.add(scriviCommento, BorderLayout.SOUTH);
        scatola.add(zonaIntestazione, BorderLayout.NORTH); scatola.add(centroDati, BorderLayout.CENTER); scatola.add(tascaScomparsa, BorderLayout.SOUTH);
        return scatola;
    }

    private void caricaVecchiMessaggi() {
        pannelloHomeMessaggi.removeAll();
        pannelloProfiloMessaggi.removeAll();

        java.util.List scatolaGrezza = GestoreDatabase.getInstance().caricaTuttiIMessaggi();
        for (Object obj : scatolaGrezza) {
            Messaggio m = (Messaggio) obj;
            pannelloHomeMessaggi.add(creaPannelloTweet(m));
            pannelloHomeMessaggi.add(Box.createRigidArea(new Dimension(0, 15)));

            if (m.getAutore().getNickname().equals(utenteAttuale.getNickname())) {
                pannelloProfiloMessaggi.add(creaPannelloTweet(m));
                pannelloProfiloMessaggi.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        }
        pannelloHomeMessaggi.revalidate(); pannelloHomeMessaggi.repaint();
        pannelloProfiloMessaggi.revalidate(); pannelloProfiloMessaggi.repaint();
    }

    private void caricaMessaggiSalvati() {
        pannelloSalvatiMessaggi.removeAll();
        java.util.List salvati = GestoreDatabase.getInstance().caricaMessaggiSalvatiDi(utenteAttuale.getNickname());
        if (salvati.isEmpty()) {
            JLabel vuoto = new JLabel("Non hai ancora salvato nessun Tweet. Usa il segnalibro per salvarli!");
            vuoto.setFont(fontMenu); vuoto.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            pannelloSalvatiMessaggi.add(vuoto);
        } else {
            for (Object obj : salvati) {
                Messaggio m = (Messaggio) obj;
                pannelloSalvatiMessaggi.add(creaPannelloTweet(m));
                pannelloSalvatiMessaggi.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        }
        pannelloSalvatiMessaggi.revalidate(); pannelloSalvatiMessaggi.repaint();
    }

    // =======================================================
    // COSTRUTTORI BOTTONI
    // =======================================================

    // FABBRICA 1 (Con Icona per il Menu!)
    private JButton creaBottoneMenu(String testo, Icon icona) {
        JButton b = new JButton(testo) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) g2.setColor(bordoGrigio); else g2.setColor(sfondoApp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30); super.paintComponent(g); g2.dispose();
            }
        };
        b.setIcon(icona);
        b.setIconTextGap(15);
        b.setForeground(Color.BLACK); b.setFont(fontMenu); b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); return b;
    }

    // FABBRICA 2 (Senza Icona, di riserva)
    private JButton creaBottoneMenu(String testo) {
        JButton b = new JButton(testo) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) g2.setColor(bordoGrigio); else g2.setColor(sfondoApp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30); super.paintComponent(g); g2.dispose();
            }
        };
        b.setForeground(Color.BLACK); b.setFont(fontMenu); b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20)); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); return b;
    }

    private JButton creaBottoneLogout(String testo, Icon icona) {
        JButton b = new JButton(testo) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) g2.setColor(new Color(255, 235, 238)); else g2.setColor(sfondoApp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30); super.paintComponent(g); g2.dispose();
            }
        };
        b.setIcon(icona);
        b.setIconTextGap(15);
        b.setForeground(new Color(224, 36, 94)); b.setFont(fontMenu); b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); return b;
    }

    private JButton creaBottoneLogout(String testo) {
        JButton b = new JButton(testo) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) g2.setColor(new Color(255, 235, 238)); else g2.setColor(sfondoApp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30); super.paintComponent(g); g2.dispose();
            }
        };
        b.setForeground(new Color(224, 36, 94)); b.setFont(fontMenu); b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20)); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); return b;
    }

    private JButton creaBottonePrimario(String testo) {
        JButton b = new JButton(testo) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bluPrimario); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30); super.paintComponent(g); g2.dispose();
            }
        };
        b.setForeground(Color.WHITE); b.setFont(new Font("SansSerif", Font.BOLD, 15)); b.setFocusPainted(false); b.setContentAreaFilled(false); b.setBorderPainted(false); b.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25)); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); return b;
    }

    private JButton creaBottoneSecondario(String testo) {
        JButton b = new JButton(testo) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) g2.setColor(bordoGrigio); else g2.setColor(sfondoApp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30); super.paintComponent(g); g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bordoGrigio.darker()); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30); g2.dispose();
            }
        };
        b.setForeground(bluPrimario); b.setFont(new Font("SansSerif", Font.BOLD, 15)); b.setFocusPainted(false); b.setContentAreaFilled(false); b.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25)); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); return b;
    }

    private class BordoCurvoTondo implements Border {
        public Insets getBorderInsets(Component c) { return new Insets(20, 20, 20, 20); } public boolean isBorderOpaque() { return false; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) { Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g2.setColor(bordoGrigio); g2.drawRoundRect(x, y, width - 1, height - 1, 30, 30); g2.dispose(); }
    }

    private class BordoCurvoPiccolo implements Border {
        public Insets getBorderInsets(Component c) { return new Insets(10, 15, 10, 15); } public boolean isBorderOpaque() { return false; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) { Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g2.setColor(bordoGrigio); g2.drawRoundRect(x, y, width - 1, height - 1, 20, 20); g2.dispose(); }
    }

    // =================================================================
    // IL ROBOTTINO DISEGNATORE PER IL MENU (PUNTI 3 E 4) 🖍️
    // =================================================================
    private class IconaMenu implements Icon {
        private String t; private Color c; private int s;

        public IconaMenu(String t, Color c) { this(t,c,28); }
        public IconaMenu(String t, Color c, int s) { this.t=t; this.c=c; this.s=s; }

        @Override public int getIconWidth() { return s; }
        @Override public int getIconHeight() { return s; }

        @Override public void paintIcon(Component comp, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // La magia per rimpicciolire/ingrandire l'icona automaticamente!
            g2.translate(x, y);
            double scale = (double)s / 28.0;
            g2.scale(scale, scale);

            g2.setColor(c); g2.setStroke(new BasicStroke(2));
            int cx = 14; int cy = 14;

            switch(t) {
                case "HOME":
                    int[] hx = {4, cx, 24}; int[] hy = {14, 4, 14};
                    g2.drawPolyline(hx, hy, 3); g2.drawRect(8, 14, 12, 10); break;
                case "ESPLORA":
                    g2.drawLine(10, 6, 8, 22); g2.drawLine(18, 6, 16, 22);
                    g2.drawLine(6, 12, 22, 12); g2.drawLine(4, 18, 20, 18); break;
                case "NOTIFICHE": // La Campana! 🔔
                    g2.drawArc(6, 4, 16, 16, 0, 180);
                    g2.drawLine(6, 12, 6, 20); g2.drawLine(22, 12, 22, 20);
                    g2.drawLine(4, 20, 24, 20); g2.drawArc(cx-3, 20, 6, 4, 180, 180); break;
                case "MESSAGGI":
                    g2.drawRoundRect(4, 8, 20, 14, 2, 2);
                    g2.drawLine(4, 8, cx, 15); g2.drawLine(24, 8, cx, 15); break;
                case "SALVATI": // Il Segnalibro
                    g2.drawRect(8, 4, 12, 20);
                    int[] sx = {8, cx, 20}; int[] sy = {24, 18, 24};
                    g2.setColor(sfondoApp); g2.fillPolygon(sx, sy, 3);
                    g2.setColor(c); g2.drawLine(8, 24, cx, 18); g2.drawLine(20, 24, cx, 18); break;
                case "RICERCA": // La Lente! 🔍
                    g2.drawOval(6, 6, 12, 12); g2.drawLine(15, 15, 22, 22); break;
                case "IMPOSTAZIONI":
                    g2.drawOval(8, 8, 12, 12);
                    g2.drawLine(cx, 4, cx, 24); g2.drawLine(4, cy, 24, cy);
                    g2.drawLine(7, 7, 21, 21); g2.drawLine(7, 21, 21, 7);
                    g2.setColor(sfondoApp); g2.fillOval(8, 8, 12, 12);
                    g2.setColor(c); g2.drawOval(8, 8, 12, 12); g2.drawOval(cx-2, cy-2, 4, 4); break;
                case "LOGOUT":
                    g2.drawRect(6, 4, 10, 20);
                    g2.drawLine(12, 14, 24, 14);
                    g2.drawLine(20, 10, 24, 14); g2.drawLine(20, 18, 24, 14); break;
                case "IMMAGINE_MINI":
                    g2.drawRect(4, 6, 20, 16); g2.drawOval(8, 9, 4, 4);
                    int[] px = {4, 12, 16, 24}; int[] py = {22, 14, 18, 12};
                    g2.drawPolyline(px, py, 4); break;
                case "EMOJI_MINI":
                    g2.drawOval(4, 4, 20, 20); g2.drawOval(9, 10, 2, 2); g2.drawOval(17, 10, 2, 2);
                    g2.drawArc(9, 14, 10, 6, 0, -180); break;
            }
            g2.dispose();
        }
    }
}