/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package TornoRemoto;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 *
 * @author Airam
 */
public interface TornoRemoto extends Remote{

    void saleNormal(int id,int cual) throws RemoteException;

    int entraNormal(int id) throws InterruptedException, RemoteException;
    
}
