package main;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import model.JatekMotor;
import view.ReversiFrame;

// Main osztály a Reversi-t mint alkalmazást indítja
public class Main {
    public static void main(String[] args) {
        // Játékos nevek bekérése grafikus ablakon (JOptionPane)
        String nev1 = JOptionPane.showInputDialog(null,
            "Add meg az első játékos nevét (B):",
            "Játékos név",
            JOptionPane.QUESTION_MESSAGE);
        
        String nev2 = JOptionPane.showInputDialog(null,
            "Add meg a második játékos nevét (W):", 
            "Játékos név", 
            JOptionPane.QUESTION_MESSAGE);

        // Alapértelmezett nevek beállítása, ha a felhasználó üresen hagyja/mégse-t nyom
        if (nev1 == null || nev1.trim().isEmpty()) nev1 = "Fekete Játékos";
        if (nev2 == null || nev2.trim().isEmpty()) nev2 = "Fehér Játékos";

        // Játék logikai motor létrehozása
        final JatekMotor motor = new JatekMotor(nev1, nev2);

        // A GUI indítása a Swing eseménykezelő szálon
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new ReversiFrame(motor);
            }
        });
    }
}