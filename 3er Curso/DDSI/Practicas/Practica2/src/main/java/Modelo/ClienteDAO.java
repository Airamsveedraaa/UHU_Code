/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import org.hibernate.Session;

/**
 * Clase Cliente generada automaticamente para hibernate y poder usarla contra
 * la BD
 *
 * @author Airam
 */

public class ClienteDAO {

  public void insertarCliente(Session sesion, Cliente cliente){
      sesion.persist(cliente);
  }
}
