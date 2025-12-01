package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.beans.PropertyChangeEvent;

import model.JatekMotor;
import model.Tabla;

// ReversiFrame a fő ablakot reprezentáló JFrame osztály
public class ReversiFrame extends JFrame implements PropertyChangeListener{
    private JatekMotor motor; // Referencia modelre
    private JLabel statusLabel; // A soron lévő játékost és az üzeneteket megjelenítő felirat
    private JLabel scoreLabel; // A játékosok aktuális pontszámát megjelenítő felirat
    private TablaPanel tablaPanel; // A tábla grafikus megjelenítésére szolgáló panel

    // Konstruktor Beállítja az ablakot és a komponenseket
    public ReversiFrame(JatekMotor motor) {
        this.motor = motor;

        // Feliratkozás a Model állapotváltozásaira. Ha a Model meghívja a firePropertyChange()-t, 
        // a propertyChange() metódus lefut ebben az osztályban is.
        motor.addPropertyChangeListener(this);

        // Alapvető Ablak Beállítások
        setTitle("Reversi Othello"); // Ablak címe/neve
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Bezárja a programot, ha az ablakot bezárják
        setLayout(new BorderLayout()); // A fő elrendezést BorderLayout-ra állítja

        // Menü létrehozása a mentéshez és betöltéshez
        JMenuBar menuBar = new JMenuBar();
        JMenu fajlMenu = new JMenu("Fájl");
        
        // Mentés és betöltés menüpontok
        JMenuItem mentesItem = new JMenuItem("Mentés");
        mentesItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mentesFuttatasa(); // mentés metódus meghívása
            }
        });
        JMenuItem betoltesItem = new JMenuItem("Betöltés");
        betoltesItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                betoltesFuttatasa(); // betöltés metódus meghívása
            }
        });

        //hozzáadás a fájl menühöz
        fajlMenu.add(mentesItem);
        fajlMenu.add(betoltesItem);
        menuBar.add(fajlMenu);
        setJMenuBar(menuBar);

        // Játéktábla hozzáadása a CENTER pozícióra
        tablaPanel = new TablaPanel(motor);
        tablaPanel.setPreferredSize(new Dimension(500, 500)); // Beállítja az ajánlott méretet
        add(tablaPanel, BorderLayout.CENTER); // Hozzáadja az ablak közepéhez

        // Állapotjelző panel
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BorderLayout());

        // Fő üzenet/soron lévő játékos felirat (NORTH statusPanel-en)
        statusLabel = new JLabel(motor.getUzenet(), JLabel.CENTER);
        statusLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));
        statusPanel.add(statusLabel, BorderLayout.NORTH);

        // Pontszám felirat (SOUTH statusPanel-en)
        scoreLabel = new JLabel("", JLabel.CENTER); // Kezdetben üresen hagyjuk
        scoreLabel.setFont(new Font("Times new Roman", Font.PLAIN, 14));
        statusPanel.add(scoreLabel, BorderLayout.SOUTH);
        
        // Az állapotjelző panelt hozzáadjuk a fő ablak tetejéhez
        add(statusPanel, BorderLayout.NORTH);

        pack(); // Összepakolja a komponenseket a preferált méretük alapján
        setLocationRelativeTo(null); // Középre helyezi az ablakot a képernyőn
        setVisible(true); // Láthatóvá teszi az ablakot
        
        motor.kezdoAllapotMegjelenitese();; // Kezdő állapot megjelenítése
    }

    // Mentés kezelése
    private void mentesFuttatasa() {
        JFileChooser fileChooser = new JFileChooser(); // Fájl választó létrehozása
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile(); // Kiválasztott fájl
            try {
                motor.mentes(file); // Mentés meghívása a Model-ben
                JOptionPane.showMessageDialog(this, "Sikeres mentés!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hiba a mentés során: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    // Betöltés kezelése
    private void betoltesFuttatasa() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                // 1. Betöltjük az új motort
                JatekMotor ujMotor = JatekMotor.betoltes(file);
                
                // 2. Kicseréljük a referenciát a Frame-ben
                this.motor = ujMotor;
                
                // 3. Újra feliratkozunk a Frame-el
                this.motor.addPropertyChangeListener(this);
                
                // 4. Frissítjük a TablaPanelt az új motorral
                tablaPanel.setMotor(ujMotor);
                
                // 5. Frissítjük a GUI-t manuálisan az új adatokkal
                motor.kezdoAllapotMegjelenitese();
                
                JOptionPane.showMessageDialog(this, "Sikeres betöltés!");
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hiba a betöltés során: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    // A PropertyChangeListener interfész implementációja, frissítés a Model változásakor
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // Pontszámok frissítése
        int psz1 = motor.getTabla().szamol(Tabla.FEKETE);
        int psz2 = motor.getTabla().szamol(Tabla.FEHER);
        
        // A pontszám szövege
        String scoreText = "Pontszám: " + motor.getJatekos1().getNev() + " (B): " + psz1 + 
        " | " + motor.getJatekos2().getNev() + " (W): " + psz2;
        scoreLabel.setText(scoreText);
        
        // Lekérdezi a Modelből a játék aktuális üzenetét (pl. "Fekete következik", "Játék Vége")
        statusLabel.setText(motor.getUzenet()); // Frissíti a fő üzenet feliratot
    }
}