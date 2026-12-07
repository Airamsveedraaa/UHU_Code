/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica9;

import TornoRemoto.TornoRemoto;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 *
 * @author Airam
 */
public class Torno extends UnicastRemoteObject implements TornoRemoto {

    private boolean[] Tornos = new boolean[3];
    ReentrantLock mutex = new ReentrantLock();
    Condition colaNormal = mutex.newCondition();
    Condition colaEspecial = mutex.newCondition();
    private Random r = new Random(System.currentTimeMillis());
    private int tornosEsperando = 0;
    private MiCanvas cv;

    public Torno(MiCanvas cv) throws RemoteException {
        for (int i = 0; i < Tornos.length; i++) {
            Tornos[i] = true;

        }
        this.cv = cv;
    }

    public int entraNormal(int id) throws InterruptedException,RemoteException {

        int cual = 0;
        mutex.lock();
        try {
            cv.llegaNormal(new Elemento(id,'N'));
            while (!Tornos[0] && !Tornos[1] && !Tornos[2]) {

                colaNormal.await();
            }
            ArrayList<Integer> libres = new ArrayList<>();
            for (int i = 0; i < Tornos.length; i++) {
                if (Tornos[i]) {
                    libres.add(i);
                }

            }
            int torno = r.nextInt(libres.size());
            cual = libres.get(torno);
            Tornos[cual] = false;
            cv.entraNormal(new Elemento(id,'N'),cual);
            return cual;

        } finally {
            mutex.unlock();
        }
    }

    public void saleNormal(int id, int cual) throws RemoteException {

        mutex.lock();
        try {
            Tornos[cual] = true;
            cv.saleNormal(new Elemento(id,'N'),cual);
            if (Tornos[1] && (Tornos[0] || Tornos[2]) && tornosEsperando > 0) {
                colaEspecial.signal();
            } else {
                colaNormal.signal();
            }
        } finally {
            mutex.unlock();
        }

    }

    public int entraEspecial(int id) throws InterruptedException {

        mutex.lock();
        int lateral = 0;
        try {
            cv.llegaEspecial(new Elemento(id,'E'));
            tornosEsperando++;
            while (!(Tornos[1] && (Tornos[0] || Tornos[2]))) {
                colaEspecial.await();
            }
            tornosEsperando--;
            if (Tornos[0]) {
                Tornos[0] = false;
                Tornos[1] = false;
                lateral = 0;
            } else {
                Tornos[1] = false;
                Tornos[2] = false;
                lateral = 2;
            }
            cv.entraEspecial(new Elemento(id,'E'),lateral);
            return lateral;

        } finally {
            mutex.unlock();
        }

    }

    public void saleEspecial(int id, int lateral) {

        mutex.lock();
        try {

            Tornos[1] = true;
            Tornos[lateral] = true;
            cv.saleEspecial(new Elemento(id,'E'),lateral);
            if (tornosEsperando > 0) {
                colaEspecial.signal();
            } else {
                colaNormal.signal();
            }
            colaNormal.signal();

        } finally {
            mutex.unlock();
        }

    }

}
