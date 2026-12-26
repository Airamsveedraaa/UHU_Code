/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.NamedNativeQueries;
import jakarta.persistence.NamedNativeQuery;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidad JPA que representa un cliente de la tabla CLIENTE. Cada atributo
 * corresponde a una columna ({@code @Column}) y la clave primaria es idCliente ({@code @Id}).
 * <p>
 * Relaciones: un cliente tiene muchas reservas ({@code @OneToMany}, atributo "cliente"
 * de Reserva). Las {@code @NamedQuery} son consultas HQL con nombre y la
 * {@code @NamedNativeQuery} Cliente.findPorIdioma es una consulta SQL nativa con
 * nombre; todas se usan desde los DAO con createNamedQuery.
 *
 * @author Airam
 */
@Entity
@Table(name = "CLIENTE")
@NamedNativeQueries({
    @NamedNativeQuery(name = "Cliente.findPorIdioma", query = "SELECT * FROM CLIENTE C WHERE C.IDIOMAPREFERIDO= :idiomaPreferido", resultClass = Cliente.class)
})
@NamedQueries({
    @NamedQuery(name = "Cliente.findAll", query = "SELECT c FROM Cliente c"),
    @NamedQuery(name = "Cliente.findByIdCliente", query = "SELECT c FROM Cliente c WHERE c.idCliente = :idCliente"),
    @NamedQuery(name = "Cliente.findByNombre", query = "SELECT c FROM Cliente c WHERE c.nombre = :nombre"),
    @NamedQuery(name = "Cliente.findByApellidos", query = "SELECT c FROM Cliente c WHERE c.apellidos = :apellidos"),
    @NamedQuery(name = "Cliente.findByTelefono", query = "SELECT c FROM Cliente c WHERE c.telefono = :telefono"),
    @NamedQuery(name = "Cliente.findByFechaNacimiento", query = "SELECT c FROM Cliente c WHERE c.fechaNacimiento = :fechaNacimiento"),
    @NamedQuery(name = "Cliente.findByEmail", query = "SELECT c FROM Cliente c WHERE c.email = :email"),
    @NamedQuery(name = "Cliente.findByIdiomaPreferido", query = "SELECT c FROM Cliente c WHERE c.idiomaPreferido = :idiomaPreferido"),
    @NamedQuery(name = "Cliente.findByCategoria", query = "SELECT c FROM Cliente c WHERE c.categoria = :categoria")})
public class Cliente implements Serializable {

    /** Versión de serialización (la entidad implementa Serializable). */
    private static final long serialVersionUID = 1L;
    /** Identificador del cliente (por ejemplo "CL001"); clave primaria. */
    @Id
    @Basic(optional = false)
    @Column(name = "idCliente")
    private String idCliente;
    /** Nombre del cliente (obligatorio). */
    @Basic(optional = false)
    @Column(name = "nombre")
    private String nombre;
    /** Apellidos del cliente (obligatorios). */
    @Basic(optional = false)
    @Column(name = "apellidos")
    private String apellidos;
    /** Teléfono del cliente (opcional). */
    @Column(name = "telefono")
    private String telefono;
    /** Fecha de nacimiento; debe ser anterior a hoy (R1). */
    @Basic(optional = false)
    @Column(name = "fechaNacimiento")
    private LocalDate fechaNacimiento;
    /** Correo electrónico (opcional, pero único si se indica). */
    @Column(name = "email")
    private String email;
    /** Idioma preferido: ES, EN, FR o DE. */
    @Basic(optional = false)
    @Column(name = "idiomaPreferido")
    private String idiomaPreferido;
    /** Categoría del cliente; debe ser coherente con la edad (R2). */
    @Basic(optional = false)
    @Column(name = "categoria")
    private String categoria;
    /** Reservas del cliente; relación @OneToMany con carga perezosa (solo se puede recorrer con la sesión abierta). */
    @OneToMany(mappedBy = "cliente")
    private Set<Reserva> reservas = new HashSet<Reserva>();

    /**
     * Constructor vacio
     */
    public Cliente() {
    }

    /**
     * Constructor con un unico parametro de la clase cliente
     *
     * @param idCliente -> identificador del cliente
     */
    public Cliente(String idCliente) {
        this.idCliente = idCliente;
    }

