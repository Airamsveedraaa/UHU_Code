/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package chicoremoto;

import TornoRemoto.TornoRemoto;
import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.Random;

/**
 *
 * @author Airam
 */
public class ChicoRemoto {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws NotBoundException, MalformedURLException, RemoteException, InterruptedException {
        // TODO code application logic here
        Random r = new Random(System.currentTimeMillis());
        TornoRemoto t = (TornoRemoto) Naming.lookup("rmi://localhost:2026/Tornos");
        System.out.println("Soy el cliente REMOTO con id " + -1 + " y voy a entrar");
        int cual = t.entraNormal(-1);
        Thread.sleep(r.nextInt(3000, 5001));
        t.saleNormal(-1, cual);
        System.out.println("Soy el cliente REMOTO con id " + -1 + " y me voy");

    }

}
