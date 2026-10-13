/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package Aplicacion;

import Config.HibernateUtil;
import Modelo.Aventura;
import Modelo.Cliente;
import Modelo.Guia;
import java.util.List;
import org.hibernate.query.Query;
import java.util.Scanner;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author Airam
 */
public class Practica1 {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        int opcion = 0;
        do {
            menu();
            opcion = scanner.nextInt();
            Session sesion = null;
            Transaction tr = null;
            switch (opcion) {
                case 1:
                    try {
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();
                        Query<Guia> consultaHQL = sesion.createQuery("FROM Guia g", Guia.class);
                        List<Guia> guias = consultaHQL.getResultList();
                        System.out.println("Guias: ");

                        for (int i = 0; i < guias.size(); i++) {
                            System.out.println("\n" + guias.get(i) + "\n");
                        }
                        tr.commit();
                    } catch (Exception e) {
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la consulta" + e.getMessage());
                    } finally {
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;
                case 2:
                    try {

                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();
                        Query<Guia> consultaSQL = sesion.createNativeQuery("SELECT * FROM GUIA g", Guia.class);
                        List<Guia> guias = consultaSQL.getResultList();
                        System.out.println("Guias: a");
                        for (int i = 0; i < guias.size(); i++) {
                            System.out.println("\n" + guias.get(i) + "\n");

                        }
                    } catch (Exception e) {
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la Query " + e.getMessage());
                    } finally {
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;

                case 3:
                    try {
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();
                        Query<Guia> consultaNombrada = sesion.createNamedQuery("Guia.findAll", Guia.class);
                        List<Guia> guias = consultaNombrada.getResultList();
                        System.out.println("Guias: ");
                        for (int i = 0; i < guias.size(); i++) {
                            System.out.println("\n" + guias.get(i) + "\n");

                        }
                    } catch (Exception e) {
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la Query" + e.getMessage());
                    } finally {
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;

                case 4:
                    try {
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();
                        Query<Object[]> consulta = sesion.createNativeQuery("SELECT g.nombre, g.telefono FROM GUIA g ", Object[].class);
                        List<Object[]> guias = consulta.getResultList();
                        for (int i = 0; i < guias.size(); i++) {
                            Object[] tupla = guias.get(i);
                            System.out.println(tupla[0] + "\t" + tupla[1]);

                        }
                        tr.commit();
                    } catch (Exception e) {
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la Query" + e.getMessage());
                    } finally {
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;
                    
                case 5:
                    try{
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();
                        
                        String tipo=null;
                        Scanner scannerMetodo = new Scanner(System.in);
                        System.out.println("Dime el tipo de aventuras a mostrar: ");
                        tipo = scannerMetodo.nextLine();
                        Query<Object[]> consulta = sesion.createNativeQuery("SELECT a.nombre,a.dificultad FROM AVENTURA a WHERE a.tipo= :tipo",Object[].class);
                        consulta.setParameter("tipo",tipo);
                        List<Object[]> aventuras = consulta.getResultList();
                        for (int i = 0; i < aventuras.size(); i++) {
                            Object[] tupla = aventuras.get(i);
                            System.out.println(tupla[0] + "\t" + tupla[1]);
                            
                        }
                        tr.commit();
                        
                    }catch(Exception e){
                        if(tr != null) tr.rollback();
                        System.out.println("Error en la Query" + e.getMessage());
                    }finally{
                        if(sesion != null) sesion.close();
                    }

            }
        } while (opcion != 0);

    }

    public static SessionFactory conectarBD() {
        try {
// Se obtiene la SessionFactory definida en HibernateUtil
            SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
            System.out.println("Hibernate inicializado correctamente");
            return sessionFactory;
        } catch (ExceptionInInitializerError e) {
            Throwable cause = e.getCause();
            System.out.println("Error al inicializar Hibernate. Revise el fichero .cfg.xml: " + cause.getMessage());
            throw e;
        }

    }

    public static void menu() {
        System.out.println("Querys disponibles: ");
        System.out.println("\n1.- Informacion Guias (HQL)");
        System.out.println("\n2.- Informacion Guias (SQL Nativo)");
        System.out.println("\n3.- Informacion Guias (Named Query");
        System.out.println("\n4.- Nombre y tlf de los Guias");
        System.out.println("\n5.- Nombre y dificultad de Aventuras de un tipo");
        System.out.println("\n6.- Nombre y apellidos de un guia por tlf");
        System.out.println("\n7.- Informacion de aventura por nombre");
        System.out.println("\n8.- Turnos de una aventura por capacidad minima");
        System.out.println("\n9.- Informacion de reservas por estado (HQL)");
        System.out.println("\n10.- Informacion de clientes por idioma preferido (SQL Nativo)");
        System.out.println("\nElige opcion: ");
    }
}
