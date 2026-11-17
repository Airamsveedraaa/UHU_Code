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
 *
 * @author Airam
 */
public class HibernateUtil {

    private static SessionFactory sessionFactory;
    private static StandardServiceRegistry serviceRegistry;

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
            serviceRegistry = new StandardServiceRegistryBuilder()
                    .configure("hibernate.cfg.xml")
                    .applySetting("hibernate.connection.username", user)
                    .applySetting("hibernate.connection.password", pass)
                    .applySetting("hibernate.connection.url",
                            "jdbc:mariadb://172.18.1.241:3306/" + user).build();
            Metadata metadata = new MetadataSources(serviceRegistry).getMetadataBuilder().build();
            sessionFactory = metadata.getSessionFactoryBuilder().build();
            return sessionFactory;
        } catch (Exception e) {
            if (serviceRegistry != null) {
                StandardServiceRegistryBuilder.destroy(serviceRegistry);
                serviceRegistry = null;
            }
            sessionFactory = null;
            throw new Exception("No se pudo conectar con la base de datos: "
                    + mensajeCausaRaiz(e), e);
        }
    }

    /**
     * Devuelve el mensaje que mejor explica el error : el del driver de
     *
     * MariaDB(SQLException) si lo hay , que indica si falla la contraseña o el
     * acceso al servidor; si no, el último mensaje de la cadena de causas
     */
    private static String mensajeCausaRaiz(Throwable e) {
        String mensaje = e.getMessage();
        Throwable causa = e;
        while (causa != null) {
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
     * Cierra la SessionFactory y libera los recursos utilizados por Hibernate
     */
    public static void close() {
        try {
            if (sessionFactory != null && !sessionFactory.isClosed()) {
                sessionFactory.close();
            }
        } finally {
            sessionFactory = null;
            if (serviceRegistry != null) {
                StandardServiceRegistryBuilder.destroy(serviceRegistry);
                serviceRegistry = null;
            }
        }
    }
}
