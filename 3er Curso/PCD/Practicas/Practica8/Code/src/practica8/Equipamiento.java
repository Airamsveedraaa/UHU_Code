/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package practica8;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 *
 * @author Airam
 */
public class Equipamiento {

    private ReentrantLock mutex = new ReentrantLock();
    private Condition colaBotasE = mutex.newCondition();
    private Condition colaBotasT = mutex.newCondition();
    private Condition colaTraje = mutex.newCondition();
    private Condition colaEsquis = mutex.newCondition();
    private Condition colaTabla = mutex.newCondition();
    private int esperaBotasE = 0;
    private int esperaBotasT = 0;
    private int clientesBotas = 0;
    private int clientesTraje = 0;
    private int clientesEsquis = 0;
    private int clientesTabla = 0;
    private MiCanvas cv;

    public Equipamiento(MiCanvas cv) {

        this.cv = cv;
    }

    public void entraBotasE(int id) throws InterruptedException {

        mutex.lock();
        try {
            esperaBotasE++;
            cv.llegaBotasE(new Elemento(id,'E'));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
            while (clientesBotas == 2) {

                colaBotasE.await();
            }
            esperaBotasE--;
            clientesBotas++;
            cv.entraBotasE(new Elemento(id,'E'));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
        } finally {
            mutex.unlock();
        }

    }

    public void saleBotasE(int id) {

        mutex.lock();
        try {
            clientesBotas--;
            cv.saleBotasE(new Elemento(id,'E'));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
            if (esperaBotasE > esperaBotasT) {
                colaBotasE.signal();
            } else if (esperaBotasE == esperaBotasT) {
                colaBotasE.signal();
                //en caso de empate voy a optar por dejar pasar esquis
            } else {
                colaBotasT.signal();
            }

        } finally {
            mutex.unlock();
        }

    }

    public void entraBotasT(int id) throws InterruptedException {

        mutex.lock();
        try {
            esperaBotasT++;
            cv.llegaBotasT(new Elemento(id,'T'));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
            while (clientesBotas == 2) {
                colaBotasT.await();
            }
            esperaBotasT--;
            clientesBotas++;
            cv.entraBotasT(new Elemento(id,'T'));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
        } finally {
            mutex.unlock();
        }

    }

    public void saleBotasT(int id) {
        mutex.lock();
        try {
            clientesBotas--;
            cv.saleBotasT(new Elemento(id,'T'));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
            if (esperaBotasE > esperaBotasT) {
                colaBotasE.signal();
            } else if (esperaBotasE == esperaBotasT) {
                colaBotasE.signal();
                //en caso de empate voy a optar por dejar pasar esquis
            } else {
                colaBotasT.signal();
            }

        } finally {
            mutex.unlock();
        }

    }

    public void entraTraje(int id, char tipo) throws InterruptedException {

        mutex.lock();
        try {
            while (clientesTraje == 2) {
                colaTraje.await();
            }
            clientesTraje++;
            cv.entraTraje(new Elemento(id,tipo));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
        } finally {
            mutex.unlock();
        }

    }

    public void saleTraje(int id,char tipo) {

        mutex.lock();
        try {
            clientesTraje--;
            cv.saleTraje(new Elemento(id,tipo));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
            colaTraje.signal();
        } finally {
            mutex.unlock();
        }

    }

    public void entraEsqui(int id) throws InterruptedException {

        mutex.lock();
        try {
            while (clientesEsquis == 2) {
                colaEsquis.await();
            }
            clientesEsquis++;
            cv.entraEsquis(new Elemento(id,'E'));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
        } finally {
            mutex.unlock();
        }

    }

    public void saleEsqui(int id) {

        mutex.lock();
        try {
            clientesEsquis--;
            cv.saleEsquis(new Elemento(id,'E'));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
            colaEsquis.signal();
        } finally {
            mutex.unlock();
        }

    }

    public void entraTabla(int id) throws InterruptedException {

        mutex.lock();
        try {
            while (clientesTabla == 2) {
                colaTabla.await();
            }
            clientesTabla++;
            cv.entraTabla(new Elemento(id,'T'));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
        } finally {
            mutex.unlock();
        }

    }

    public void saleTabla(int id) {

        mutex.lock();
        try {
            clientesTabla--;
            cv.saleTabla(new Elemento(id,'T'));
            System.out.println("TIENDA: CLIENTES ESQUIS ESPERANDO: " + esperaBotasE
                    + "\nCLIENTES TABLA ESPERANDO: " + esperaBotasT
                    + "\nCLIENTES EN COGIENDO BOTAS: " + clientesBotas
                    + "\nCLIENTES EN COGIENDO TRAJE: " + clientesTraje
                    + "\nCLIENTES EN COGIENDO ESQUIS: " + clientesEsquis
                    + "\nCLIENTES COGIENDO TABLA: " + clientesTabla);
            colaTabla.signal();
        } finally {
            mutex.unlock();
        }

    }

}
