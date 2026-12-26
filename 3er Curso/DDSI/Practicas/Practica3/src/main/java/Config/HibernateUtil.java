/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Config;

import java.sql.SQLException;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

/**
 * Clase de utilidad que crea y cierra la SessionFactory de Hibernate, es decir,
 * la conexión de la aplicación con la base de datos MariaDB.
 * <p>
 * El usuario y la contraseña no están en hibernate.cfg.xml: se reciben por
 * parámetro desde la ventana de acceso, de modo que la aplicación funciona con
 * cualquier usuario que tenga cuenta en el servidor.
 *
 * @author Airam
 */
public class HibernateUtil {

    /**
     * SessionFactory activa (null si no hay conexión). Es única para toda la
     * aplicación: de ella se obtienen las sesiones con openSession().
     */
    private static SessionFactory sessionFactory;
    /**
     * Registro de servicios de Hibernate con la configuración cargada. Se
     * guarda para poder destruirlo y liberar sus recursos al cerrar.
     */
    private static StandardServiceRegistry serviceRegistry;

    /**
     * Constructor privado: la clase solo tiene métodos estáticos y no se
     * instancia.
     */
    private HibernateUtil() {
    }

    /**
     * Crea la SessionFactory utilizando las credenciales introducidas por el
     * usuario.
     *
     * @param user usuario de acceso a la base de datos
     * @param pass contraseña de acceso a la base de datos
     * @return la SessionFactory creada
     * @throws Exception si no se puede conectar, con el mensaje de la causa
     * real del error
     */
    public static SessionFactory buildSessionFactory(String user, String pass) throws Exception {
        // PASO 1: cerrar una conexión anterior si la hubiera
        // Si ya había una SessionFactory abierta, se cierra antes de crear la nueva
        close();
        try {
            /**
             * Se carga la configuración de hibernate.cfg.xml y se sustituyen
             * los valores correspondientes al usuario, contraseña y URL de
             * conexión. La base de datos de cada alumno se llama igual que su
             * usuario. El servidor solo es accesible desde la red de la UHU o
             * con la VPN.
             */
            // PASO 2: cargar hibernate.cfg.xml y añadirle usuario, contraseña y URL
            serviceRegistry = new StandardServiceRegistryBuilder()
                    .configure("hibernate.cfg.xml")
                    .applySetting("hibernate.connection.username", user)
                    .applySetting("hibernate.connection.password", pass)
                    .applySetting("hibernate.connection.url",
                            "jdbc:mariadb://172.18.1.241:3306/" + user).build();
            // PASO 3: leer las entidades y crear la SessionFactory (aquí se conecta al servidor)
            // Metadata: Hibernate lee las clases @Entity indicadas en <mapping> y sus @NamedQuery.
            // Si alguna @NamedQuery tiene un error de HQL, falla aquí (la aplicación no arranca).
            Metadata metadata = new MetadataSources(serviceRegistry).getMetadataBuilder().build();
            // Al construir la SessionFactory se conecta al servidor: con credenciales
            // incorrectas o sin VPN salta la excepción y se va al catch
            sessionFactory = metadata.getSessionFactoryBuilder().build();
            // PASO 4: devolverla para que la use toda la aplicación
            return sessionFactory;
        } catch (Exception e) {
            // Se liberan los recursos a medio crear para poder reintentar el login
            if (serviceRegistry != null) {
                StandardServiceRegistryBuilder.destroy(serviceRegistry);
                serviceRegistry = null;
            }
            sessionFactory = null;
            // Se lanza una excepción con un mensaje claro para que el controlador lo muestre
            throw new Exception("No se pudo conectar con la base de datos: "
                    + mensajeCausaRaiz(e), e);
        }
    }

    /**
     * Devuelve el mensaje que mejor explica el error: el del driver de MariaDB
     * (SQLException) si lo hay, que indica si falla la contraseña o el acceso al
     * servidor; si no, el último mensaje de la cadena de causas.
     *
     * @param e excepción capturada al intentar conectar
     * @return mensaje de la causa real del error
     */
    private static String mensajeCausaRaiz(Throwable e) {
        String mensaje = e.getMessage();
        Throwable causa = e;
        // Una excepción puede "envolver" a otra (getCause()); se recorre la cadena hasta el final
        while (causa != null) {
            // La SQLException es la del driver de MariaDB: su mensaje es el más claro
            if (causa instanceof SQLException) {
                return causa.getMessage();
            }
            if (causa.getMessage() != null) {
                mensaje = causa.getMessage();
            }
            causa = causa.getCause();
        }

        return mensaje;
    }

    /**
     * Cierra la SessionFactory y libera los recursos utilizados por Hibernate.
     * Se llama al salir de la aplicación (menú Salir o botón de cerrar) y antes
     * de crear una conexión nueva.
     */
    public static void close() {
        try {
            if (sessionFactory != null && !sessionFactory.isClosed()) {
                sessionFactory.close();
            }
        // finally: se ejecuta siempre, aunque close() lance una excepción
        } finally {
            sessionFactory = null;
            if (serviceRegistry != null) {
                StandardServiceRegistryBuilder.destroy(serviceRegistry);
                serviceRegistry = null;
            }
        }
    }
}
