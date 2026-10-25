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
import java.util.HashSet;
import java.util.List;
import org.hibernate.query.Query;
import java.util.Scanner;
import java.util.Set;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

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
            //Invocar mostrar menu y registrar opcion (si no es un numero, opcion no valida)
            menu();
            try {
                opcion = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            if (opcion == 0) {
                break;
            }

            //Inicializar sesion y transaccion
            Session sesion = null;
            Transaction tr = null;

            //Intentar abrir sesion y transaccion y ejecutar la opcion elegida
            try {
                sesion = conectarBD().openSession();
                tr = sesion.beginTransaction();

                //Cases del menu (cada case entre llaves para que sus variables no choquen)
                switch (opcion) {
                    case 1: {
                        Query<Guia> consultaHQL = sesion.createQuery("FROM Guia g", Guia.class);
                        mostrarGuias(consultaHQL.getResultList()); //para cases 1,2,3 -> muestra todos los guias
                        break;
                    }

                    case 2: {
                        Query<Guia> consultaSQL = sesion.createNativeQuery("SELECT * FROM GUIA g", Guia.class);
                        mostrarGuias(consultaSQL.getResultList());
                        break;
                    }

                    case 3: {
                        Query<Guia> consultaNombrada = sesion.createNamedQuery("Guia.findAll", Guia.class);
                        mostrarGuias(consultaNombrada.getResultList());
                        break;
                    }

                    case 4: {
                        Query<Object[]> consulta = sesion.createNativeQuery("SELECT g.nombre, g.telefono FROM GUIA g ", Object[].class);
                        for (Object[] tupla : consulta.getResultList()) {
                            System.out.println(tupla[0] + "\t" + tupla[1]);
                        }
                        break;
                    }

                    case 5: {
                        System.out.println("Dime el tipo de aventuras a mostrar: ");
                        String tipo = sc.nextLine();

                        Query<Object[]> consulta = sesion.createNativeQuery("SELECT a.nombre,a.dificultad FROM AVENTURA a WHERE a.tipo= :tipo", Object[].class);
                        consulta.setParameter("tipo", tipo);
                        for (Object[] tupla : consulta.getResultList()) {
                            System.out.println(tupla[0] + "\t" + tupla[1]);
                        }
                        break;
                    }

                    case 6: {
                        System.out.println("Tlf del guia a buscar en la BD: ");
                        String tlf = sc.nextLine();

                        Query<Object[]> consulta = sesion.createNativeQuery("SELECT g.nombre, g.apellidos FROM GUIA g WHERE TELEFONO= :telefono", Object[].class);
                        consulta.setParameter("telefono", tlf);
                        for (Object[] tupla : consulta.getResultList()) {
                            System.out.println(tupla[0] + " , " + tupla[1]);
                        }
                        break;
                    }

                    case 7: {
                        System.out.println("Nombre de la aventura a buscar: ");
                        String nomAventura = sc.nextLine();

                        Query<Aventura> consulta = sesion.createNativeQuery("SELECT * FROM AVENTURA A WHERE A.NOMBRE= :nomAventura", Aventura.class);
                        consulta.setParameter("nomAventura", nomAventura);
                        Aventura aventura = consulta.getSingleResult();

                        System.out.println("Informacion de la aventura: " + nomAventura);
                        mostrarAventura(aventura);
                        System.out.println("Turnos: ");
                        for (Turno turno : aventura.getTurnos()) {
                            mostrarTurno(turno);
                        }
                        break;
                    }

                    case 8: {
                        System.out.println("ID de la aventura: ");
                        String idAventura = sc.nextLine();
                        System.out.println("Capacidad minima del turno: ");
                        short capacidadTurno = (short) Integer.parseInt(sc.nextLine());

                        Query<Turno> consulta = sesion.createNativeQuery("SELECT * FROM TURNO T WHERE T.IDAVENTURA= :idAventura AND T.CAPACIDAD >= :capacidadTurno", Turno.class);
                        consulta.setParameter("idAventura", idAventura);
                        consulta.setParameter("capacidadTurno", capacidadTurno);

                        for (Turno turno : consulta.getResultList()) {
                            mostrarTurno(turno);
                        }
                        break;
                    }

                    case 9: {
                        System.out.println("Estado de las reservas a buscar: ");
                        String estado = sc.nextLine();

                        Query<Reserva> consulta = sesion.createNamedQuery("Reserva.findByEstado", Reserva.class);
                        consulta.setParameter("estado", estado);
                        for (Reserva reserva : consulta.getResultList()) {
                            mostrarReserva(reserva);
                        }
                        break;
                    }

                    case 10: {
                        System.out.println("Idioma preferido de los clientes a buscar: ");
                        String idioma = sc.nextLine();

                        Query<Cliente> consulta = sesion.createNamedQuery("Cliente.findPorIdioma", Cliente.class);
                        consulta.setParameter("idiomaPreferido", idioma);
                        for (Cliente cliente : consulta.getResultList()) {
                            mostrarCliente(cliente);
                        }
                        break;
                    }

                    case 11: {
                        //Pedir datos del cliente
                        System.out.println("Nombre del cliente a insertar: ");
                        String nombre = sc.nextLine();
                        System.out.println("Apellidos del cliente a insertar: ");
                        String apellidos = sc.nextLine();
                        System.out.println("Telefono del cliente a insertar: ");
                        String tlf = sc.nextLine();
                        System.out.println("Email del cliente a insertar: ");
                        String email = sc.nextLine();
                        System.out.println("Idioma preferido del cliente a insertar: ");
                        String idiomaPref = sc.nextLine();
                        System.out.println("Categoria de edad del cliente a insertar :");
                        String categoria = sc.nextLine();
                        System.out.println("Fecha de nacimiento del cliente a insertar :");
                        LocalDate fechaNac = LocalDate.parse(sc.nextLine());

                        //Comprobaciones R1 y R2
                        if (!fechaNac.isBefore(LocalDate.now())) {
                            throw new IllegalArgumentException("Fecha de nacimiento no valida");
                        }
                        int edad = calcularEdad(fechaNac, LocalDate.now());
                        if ("INFANTIL".equals(categoria) && edad > 14) {
                            throw new IllegalArgumentException("Edad no valida");
                        }
                        if ("SENIOR".equals(categoria) && edad < 65) {
                            throw new IllegalArgumentException("Edad no valida");
                        }

                        //R13
                        String idCliente = siguienteId(sesion, "CLIENTE", "idCliente", "CL", 3);
                        Cliente cliente = new Cliente(idCliente, nombre, apellidos, tlf, fechaNac, email, idiomaPref, categoria);

                        sesion.persist(cliente);
                        tr.commit();
                        System.out.println("Cliente " + idCliente + " insertado");
                        break;
                    }

                    case 12: {
                        System.out.println("Email del cliente a eliminar del sistema: ");
                        String email = sc.nextLine();

                        Cliente cliente = buscarClientePorEmail(sesion, email);

                        //La clave ajena salta al hacer commit, por eso el commit va dentro de este try
                        try {
                            sesion.remove(cliente);
                            tr.commit();
                            System.out.println("El cliente con email " + email + " ha sido eliminado");
                        } catch (jakarta.persistence.PersistenceException e) {
                            if (tr.isActive()) {
                                tr.rollback();
                            }
                            System.out.println("No se puede eliminar el cliente, aun tiene reservas");
                        }
                        break;
                    }

                    case 13: {
                        System.out.println("Email del guia a buscar: ");
                        String email = sc.nextLine();

                        Guia guia = buscarGuiaPorEmail(sesion, email);
                        Set<Turno> turnos = guia.getTurnos();

                        System.out.println("Informacion de los turnos y nombres de aventuras asignados al guia con email " + email);
                        if (turnos.isEmpty()) {
                            System.out.println("Este guia no tiene turnos asignados");
                        }
                        for (Turno turno : turnos) {
                            mostrarTurno(turno);
                        }
                        break;
                    }

                    case 14: {
                        System.out.println("Email del cliente a buscar: ");
                        String email = sc.nextLine();

                        Cliente cliente = buscarClientePorEmail(sesion, email);

                        //Set para coger aventuras sin duplicados
                        Set<Aventura> aventuras = new HashSet<>();
                        for (Reserva reserva : cliente.getReservas()) {
                            if (!"CANCELADA".equals(reserva.getEstado())) {
                                aventuras.add(reserva.getTurno().getAventura());
                            }
                        }

                        if (aventuras.isEmpty()) {
                            System.out.println("El cliente no tiene reservas activas");
                        } else {
                            System.out.println("Informacion de las aventuras reservadas del cliente con email: " + email);
                            for (Aventura aventura : aventuras) {
                                mostrarAventura(aventura);
                            }
                        }
                        break;
                    }

                    case 15: {
                        System.out.println("Nombre de la aventura: ");
                        String nomAventura = sc.nextLine();

                        Aventura aventura = buscarAventuraPorNombre(sesion, nomAventura);

                        //Set para coger clientes sin duplicados
                        Set<Cliente> clientes = new HashSet<>();
                        for (Turno turno : aventura.getTurnos()) {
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
                                mostrarCliente(cliente);
                            }
                        }
                        break;
                    }

                    case 16: {
                        System.out.println("Id del cliente que va a reservar: ");
                        String idCl = sc.nextLine();
                        System.out.println("Id del turno en el que se va a reservar: ");
                        String idTr = sc.nextLine();

                        Cliente cliente = buscarClientePorId(sesion, idCl);
                        Turno turno = buscarTurnoPorId(sesion, idTr);
                        Aventura aventura = turno.getAventura();

                        //Comprobar que el cliente no tiene reservas en ese turno (cualquier estado)
                        for (Reserva reserva : cliente.getReservas()) {
                            if (idTr.equals(reserva.getTurno().getIdTurno())) {
                                throw new IllegalArgumentException("El cliente ya tiene reservas para ese turno");
                            }
                        }

                        LocalDateTime fechaH = LocalDateTime.now();

                        //R6
                        if (!fechaH.isBefore(turno.getFechaHora())) {
                            throw new IllegalArgumentException("R6: El turno ya ha comenzado");
                        }

                        //R7
                        if (calcularEdad(cliente.getFechaNacimiento(), turno.getFechaHora().toLocalDate()) < aventura.getEdadMinima()) {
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

                        //R13 y R9 (importe = precio actual de la aventura)
                        String idReserva = siguienteId(sesion, "RESERVA", "idReserva", "R", 4);
                        Reserva reserva = new Reserva(idReserva, fechaH, aventura.getPrecio(), "CONFIRMADA");
                        reserva.setCliente(cliente);
                        reserva.setTurno(turno);

                        sesion.persist(reserva);
                        tr.commit();
                        System.out.println("Reserva " + idReserva + " creada");
                        break;
                    }

                    case 17: {
                        System.out.println("Id del cliente cuya reserva se va a cancelar: ");
                        String idCl = sc.nextLine();
                        System.out.println("Id del turno al que pertenece la reserva a cancelar: ");
                        String idTr = sc.nextLine();

                        Cliente cliente = buscarClientePorId(sesion, idCl);
                        buscarTurnoPorId(sesion, idTr); //solo para comprobar que el turno existe

                        Reserva aCancelar = null;
                        for (Reserva reserva : cliente.getReservas()) {
                            if (idTr.equals(reserva.getTurno().getIdTurno())) {
                                aCancelar = reserva;
                            }
                        }

                        if (aCancelar == null) {
                            throw new IllegalArgumentException("No existe la reserva");
                        }
                        //R11
                        if ("CANCELADA".equals(aCancelar.getEstado())) {
                            System.out.println("La reserva ya esta cancelada");
                        } else {
                            aCancelar.setEstado("CANCELADA");
                            tr.commit();
                            System.out.println("Reserva cancelada");
                        }
                        break;
                    }

                    case 18: {
                        System.out.println("Email del guia a consultar su agenda: ");
                        String email = sc.nextLine();

                        buscarGuiaPorEmail(sesion, email); //solo para comprobar que el guia existe

                        Query<Object[]> consulta = sesion.createQuery("SELECT a.nombre, t.fechaHora, a.duracion FROM Turno t JOIN t.aventura a WHERE t.guia.email = :email ORDER BY t.fechaHora", Object[].class);
                        consulta.setParameter("email", email);
                        List<Object[]> tuplas = consulta.getResultList();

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
                        break;
                    }

                    case 19: {
                        System.out.println("Id del cliente a ver sus reservas e importes: ");
                        String idCl = sc.nextLine();

                        Cliente cliente = buscarClientePorId(sesion, idCl);

                        int activas = 0;
                        System.out.println("Informacion de las reservas del cliente con id " + idCl);
                        for (Reserva reserva : cliente.getReservas()) {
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
                        break;
                    }

                    case 20: {
                        System.out.println("Mostrar clientes mayores de (edad): ");
                        int edad = Integer.parseInt(sc.nextLine());

                        //Mayor de "edad" años = nacido como tarde hoy hace edad+1 años
                        LocalDate tope = LocalDate.now().minusYears(edad + 1);

                        Query<Cliente> consulta = sesion.createNativeQuery("SELECT * FROM CLIENTE C WHERE C.FECHANACIMIENTO <= :tope", Cliente.class);
                        consulta.setParameter("tope", tope);
                        List<Cliente> clientes = consulta.getResultList();

                        if (clientes.isEmpty()) {
                            System.out.println("No existen clientes mayores de esa edad");
                        } else {
                            System.out.println("Informacion de los clientes mayores de " + edad + " años");
                            for (Cliente cliente : clientes) {
                                mostrarCliente(cliente);
                            }
                        }
                        break;
                    }

                    default:
                        System.out.println("Opcion no valida");
                }

                //Commit al acabar si el case no ha hecho ya commit/rollback
                if (tr.isActive()) {
                    tr.commit();
                }

            } catch (Exception e) {
                //Si falla rollback y mostramos error
                if (tr != null && tr.isActive()) {
                    tr.rollback();
                }
                System.out.println("Error: " + e.getMessage());
            } finally {
                //Siempre al acabar, acabe como acabe cierro sesion
                if (sesion != null) {
                    sesion.close();
                }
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
        for (Guia guia : guias) {
            System.out.println(guia.getIdGuia() + "\t"
                    + guia.getNombre() + "\t"
                    + guia.getApellidos() + "\t"
                    + guia.getTelefono() + "\t"
                    + guia.getEmail() + "\t"
                    + guia.getFechaAlta());
        }
    }

    /**
     * Metodo estatico para mostrar toda la informacion de un cliente
     *
     * @param c -> cliente a mostrar
     */
    public static void mostrarCliente(Cliente c) {
        System.out.println(c.getIdCliente() + "\t"
                + c.getNombre() + "\t"
                + c.getApellidos() + "\t"
                + c.getTelefono() + "\t"
                + c.getEmail() + "\t"
                + c.getFechaNacimiento() + "\t"
                + c.getIdiomaPreferido() + "\t"
                + c.getCategoria());
    }

    /**
     * Metodo estatico para mostrar toda la informacion de una aventura
     *
     * @param a -> aventura a mostrar
     */
    public static void mostrarAventura(Aventura a) {
        System.out.println(a.getIdAventura() + "\t"
                + a.getNombre() + "\t"
                + a.getTipo() + "\t"
                + a.getDificultad() + "\t"
                + a.getDuracion() + " min\t"
                + a.getPrecio() + " euros\t"
                + "edad minima " + a.getEdadMinima() + "\t"
                + a.getDescripcion());
    }

    /**
     * Metodo estatico para mostrar la informacion de un turno
     *
     * @param t -> turno a mostrar
     */
    public static void mostrarTurno(Turno t) {
        System.out.println(t.getIdTurno() + "\t"
                + t.getAventura().getNombre() + "\t"
                + t.getFechaHora() + "\t"
                + "capacidad " + t.getCapacidad() + "\t"
                + "guia " + t.getGuia().getNombre() + " " + t.getGuia().getApellidos());
    }

    /**
     * Metodo estatico para mostrar la informacion de una reserva
     *
     * @param r -> reserva a mostrar
     */
    public static void mostrarReserva(Reserva r) {
        String valoracion = (r.getValoracion() == null) ? "sin valorar" : "valoracion " + r.getValoracion();
        System.out.println(r.getIdReserva() + "\t"
                + r.getCliente().getIdCliente() + " " + r.getCliente().getNombre() + "\t"
                + r.getTurno().getIdTurno() + " " + r.getTurno().getAventura().getNombre() + "\t"
                + r.getFechaReserva() + "\t"
                + r.getImporte() + " euros\t"
                + r.getEstado() + "\t"
                + valoracion);
    }

    /**
     * Busca un cliente por su id
     *
     * @param sesion -> sesion abierta
     * @param id -> id del cliente
     * @return el cliente, si no existe lanza excepcion
     */
    public static Cliente buscarClientePorId(Session sesion, String id) {
        List<Cliente> lista = sesion.createNamedQuery("Cliente.findByIdCliente", Cliente.class)
                .setParameter("idCliente", id).getResultList();
        if (lista.isEmpty()) {
            throw new IllegalArgumentException("No existe ningun cliente con ese id");
        }
        return lista.get(0);
    }

    /**
     * Busca un cliente por su email
     *
     * @param sesion -> sesion abierta
     * @param email -> email del cliente
     * @return el cliente, si no existe lanza excepcion
     */
    public static Cliente buscarClientePorEmail(Session sesion, String email) {
        List<Cliente> lista = sesion.createNamedQuery("Cliente.findByEmail", Cliente.class)
                .setParameter("email", email).getResultList();
        if (lista.isEmpty()) {
            throw new IllegalArgumentException("No existe ningun cliente con ese email");
        }
        return lista.get(0);
    }

    /**
     * Busca un guia por su email
     *
     * @param sesion -> sesion abierta
     * @param email -> email del guia
     * @return el guia, si no existe lanza excepcion
     */
    public static Guia buscarGuiaPorEmail(Session sesion, String email) {
        List<Guia> lista = sesion.createNamedQuery("Guia.findByEmail", Guia.class)
                .setParameter("email", email).getResultList();
        if (lista.isEmpty()) {
            throw new IllegalArgumentException("No existe ningun guia con ese email");
        }
        return lista.get(0);
    }

    /**
     * Busca un turno por su id
     *
     * @param sesion -> sesion abierta
     * @param id -> id del turno
     * @return el turno, si no existe lanza excepcion
     */
    public static Turno buscarTurnoPorId(Session sesion, String id) {
        List<Turno> lista = sesion.createNamedQuery("Turno.findByIdTurno", Turno.class)
                .setParameter("idTurno", id).getResultList();
        if (lista.isEmpty()) {
            throw new IllegalArgumentException("No existe ningun turno con ese id");
        }
        return lista.get(0);
    }

    /**
     * Busca una aventura por su nombre
     *
     * @param sesion -> sesion abierta
     * @param nombre -> nombre de la aventura
     * @return la aventura, si no existe lanza excepcion
     */
    public static Aventura buscarAventuraPorNombre(Session sesion, String nombre) {
        List<Aventura> lista = sesion.createNamedQuery("Aventura.findByNombre", Aventura.class)
                .setParameter("nombre", nombre).getResultList();
        if (lista.isEmpty()) {
            throw new IllegalArgumentException("No existen aventuras con ese nombre");
        }
        return lista.get(0);
    }

    /**
     * Genera el siguiente identificador libre de una tabla (R13). Ej:
     * siguienteId(sesion, "CLIENTE", "idCliente", "CL", 3) -> "CL011"
     *
     * @param sesion -> sesion abierta
     * @param tabla -> tabla de la BD
     * @param columna -> columna del id
     * @param prefijo -> letras del principio del id ("CL", "R"...)
     * @param digitos -> cantidad de numeros del id
     * @return el siguiente id
     */
    public static String siguienteId(Session sesion, String tabla, String columna, String prefijo, int digitos) {
        String ultimo = sesion.createNativeQuery("SELECT MAX(" + columna + ") FROM " + tabla, String.class).getSingleResult();
        //corto el prefijo y me quedo con el numero (0 si la tabla esta vacia)
        int numero = (ultimo == null) ? 0 : Integer.parseInt(ultimo.substring(prefijo.length()));
        //con digitos = 3 el formato queda "%03d"
        return prefijo + String.format("%0" + digitos + "d", numero + 1);
    }

    /**
     * Calcula los años cumplidos entre una fecha de nacimiento y otra fecha
     *
     * @param nacimiento -> fecha de nacimiento
     * @param aFecha -> fecha en la que se calcula la edad
     * @return edad en años cumplidos
     */
    public static int calcularEdad(LocalDate nacimiento, LocalDate aFecha) {
        return Period.between(nacimiento, aFecha).getYears();
    }
}
