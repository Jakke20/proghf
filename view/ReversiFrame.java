package view;

import model.JatekMotor;
import model.Tabla;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeEvent;

public class ReversiFrame extends JFrame implements PropertyChangeListener{
    private JatekMotor motor;
    private JLabel statusLabel;
    private JLabel scoreLabel;

    public ReversiFrame(JatekMotor motor) {
        this.motor = motor;
        motor.addPropertyChangeListener(this);

        setTitle("Reversi Othello");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Játéktábla hozzáadása a CENTER pozícióra
        TablaPanel tablaPanel = new TablaPanel(motor);
        tablaPanel.setPreferredSize(new Dimension(500, 500));
        add(tablaPanel, BorderLayout.CENTER);

        // Állapotjelző panel
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BorderLayout());

        // Fő üzenet/soron lévő játékos
        statusLabel = new JLabel(motor.getUzenet(), JLabel.CENTER);
        statusLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));
        statusPanel.add(statusLabel, BorderLayout.NORTH);

        // Pontszám
        scoreLabel = new JLabel("", JLabel.CENTER);
        scoreLabel.setFont(new Font("Times new Roman", Font.PLAIN, 14));
        statusPanel.add(scoreLabel, BorderLayout.SOUTH);
        
        add(statusPanel, BorderLayout.NORTH);

        pack();
        setLocationRelativeTo(null); // Középre helyezés
        setVisible(true);
        
        motor.kezdoAllapotMegjelenitese();; // Kezdő állapot megjelenítése
    }

    // Frissítés a Model változásakor
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // Pontszámok frissítése
        int psz1 = motor.getTabla().szamol(Tabla.FEKETE);
        int psz2 = motor.getTabla().szamol(Tabla.FEHER);
        
        String scoreText = "Pontszám: " + motor.getJatekos1().getNev() + " (B): " + psz1 + 
                           " | " + motor.getJatekos2().getNev() + " (W): " + psz2;
        scoreLabel.setText(scoreText);
        
        // Üzenet frissítése
        statusLabel.setText(motor.getUzenet());
    }
}