    /**
     * Constructor parametrizado de la clase cliente
     *
     * @param idCliente -> identificador del cliente
     * @param nombre -> nombre del cliente
     * @param apellidos -> apellidos del cliente
     * @param fechaNacimiento -> fecha de nacimiento del cliente
     * @param idiomaPreferido -> idioma preferido del cliente
     * @param categoria -> categoria del cliente
     */
    public Cliente(String idCliente, String nombre, String apellidos, LocalDate fechaNacimiento, String idiomaPreferido, String categoria) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.idiomaPreferido = idiomaPreferido;
        this.categoria = categoria;
    }

    /**
     * Constructor totalmente parametrizado de la clase cliente
     *
     * @param idCliente -> identificador del cliente (por ejemplo "CL001"); clave primaria
     * @param nombre -> nombre del cliente (obligatorio)
     * @param apellidos -> apellidos del cliente (obligatorios)
     * @param telefono -> telefono del cliente
     * @param fechaNacimiento -> fecha de nacimiento; debe ser anterior a hoy (R1)
     * @param email -> email del cliente
     * @param idiomaPreferido -> idioma preferido: ES, EN, FR o DE
     * @param categoria -> categoría del cliente; debe ser coherente con la edad (R2)
     */
    public Cliente(String idCliente, String nombre, String apellidos, String telefono, LocalDate fechaNacimiento, String email, String idiomaPreferido, String categoria) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.idiomaPreferido = idiomaPreferido;
        this.categoria = categoria;
        this.email = email;
        this.telefono = telefono;

    }

    /**
     * getter del id del cliente
     *
     * @return id del cliente
     */
    public String getIdCliente() {
        return idCliente;
    }

    /**
     * setter del id del cliente
     *
     * @param idCliente -> identificador del cliente (por ejemplo "CL001"); clave primaria
     */
    public void setIdCliente(String idCliente) {
        this.idCliente = idCliente;
    }

    /**
     * getter del nombre del cliente
     *
     * @return nombre del cliente
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * setter del nombre del cliente
     *
     * @param nombre -> nombre del cliente (obligatorio)
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * getter de los apellidos del cliente
     *
     * @return apellidos del cliente
     */
    public String getApellidos() {
        return apellidos;
    }

    /**
     * setter de los apellidos del cliente
     *
     * @param apellidos -> apellidos del cliente (obligatorios)
     */
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    /**
     * getter del tlf del cliente
     *
     * @return tlf del cliente
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * setter del tlf del cliente
     *
     * @param telefono -> teléfono del cliente (opcional)
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * getter de la fecha de nacimiento del cliente
     *
     * @return fecha de nacimiento del cliente
     */
    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    /**
     * setter de la fecha de nacimiento del cliente
     *
     * @param fechaNacimiento -> fecha de nacimiento; debe ser anterior a hoy (R1)
     */
    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    /**
     * getter del email del cliente
     *
     * @return email del cliente
     */
    public String getEmail() {
        return email;
    }

    /**
     * setter del email del cliente
     *
     * @param email -> correo electrónico (opcional, pero único si se indica)
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * getter del idioma preferido del cliente
     *
     * @return idioma preferido del cliente
     */
    public String getIdiomaPreferido() {
        return idiomaPreferido;
    }

    /**
     * setter del idioma preferido del cliente
     *
     * @param idiomaPreferido -> idioma preferido: ES, EN, FR o DE
     */
    public void setIdiomaPreferido(String idiomaPreferido) {
        this.idiomaPreferido = idiomaPreferido;
    }

    /**
     * getter de la categoria del cliente
     *
     * @return categoria del cliente
     */
    public String getCategoria() {
        return categoria;
    }

    /**
     * setter de la categoria del cliente
     *
     * @param categoria -> categoría del cliente; debe ser coherente con la edad (R2)
     */
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    /**
     * getter del conjunto de reservas del cliente
     *
     * @return conjunto de reservas del cliente
     */
    public Set<Reserva> getReservas() {
        return reservas;
    }

    /**
     * setter del conjunto de reservas del cliente
     *
     * @param reservaSet -> conjunto de reservas del cliente
     */
    public void setReservas(Set<Reserva> reservaSet) {
        this.reservas = reservaSet;
    }

    /**
     * Calcula el código hash a partir del identificador, de forma coherente con
     * equals(). Lo usan las colecciones como HashSet.
     *
     * @return código hash de la entidad
     */
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idCliente != null ? idCliente.hashCode() : 0);
        return hash;
    }

    /**
     * Dos clientes son iguales si tienen el mismo identificador
     * (idCliente). Método generado por NetBeans.
     *
     * @param object objeto con el que se compara
     * @return {@code true} si es un Cliente con el mismo identificador
     */
    @Override
    public boolean equals(Object object) {
        // Si el identificador todavía no está asignado (null), la comparación no es fiable
        if (!(object instanceof Cliente)) {
            return false;
        }
        Cliente other = (Cliente) object;
        if ((this.idCliente == null && other.idCliente != null) || (this.idCliente != null && !this.idCliente.equals(other.idCliente))) {
            return false;
        }
        return true;
    }

    /**
     * Devuelve un texto con la clase y el identificador, útil para depurar.
     *
     * @return representación en texto de la entidad
     */
    @Override
    public String toString() {
        return "Modelo.Cliente[ idCliente=" + idCliente + " ]";
    }

}
