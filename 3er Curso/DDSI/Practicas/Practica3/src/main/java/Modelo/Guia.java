/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidad JPA que representa un guía de la tabla GUIA. Cada atributo
 * corresponde a una columna ({@code @Column}) y la clave primaria es idGuia ({@code @Id}).
 * <p>
 * Relaciones: un guía tiene asignados muchos turnos ({@code @OneToMany}, atributo
 * "guia" de Turno). Las {@code @NamedQuery} son consultas HQL con nombre que se usan
 * desde los DAO con createNamedQuery.
 *
 * @author Airam
 */
@Entity
@Table(name = "GUIA")
@NamedQueries({
    @NamedQuery(name = "Guia.findAll", query = "SELECT g FROM Guia g"),
    @NamedQuery(name = "Guia.findByIdGuia", query = "SELECT g FROM Guia g WHERE g.idGuia = :idGuia"),
    @NamedQuery(name = "Guia.findByNombre", query = "SELECT g FROM Guia g WHERE g.nombre = :nombre"),
    @NamedQuery(name = "Guia.findByApellidos", query = "SELECT g FROM Guia g WHERE g.apellidos = :apellidos"),
    @NamedQuery(name = "Guia.findByTelefono", query = "SELECT g FROM Guia g WHERE g.telefono = :telefono"),
    @NamedQuery(name = "Guia.findByEmail", query = "SELECT g FROM Guia g WHERE g.email = :email"),
    @NamedQuery(name = "Guia.findByFechaAlta", query = "SELECT g FROM Guia g WHERE g.fechaAlta = :fechaAlta")})
public class Guia implements Serializable {

    /** Versión de serialización (la entidad implementa Serializable). */
    private static final long serialVersionUID = 1L;
    /** Identificador del guía (por ejemplo "G005"); clave primaria. */
    @Id
    @Basic(optional = false)
    @Column(name = "idGuia")
    private String idGuia;
    /** Nombre del guía (obligatorio). */
    @Basic(optional = false)
    @Column(name = "nombre")
    private String nombre;
    /** Apellidos del guía (obligatorios). */
    @Basic(optional = false)
    @Column(name = "apellidos")
    private String apellidos;
    /** Teléfono del guía (obligatorio). */
    @Basic(optional = false)
    @Column(name = "telefono")
    private String telefono;
    /** Correo electrónico del guía (obligatorio y único). */
    @Basic(optional = false)
    @Column(name = "email")
    private String email;
    /** Fecha de alta en la empresa; debe ser anterior a hoy (R3). Es java.util.Date, no LocalDate. */
    @Basic(optional = false)
    @Column(name = "fechaAlta")
    private Date fechaAlta;
    /** Turnos asignados al guía; relación @OneToMany con carga perezosa (solo se puede recorrer con la sesión abierta). */
    @OneToMany(mappedBy = "guia")
    private Set<Turno> turnos = new HashSet<Turno>();

    /**
     * Constructor vacio de la clase
     */
    public Guia() {
    }

    /**
     * Constructor con unico parametro de la clase
     *
     * @param idGuia -> id del guia
     */
    public Guia(String idGuia) {
        this.idGuia = idGuia;
    }

    /**
     * Constructor parametrizado de la clase
     *
     * @param idGuia -> id del guia
     * @param nombre -> nombre del guia
     * @param apellidos -> apellidos del guia
     * @param telefono -> tlf del guia
     * @param email -> email del guia
     * @param fechaAlta -> fecha de alta como guia
     */
    public Guia(String idGuia, String nombre, String apellidos, String telefono, String email, Date fechaAlta) {
        this.idGuia = idGuia;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.email = email;
        this.fechaAlta = fechaAlta;
    }

    /**
     * getter del id del guia
     *
     * @return id del guia
     */
    public String getIdGuia() {
        return idGuia;
    }

    /**
     * setter del id del guia
     *
     * @param idGuia -> identificador del guía (por ejemplo "G005"); clave primaria
     */
    public void setIdGuia(String idGuia) {
        this.idGuia = idGuia;
    }

    /**
     * getter del nombre del guia
     *
     * @return nombre del guia
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * setter del nombre del guia
     *
     * @param nombre -> nombre del guía (obligatorio)
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * getter de los apellidos del guia
     *
     * @return apellidos del guia
     */
    public String getApellidos() {
        return apellidos;
    }

    /**
     * setter de los apellidos del guia
     *
     * @param apellidos -> apellidos del guía (obligatorios)
     */
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    /**
     * getter del tlf del guia
     *
     * @return tlf del guia
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * setter del tlf del guia
     *
     * @param telefono -> teléfono del guía (obligatorio)
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * getter del email del guia
     *
     * @return email del guia
     */
    public String getEmail() {
        return email;
    }

    /**
     * setter del email del guia
     *
     * @param email -> correo electrónico del guía (obligatorio y único)
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * getter de la fecha de alta ddel guia
     *
     * @return fecha de alta del guia
     */
    public Date getFechaAlta() {
        return fechaAlta;
    }

    /**
     * setter de la fecha de alta del guia
     *
     * @param fechaAlta -> fecha de alta en la empresa; debe ser anterior a hoy (R3). Es java.util.Date, no LocalDate
     */
    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    /**
     * getter del conjunto de turnos que el guia hace
     *
     * @return conjunto de turnos
     */
    public Set<Turno> getTurnos() {
        return turnos;
    }

    /**
     * setter del conjunto de turnos
     *
     * @param turnos -> turnos asignados al guía; relación @OneToMany con carga perezosa (solo se puede recorrer con la sesión abierta)
     */
    public void setTurnos(Set<Turno> turnos) {
        this.turnos = turnos;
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
        hash += (idGuia != null ? idGuia.hashCode() : 0);
        return hash;
    }

    /**
     * Dos guias son iguales si tienen el mismo identificador
     * (idGuia). Método generado por NetBeans.
     *
     * @param object objeto con el que se compara
     * @return {@code true} si es un Guia con el mismo identificador
     */
    @Override
    public boolean equals(Object object) {
        // Si el identificador todavía no está asignado (null), la comparación no es fiable
        if (!(object instanceof Guia)) {
            return false;
        }
        Guia other = (Guia) object;
        if ((this.idGuia == null && other.idGuia != null) || (this.idGuia != null && !this.idGuia.equals(other.idGuia))) {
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
        return "Modelo.Guia[ idGuia=" + idGuia + " ]";
    }

}
