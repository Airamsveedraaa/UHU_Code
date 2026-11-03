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
 * Clase Guia generada automaticamente para hibernate y poder usarla contra la
 * BD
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
public class GuiaDAO implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "idGuia")
    private String idGuia;
    @Basic(optional = false)
    @Column(name = "nombre")
    private String nombre;
    @Basic(optional = false)
    @Column(name = "apellidos")
    private String apellidos;
    @Basic(optional = false)
    @Column(name = "telefono")
    private String telefono;
    @Basic(optional = false)
    @Column(name = "email")
    private String email;
    @Basic(optional = false)
    @Column(name = "fechaAlta")
    private Date fechaAlta;
    @OneToMany(mappedBy = "guia")
    private Set<Turno> turnos = new HashSet<Turno>();

    /**
     * Constructor vacio de la clase
     */
    public GuiaDAO() {
    }

    /**
     * Constructor con unico parametro de la clase
     *
     * @param idGuia -> id del guia
     */
    public GuiaDAO(String idGuia) {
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
    public GuiaDAO(String idGuia, String nombre, String apellidos, String telefono, String email, Date fechaAlta) {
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
     * @param idGuia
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
     * @param nombre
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
     * @param apellidos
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
     * @param telefono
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
     * @param email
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
     * @param fechaAlta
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
     * @param turnos
     */
    public void setTurnos(Set<Turno> turnos) {
        this.turnos = turnos;
    }

    //Metodos heredados por la propia creaacion de la clase para hibernate
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idGuia != null ? idGuia.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof GuiaDAO)) {
            return false;
        }
        GuiaDAO other = (GuiaDAO) object;
        if ((this.idGuia == null && other.idGuia != null) || (this.idGuia != null && !this.idGuia.equals(other.idGuia))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Modelo.Guia[ idGuia=" + idGuia + " ]";
    }

}
