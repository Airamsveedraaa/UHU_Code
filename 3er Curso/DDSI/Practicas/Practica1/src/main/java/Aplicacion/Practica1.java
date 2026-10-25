/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package Aplicacion;

import Config.HibernateUtil;
import Modelo.Aventura;
import Modelo.Cliente;
import Modelo.Guia;
import Modelo.Reserva;
import Modelo.Turno;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import org.hibernate.query.Query;
import java.util.Scanner;
import java.util.Set;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.NativeQuery;

/**
 * Clase principal que hace uso de los Modelos de la BD y los usa contra la BD
 * junto a una sesión y transacción
 *
 * @author Airam
 */
public class Practica1 {
    
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        int opcion = 0;
        do {
            //Invocar mostrar menu y registrar opcion
            menu();
            opcion = Integer.parseInt(sc.nextLine());

            //Inicializar sesion y transaccion
            Session sesion = null;
            Transaction tr = null;

            //Cases del menu
            switch (opcion) {
                case 1:
                    //Intentar abrir sesion y transaccion y hacer la query
                    try {
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();
                        Query<Guia> consultaHQL = sesion.createQuery("FROM Guia g", Guia.class);
                        List<Guia> guias = consultaHQL.getResultList();
                        mostrarGuias(guias); //para cases 1,2,3 -> muestra todos los guias
                        tr.commit(); //commit al acabar
                    } catch (Exception e) {
                        //Si falla rollback y mostramos error
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la consulta" + e.getMessage());
                    } finally {
                        //Siempre al acabar, acabe como acabe cierro sesion
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;
                case 2:
                    //Intentar abrir sesion y transaccion y hacer la query
                    try {

                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();
                        Query<Guia> consultaSQL = sesion.createNativeQuery("SELECT * FROM GUIA g", Guia.class);
                        List<Guia> guias = consultaSQL.getResultList();
                        mostrarGuias(guias);//para cases 1,2,3 -> muestra todos los guias

                        tr.commit();//commit al acabar
                    } catch (Exception e) {
                        //Si falla rollback y mostramos error
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la Query " + e.getMessage());
                    } finally {
                        //Siempre al acabar, acabe como acabe cierro sesion
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;

                case 3:
                    //Intentar abrir sesion y transaccion y hacer la query
                    try {
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();
                        Query<Guia> consultaNombrada = sesion.createNamedQuery("Guia.findAll", Guia.class);
                        List<Guia> guias = consultaNombrada.getResultList();
                        mostrarGuias(guias);//para cases 1,2,3 -> muestra todos los guias

                        tr.commit();//commit al acabar
                    } catch (Exception e) {
                        //Si falla rollback y mostramos error
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la Query" + e.getMessage());
                    } finally {
                        //Siempre al acabar, acabe como acabe cierro sesion
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;

                case 4:
                    //Intentar abrir sesion y transaccion y hacer la query
                    try {
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();
                        Query<Object[]> consulta = sesion.createNativeQuery("SELECT g.nombre, g.telefono FROM GUIA g ", Object[].class);
                        List<Object[]> guias = consulta.getResultList();
                        for (int i = 0; i < guias.size(); i++) {
                            Object[] tupla = guias.get(i);
                            System.out.println(tupla[0] + "\t" + tupla[1]);

                        }
                        tr.commit();//commit al acabar
                    } catch (Exception e) {
                        //Si falla rollback y mostramos error
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la Query" + e.getMessage());
                    } finally {
                        //Siempre al acabar, acabe como acabe cierro sesion
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;

                case 5:
                    //Intentar abrir sesion y transaccion y hacer la query
                    try {
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String tipo = null;
                        System.out.println("Dime el tipo de aventuras a mostrar: ");
                        tipo = sc.nextLine();
                        Query<Object[]> consulta = sesion.createNativeQuery("SELECT a.nombre,a.dificultad FROM AVENTURA a WHERE a.tipo= :tipo", Object[].class);
                        consulta.setParameter("tipo", tipo);
                        List<Object[]> aventuras = consulta.getResultList();
                        for (int i = 0; i < aventuras.size(); i++) {
                            Object[] tupla = aventuras.get(i);
                            System.out.println(tupla[0] + "\t" + tupla[1]);

                        }
                        tr.commit();//commit al acabar

                    } catch (Exception e) {
                        //Si falla rollback y mostramos error
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la Query" + e.getMessage());
                    } finally {
                        //Siempre al acabar, acabe como acabe cierro sesion
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;

                case 6:
                    //Intentar abrir sesion y transaccion y hacer la query
                    try {
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();
                        String tlf = null;
                        System.out.println("Tlf del guia a buscar en la BD: ");
                        tlf = sc.nextLine();

                        Query<Object[]> consulta = sesion.createNativeQuery("SELECT g.nombre, g.apellidos FROM GUIA g WHERE TELEFONO= :telefono", Object[].class);
                        consulta.setParameter("telefono", tlf);
                        List<Object[]> guias = consulta.getResultList();
                        for (int i = 0; i < guias.size(); i++) {
                            Object[] tupla = guias.get(i);
                            System.out.println(tupla[0] + " , " + tupla[1]);

                        }
                        tr.commit();//commit al acabar

                    } catch (Exception e) {
                        //Si falla rollback y mostramos error
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la Query " + e.getMessage());
                    } finally {
                        //Siempre al acabar, acabe como acabe cierro sesion
                        if (sesion != null) {
                            sesion.close();
                        }

                    }
                    break;

                case 7:
                    //Intentar abrir sesion y transaccion y hacer la query
                    try {
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String nomAventura = null;
                        System.out.println("Nombre de la aaventura a buscar: ");
                        nomAventura = sc.nextLine();

                        Query<Aventura> consulta = sesion.createNativeQuery("SELECT * FROM AVENTURA A WHERE A.NOMBRE= :nomAventura", Aventura.class);
                        consulta.setParameter("nomAventura", nomAventura);
                        Aventura aventura = (Aventura) consulta.getSingleResult();
                        System.out.println("Informacion de la aventura: " + nomAventura);
                        System.out.println("\nID: " + aventura.getIdAventura());
                        System.out.println("\nDescripcion: " + aventura.getDescripcion());
                        System.out.println("\nDificultad: " + aventura.getDificultad());
                        System.out.println("\nTipo: " + aventura.getTipo());
                        System.out.println("\nDuracion: " + aventura.getDuracion());
                        System.out.println("\nEdad minima: " + aventura.getEdadMinima());
                        System.out.println("\nPrecio: " + aventura.getPrecio());
                        System.out.println("\nTurnos: " + aventura.getTurnos());

                        tr.commit();//commit al acabar
                    } catch (Exception e) {
                        if (tr != null) {
                            //Si falla rollback y mostramos error
                            tr.rollback();
                        }
                        System.out.println("Error en la Query " + e.getMessage());
                    } finally {
                        //Siempre al acabar, acabe como acabe cierro sesion
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;

                case 8:
                    //Intentar abrir sesion y transaccion y hacer la query
                    try {

                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String idAventura = null;
                        short capacidadTurno = 0;

                        System.out.println("ID de la aventura: ");
                        idAventura = sc.nextLine();
                        System.out.println("Capacidad minima del turno: ");
                        capacidadTurno = (short) Integer.parseInt(sc.nextLine());

                        Query<Turno> consulta = sesion.createNativeQuery("SELECT * FROM TURNO T WHERE T.IDAVENTURA= :idAventura AND T.CAPACIDAD >= :capacidadTurno", Turno.class);
                        consulta.setParameter("idAventura", idAventura);
                        consulta.setParameter("capacidadTurno", capacidadTurno);

                        List<Turno> turnos = consulta.getResultList();
                        for (int i = 0; i < turnos.size(); i++) {
                            System.out.println(turnos.get(i));
                            //TODO: PONER GETTERS PARA MOSTRAR INFO COMPLETA
                        }

                        tr.commit();//commit al acabar

                    } catch (Exception e) {
                        //Si falla rollback y mostramos error
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la Query " + e.getMessage());
                    } finally {
                        //Siempre al acabar, acabe como acabe cierro sesion
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;

                case 9:
                    //Intentar abrir sesion y transaccion y hacer la query
                    try {

                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String estado = null;
                        System.out.println("Estado de las reservas a buscar: ");
                        estado = sc.nextLine();

                        Query<Reserva> consulta = sesion.createNamedQuery("Reserva.findByEstado", Reserva.class);
                        consulta.setParameter("estado", estado);
                        List<Reserva> reservas = consulta.getResultList();
                        for (int i = 0; i < reservas.size(); i++) {
                            System.out.println(reservas.get(i));
                            //TODO: PONER GETTERS PARA MOSTRAR INFO COMPLETA

                        }

                        tr.commit();//commit al acabar

                    } catch (Exception e) {
                        //Si falla rollback y mostramos error
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la Query " + e.getMessage());
                    } finally {
                        //Siempre al acabar, acabe como acabe cierro sesion
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;

                case 10:
                    //Intentar abrir sesion y transaccion y hacer la query
                    try {

                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String idioma = null;
                        System.out.println("Idioma preferido de los clientes a buscar: ");
                        idioma = sc.nextLine();

                        Query<Cliente> consulta = sesion.createNamedQuery("Cliente.findPorIdioma", Cliente.class);
                        consulta.setParameter("idiomaPreferido", idioma);
                        List<Cliente> clientes = consulta.getResultList();
                        for (int i = 0; i < clientes.size(); i++) {
                            System.out.println(clientes.get(i));
                            //TODO: PONER GETTERS PARA MOSTRAR INFO COMPLETA

                        }

                        tr.commit();//commit al acabar

                    } catch (Exception e) {
                        //Si falla rollback y mostramos error
                        if (tr != null) {
                            tr.rollback();
                        }
                        System.out.println("Error en la Query " + e.getMessage());
                    } finally {
                        //Siempre al acabar, acabe como acabe cierro sesion
                        if (sesion != null) {
                            sesion.close();
                        }
                    }
                    break;

                case 11:
                    try {
                        //Inicializacion
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String nombre, apellidos, tlf, email, idiomaPref, categoria = null;
                        LocalDate fechaNac = null;

                        //Buscar maximo ID
                        NativeQuery<String> consulta = sesion.createNativeQuery("SELECT MAX(C.idCliente) FROM CLIENTE C", String.class);
                        String ultimo = consulta.getSingleResult();

                        //Pedir datos del cliente
                        System.out.println("Nombre del cliente a insertar: ");
                        nombre = sc.nextLine();
                        System.out.println("Apellidos del cliente a insertar: ");
                        apellidos = sc.nextLine();
                        System.out.println("Telefono del cliente a insertar: ");
                        tlf = sc.nextLine();
                        System.out.println("Email del cliente a insertar: ");
                        email = sc.nextLine();
                        System.out.println("Idioma preferido del cliente a insertar: ");
                        idiomaPref = sc.nextLine();
                        System.out.println("Categoria de edad del cliente a insertar :");
                        categoria = sc.nextLine();
                        System.out.println("Fecha de nacimiento del cliente a insertar :");
                        fechaNac = LocalDate.parse(sc.nextLine());

                        //Comprobaciones
                        if (!fechaNac.isBefore(LocalDate.now())) {
                            throw new IllegalArgumentException("Fecha de nacimiento no valida");
                        }
                        if ("INFANTIL".equals(categoria)) {
                            if (Period.between(fechaNac, LocalDate.now()).getYears() > 14) {
                                throw new IllegalArgumentException("Edad no valida");

                            }
                        } else if ("SENIOR".equals(categoria)) {
                            if (Period.between(fechaNac, LocalDate.now()).getYears() < 65) {
                                throw new IllegalArgumentException("Edad no valida");
                            }
                        }

                        //corto y me quedo con todo a partir del 2 caracter
                        int valor = (ultimo == null) ? 0 : Integer.parseInt(ultimo.substring(2));
                        int siguiente = valor + 1;
                        String siguienteID = "CL" + String.format("%03d", siguiente);
                        Cliente cliente = new Cliente(siguienteID, nombre, apellidos, tlf, fechaNac, email, idiomaPref, categoria);

                        sesion.persist(cliente);

                        tr.commit();
                        System.out.println("Cliente insertado");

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

                case 12:
                    try {

                        //Inicializacion y pedir email
                        String email = "";
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        System.out.println("Email del cliente a eliminar del sistema: ");
                        email = sc.nextLine();

                        //Buscar cliente
                        Query<Cliente> consulta = sesion.createNamedQuery("Cliente.findByEmail", Cliente.class);
                        consulta.setParameter("email", email);

                        List<Cliente> clientes = consulta.getResultList();
                        if (clientes.isEmpty()) {
                            System.out.println("No existe ese cliente");
                            tr.rollback();
                        } else {
                            try {
                                sesion.remove(clientes.get(0));
                                tr.commit();
                                System.out.println("El cliente con email " + email + " ha sido eliminado");

                            } catch (jakarta.persistence.PersistenceException e) {
                                tr.rollback();
                                System.out.println("No se puede eliminar el cliente, aun tiene reservas");
                            }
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

                case 13:

                    try {

                        //Inicializacion
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String email = "";

                        System.out.println("Email del guia a buscar: ");
                        email = sc.nextLine();

                        //Obtener guia y sus hashsets
                        Query<Guia> consulta = sesion.createNamedQuery("Guia.findByEmail", Guia.class);
                        consulta.setParameter("email", email);

                        List<Guia> guias = consulta.getResultList();

                        if (guias.isEmpty()) {
                            System.out.println("No existe ningun guia con ese email");
                        } else {

                            Guia guia = guias.get(0);
                            Set<Turno> turnos = guia.getTurnos();

                            System.out.println("Informacion de los turnos y nombres de aventuras asignados al guia con email " + email);

                            if (turnos.isEmpty()) {
                                System.out.println("Este guia no tiene turnos asignados");
                            }

                            for (Turno turno : turnos) {
                                System.out.println(turno.getIdTurno() + "\t"
                                        + turno.getCapacidad() + "\t"
                                        + turno.getFechaHora() + "\t"
                                        + turno.getAventura().getNombre());

                            }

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

                case 14:
                    try {

                        //Inicializacion
                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String email = "";

                        System.out.println("Email del cliente a buscar: ");
                        email = sc.nextLine();

                        Query<Cliente> consulta = sesion.createNamedQuery("Cliente.findByEmail", Cliente.class);
                        consulta.setParameter("email", email);

                        List<Cliente> clientes = consulta.getResultList();

                        if (clientes.isEmpty()) {
                            System.out.println("No existen clientes con ese email");
                        } else {

                            Set<Reserva> reservas = clientes.get(0).getReservas();
                            //Set para coger aventuras
                            Set<Aventura> aventuras = new HashSet<>();

                            for (Reserva reserva : reservas) {
                                if (!"CANCELADA".equals(reserva.getEstado())) {
                                    aventuras.add(reserva.getTurno().getAventura());
                                }
                            }

                            if (aventuras.isEmpty()) {
                                System.out.println("El cliente no tiene reservas activas");
                            } else {
                                System.out.println("Informacion de las aventuras reservadas del cliente con email: " + email);
                                for (Aventura aventura : aventuras) {
                                    System.out.println(aventura.getDescripcion() + "\t"
                                            + aventura.getDificultad() + "\t"
                                            + aventura.getIdAventura() + "\t"
                                            + aventura.getNombre() + "\t"
                                            + aventura.getEdadMinima() + "\t"
                                            + aventura.getTipo() + "\t"
                                            + aventura.getPrecio() + "\t"
                                            + aventura.getDuracion());
                                }
                            }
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

                case 15:

                    try {

                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String nomAventura = "";

                        System.out.println("Nombre de la aventura: ");
                        nomAventura = sc.nextLine();

                        Query<Aventura> consulta = sesion.createNamedQuery("Aventura.findByNombre", Aventura.class);
                        consulta.setParameter("nombre", nomAventura);

                        List<Aventura> aventuras = consulta.getResultList();

                        if (aventuras.isEmpty()) {
                            System.out.println("No existen aventuras con ese nombre");
                        } else {

                            Set<Cliente> clientes = new HashSet<>();

                            for (Turno turno : aventuras.get(0).getTurnos()) {
                                for (Reserva reserva : turno.getReservas()) {
                                    if (!"CANCELADA".equals(reserva.getEstado())) {
                                        clientes.add(reserva.getCliente());
                                    }
                                }
                            }

                            if (clientes.isEmpty()) {
                                System.out.println("La aventura no tiene clientes con reservas activas");
                            } else {
                                for (Cliente cliente : clientes) {
                                    System.out.println(cliente.getIdCliente() + "\t"
                                            + cliente.getNombre() + "\t"
                                            + cliente.getApellidos() + "\t"
                                            + cliente.getTelefono() + "\t"
                                            + cliente.getEmail() + "\t"
                                            + cliente.getFechaNacimiento() + "\t"
                                            + cliente.getIdiomaPreferido() + "\t"
                                            + cliente.getCategoria());
                                }
                            }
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

                case 16:

                    try {

                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String idCl, idTr = "";

                        System.out.println("Id del cliente que va a reservar: ");
                        idCl = sc.nextLine();

                        System.out.println("Id del turno en el que se va a reservar: ");
                        idTr = sc.nextLine();

                        //Comprobar que el cliente no tiene reservas en ese turno
                        Query<Cliente> consulta = sesion.createNamedQuery("Cliente.findByIdCliente", Cliente.class);
                        consulta.setParameter("idCliente", idCl);

                        List<Cliente> clientes = consulta.getResultList();

                        if (clientes.isEmpty()) {
                            throw new IllegalArgumentException("No existe ningun cliente con ese id");
                        }

                        //Buscar el turno
                        Query<Turno> consulta2 = sesion.createNamedQuery("Turno.findByIdTurno", Turno.class);
                        consulta2.setParameter("idTurno", idTr);

                        List<Turno> turnos = consulta2.getResultList();

                        if (turnos.isEmpty()) {
                            throw new IllegalArgumentException("No existe ningun turno con ese id");
                        }

                        Cliente cliente = clientes.get(0);
                        Turno turno = turnos.get(0);
                        Aventura aventura = turno.getAventura();

                        Set<Reserva> reservas = clientes.get(0).getReservas();
                        boolean tiene = false;

                        for (Reserva reserva : reservas) {
                            if (idTr.equals(reserva.getTurno().getIdTurno())) {
                                tiene = true;
                            }
                        }

                        if (tiene) {
                            System.out.println("El cliente ya tiene reservas para ese turno");
                        } else {

                            LocalDateTime fechaH = LocalDateTime.now();

                            //R6
                            if (!fechaH.isBefore(turno.getFechaHora())) {
                                throw new IllegalArgumentException("R6: El turno ya ha comenzado");
                            }

                            //R7
                            int edad = Period.between(cliente.getFechaNacimiento(), turno.getFechaHora().toLocalDate()).getYears();

                            if (edad < aventura.getEdadMinima()) {
                                throw new IllegalArgumentException("R7: el cliente no tiene la edad minima");
                            }

                            //R8
                            int confirmadas = 0;

                            for (Reserva reserva : turno.getReservas()) {
                                if ("CONFIRMADA".equals(reserva.getEstado())) {
                                    confirmadas++;
                                }
                            }

                            if (confirmadas >= turno.getCapacidad()) {
                                throw new IllegalArgumentException("R8: Supera la capacidad del turno");
                            }

                            //R13
                            String ultimo = sesion.createNativeQuery("SELECT MAX(r.idReserva) FROM RESERVA r", String.class).getSingleResult();
                            int valor = (ultimo == null) ? 0 : Integer.parseInt(ultimo.substring(1));
                            String idReserva = "R" + String.format("%04d", valor + 1);

                            Reserva reserva = new Reserva(idReserva, fechaH, aventura.getPrecio(), "CONFIRMADA");
                            reserva.setCliente(cliente);
                            reserva.setTurno(turno);

                            sesion.persist(reserva);
                            tr.commit();
                            System.out.println("Reserva " + idReserva + " creada");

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

                case 17:

                    try {

                        sesion = conectarBD().openSession();

                        tr = sesion.beginTransaction();

                        String idCl, idTr = "";

                        System.out.println("Id del cliente cuya reserva se va a cancelar: ");
                        idCl = sc.nextLine();

                        System.out.println("Id del turno al que pertenece la reserva a cancelar: ");
                        idTr = sc.nextLine();

                        //Ver si existe cliente o turno
                        Query<Cliente> consulta = sesion.createNamedQuery("Cliente.findByIdCliente", Cliente.class);
                        consulta.setParameter("idCliente", idCl);

                        List<Cliente> clientes = consulta.getResultList();

                        if (clientes.isEmpty()) {
                            throw new IllegalArgumentException("No existe ningun cliente con ese id");
                        }

                        //Buscar el turno
                        Query<Turno> consulta2 = sesion.createNamedQuery("Turno.findByIdTurno", Turno.class);
                        consulta2.setParameter("idTurno", idTr);

                        List<Turno> turnos = consulta2.getResultList();

                        if (turnos.isEmpty()) {
                            throw new IllegalArgumentException("No existe ningun turno con ese id");
                        }

                        Cliente cliente = clientes.get(0);

                        Turno turno = turnos.get(0);
                        Reserva aCancelar = null;
                        for (Reserva reserva : cliente.getReservas()) {
                            if (idTr.equals(reserva.getTurno().getIdTurno())) {
                                aCancelar = reserva;
                            }
                        }

                        if (aCancelar == null) {
                            throw new IllegalArgumentException("No existe la reserva");
                        }
                        if ("CANCELADA".equals(aCancelar.getEstado())) {
                            System.out.println("La reserva ya esta cancelada");
                            tr.rollback();
                        } else {
                            aCancelar.setEstado("CANCELADA");

                            tr.commit();
                            System.out.println("Reserva cancelada");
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

                case 18:

                    try {

                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String email = "";

                        System.out.println("Email del guiaa a consultar su agenda: ");
                        email = sc.nextLine();

                        Query<Object[]> consulta = sesion.createQuery("SELECT a.nombre, t.fechaHora,a.duracion FROM Turno t JOIN t.aventura a WHERE t.guia.email =:email ORDER BY t.fechaHora", Object[].class);
                        consulta.setParameter("email", email);

                        List<Object[]> tuplas = consulta.getResultList();

                        List<Guia> guias = sesion.createNamedQuery("Guia.findByEmail", Guia.class).setParameter("email", email).getResultList();
                        if (guias.isEmpty()) {
                            throw new IllegalArgumentException("No existe guia con ese email");

                        }
                        if (tuplas.isEmpty()) {
                            System.out.println("El guia no tiene turnos asignados");
                        } else {

                            System.out.println("Agenda del guia con email " + email);
                            for (Object[] tupla : tuplas) {
                                String nombre = (String) tupla[0];
                                LocalDateTime inicio = (LocalDateTime) tupla[1];
                                short duracion = (Short) tupla[2];
                                LocalDateTime fin = inicio.plusMinutes(duracion);
                                System.out.println(nombre + "\t" + inicio + "\t" + fin.toLocalTime());
                            }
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

                case 19:

                    try {

                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        String idCl = "";

                        System.out.println("Id del cliente a ver sus reservas e importes: ");
                        idCl = sc.nextLine();

                        Query<Cliente> consulta = sesion.createNamedQuery("Cliente.findByIdCliente", Cliente.class);
                        consulta.setParameter("idCliente", idCl);

                        List<Cliente> clientes = consulta.getResultList();

                        if (clientes.isEmpty()) {
                            throw new IllegalArgumentException("No existen clientes con ese id");
                        } else {

                            Cliente cliente = clientes.get(0);
                            Set<Reserva> reservas = cliente.getReservas();

                            int activas = 0;

                            System.out.println("Informacion de las reservas del cliente con id " + idCl);

                            for (Reserva reserva : reservas) {

                                if (!"CANCELADA".equals(reserva.getEstado())) {
                                    System.out.println(reserva.getTurno().getAventura().getNombre() + "\t"
                                            + reserva.getTurno().getFechaHora() + "\t"
                                            + reserva.getImporte());
                                    activas++;
                                }

                            }
                            if (activas == 0) {
                                System.out.println("El cliente no tiene reservas activas");
                            }

                            tr.commit();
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

                case 20:

                    try {

                        sesion = conectarBD().openSession();
                        tr = sesion.beginTransaction();

                        int edad = 0;

                        System.out.println("Edad minima de los clientes a imprimir: ");
                        edad = Integer.parseInt(sc.nextLine());

                        LocalDate tope = LocalDate.now().minusYears(edad + 1);

                        Query<Cliente> consulta = sesion.createNativeQuery("SELECT * FROM CLIENTE C WHERE C.FECHANACIMIENTO <=:tope", Cliente.class);
                        consulta.setParameter("tope", tope);

                        List<Cliente> clientes = consulta.getResultList();

                        if (clientes.isEmpty()) {
                            throw new IllegalArgumentException("No existen clientes mayores a esa edad");
                        }

                        System.out.println("Informacion de los clientes mayores de " + edad + " años");
                        for (Cliente cliente : clientes) {
                            System.out.println(cliente.getNombre() + "\t"
                                    + cliente.getApellidos() + "\t"
                                    + cliente.getIdCliente() + "\t"
                                    + cliente.getCategoria() + "\t"
                                    + cliente.getFechaNacimiento() + "\t"
                                    + cliente.getEmail() + "\t"
                                    + cliente.getIdiomaPreferido() + "\t"
                                    + cliente.getTelefono());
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
            }
        } while (opcion != 0); //Si elige la opcion 0 sale del menu automaticamente

    }

    /**
     * Metodo estatico para conectarnos a la base de datos mediante una sesion
     *
     * @return la sesion en caso favorable de conexion a la BD, en caso
     * contrario lanza excepcion
     */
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

    /**
     * Metodo estatico para mostrar el menu
     */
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
        System.out.println("\n11.- Insercion de un cliente ");
        System.out.println("\n12.- Borrado de un cliente");
        System.out.println("\n13.- Consulta de Turnos asignados a un Guia");
        System.out.println("\n14.- Consulta de Aventuras reservadas por un Cliente");
        System.out.println("\n15.- Consulta de Clientes con reserva en una Aventura");
        System.out.println("\n16.- Consulta de Reservas de un Cliente por Turno");
        System.out.println("\n17.- Cancelar Reserva");
        System.out.println("\n18.- Consulta de la agenda de un Guia");
        System.out.println("\n19.- Consultar Reservas e importes de un Cliente");
        System.out.println("\n20.- Consultar Clientes mayores de una edad");
        System.out.println("\n0.- Salir");
        System.out.println("\nElige opcion: ");
    }

    /**
     * Metodo estatico para mostrar los guias en los case 1,2,3
     *
     * @param guias -> Lista de objetos tipo guias a recorrer
     */
    public static void mostrarGuias(List<Guia> guias) {
        System.out.println("Guias: ");
        for (int i = 0; i < guias.size(); i++) {
            System.out.println("\n" + guias.get(i) + "\n");

        }

    }
}
