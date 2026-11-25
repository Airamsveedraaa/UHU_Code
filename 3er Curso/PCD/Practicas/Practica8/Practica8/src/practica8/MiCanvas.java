/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica8;

import java.awt.Canvas;
import java.awt.Color;
import java.util.ArrayList;

/**
 *
 * @author Airam
 */
public class MiCanvas extends Canvas {

    private ArrayList<Elemento> colaBotasE = new ArrayList<>();
    private ArrayList<Elemento> colaBotasT = new ArrayList<>();
    private ArrayList<Elemento> colaBotas = new ArrayList<>();
    private ArrayList<Elemento> colaTraje = new ArrayList<>();
    private ArrayList<Elemento> colaEsquis = new ArrayList<>();
    private ArrayList<Elemento> colaTablas = new ArrayList<>();

    public MiCanvas() {
        this.setBackground(Color.CYAN);
    }

    void llegaBotasE(Elemento e) {

        colaBotasE.add(e);
        repaint();

    }

    void entraBotasE(Elemento e) {

        colaBotasE.remove(e);
        colaBotas.add(e);
        repaint();

    }

    void llegaBotasT(Elemento e) {

        colaBotasT.add(e);
        repaint();

    }

    void entraBotasT(Elemento e) {

        colaBotasT.remove(e);
        colaBotas.add(e);
        repaint();
    }

    void saleBotasT(Elemento e) {

        colaBotas.remove(e);
        repaint();
    }

    void saleBotasE(Elemento e) {

        colaBotas.remove(e);
        repaint();
    }

    void entraTraje(Elemento e) {

        colaTraje.add(e);
        repaint();
    }

    void saleTraje(Elemento e) {

        colaTraje.remove(e);
        repaint();
    }

    void entraTabla(Elemento e) {
        colaTablas.add(e);
        repaint();
    }

    void saleTabla(Elemento e) {
        colaTablas.remove(e);
        repaint();
    }

    void entraEsquis(Elemento e) {
        colaEsquis.add(e);
        repaint();
    }

    void saleEsquis(Elemento e) {
        colaEsquis.remove(e);
        repaint();
    }

}
