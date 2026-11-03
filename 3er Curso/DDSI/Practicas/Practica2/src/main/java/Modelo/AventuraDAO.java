/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Clase Aventura generada automaticamente para hibernate y poder usarla contra
 * la BD
 *
 * @author Airam
 */
@Entity
@Table(name = "AVENTURA")
@NamedQueries({
    @NamedQuery(name = "Aventura.findAll", query = "SELECT a FROM Aventura a"),
    @NamedQuery(name = "Aventura.findByIdAventura", query = "SELECT a FROM Aventura a WHERE a.idAventura = :idAventura"),
    @NamedQuery(name = "Aventura.findByNombre", query = "SELECT a FROM Aventura a WHERE a.nombre = :nombre"),
    @NamedQuery(name = "Aventura.findByTipo", query = "SELECT a FROM Aventura a WHERE a.tipo = :tipo"),
    @NamedQuery(name = "Aventura.findByDificultad", query = "SELECT a FROM Aventura a WHERE a.dificultad = :dificultad"),
    @NamedQuery(name = "Aventura.findByDuracion", query = "SELECT a FROM Aventura a WHERE a.duracion = :duracion"),
    @NamedQuery(name = "Aventura.findByPrecio", query = "SELECT a FROM Aventura a WHERE a.precio = :precio"),
    @NamedQuery(name = "Aventura.findByEdadMinima", query = "SELECT a FROM Aventura a WHERE a.edadMinima = :edadMinima")})
public class AventuraDAO implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "idAventura")
    private String idAventura;
    @Basic(optional = false)
    @Column(name = "nombre")
    private String nombre;
    @Lob
    @Column(name = "descripcion")
    private String descripcion;
    @Basic(optional = false)
    @Column(name = "tipo")
    private String tipo;
    @Basic(optional = false)
    @Column(name = "dificultad")
    private String dificultad;
    @Basic(optional = false)
    @Column(name = "duracion")
    private short duracion;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @Column(name = "precio")
    private BigDecimal precio;
    @Basic(optional = false)
    @Column(name = "edadMinima")
    private short edadMinima;
    @OneToMany(mappedBy = "aventura")
    private Set<Turno> turnos = new HashSet<Turno>();

    /**
     * Constructor vacio de la clase Aventura
     */
    public AventuraDAO() {
    }

    /**
     * Constructor con un unico parametro de la clase Aventura
     *
     * @param idAventura -> identificador de la aventura
     */
    public AventuraDAO(String idAventura) {
        this.idAventura = idAventura;
    }

    /**
     * Constructor parametrizado de la clase Aventura
     *
     * @param idAventura -> identificador de la aventura
     * @param nombre -> nombre de la aventura
     * @param tipo -> tipo de la aventura
     * @param dificultad -> dificultad de la aventura
     * @param duracion -> duracion de la aventura
     * @param precio -> precio de la aventura
     * @param edadMinima -> edadMinima para ir a la aventura
     */
    public AventuraDAO(String idAventura, String nombre, String tipo, String dificultad, short duracion, BigDecimal precio, short edadMinima) {
        this.idAventura = idAventura;
        this.nombre = nombre;
        this.tipo = tipo;
        this.dificultad = dificultad;
        this.duracion = duracion;
        this.precio = precio;
        this.edadMinima = edadMinima;
    }

    /**
     * getter del identificador de la aventura
     *
     * @return id de la aventura
     */
    public String getIdAventura() {
        return idAventura;
    }

    /**
     * setter del id de la aventura
     *
     * @param idAventura
     */
    public void setIdAventura(String idAventura) {
        this.idAventura = idAventura;
    }

    /**
     * getter del nombre de la aventura
     *
     * @return nombre de la aventura
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * setter del nombbre de la aventura
     *
     * @param nombre
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * getter de la descripcion de la aventura
     *
     * @return descripcion de la aventura
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     *setter de la descripcion de la aventura
     * @param descripcion
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * getter del tipo de aventura
     * @return tipo de aventura
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * setter del tipo de la aventura
     * @param tipo 
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * getter de la dificultad de la aventura
     * @return dificultad de la aventura
     */
    public String getDificultad() {
        return dificultad;
    }

    /**
     * setter de la dificultad de la aventura
     * @param dificultad 
     */
    public void setDificultad(String dificultad) {
        this.dificultad = dificultad;
    }

    /**
     * getter de la duracion de la aventura
     * @return duracion de la aventura
     */
    public short getDuracion() {
        return duracion;
    }

    /**
     * setter de la duracion de la aventura
     * @param duracion 
     */
    public void setDuracion(short duracion) {
        this.duracion = duracion;
    }

    /**
     * getter del precio de la aventura
     * @return precio de la aventura
     */
    public BigDecimal getPrecio() {
        return precio;
    }

    /**
     * setter del precio de la aventura
     * @param precio 
     */
    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    /**
     * getter de la edad minima requerida para ir a la aventura
     * @return edad minima de la aventura
     */
    public short getEdadMinima() {
        return edadMinima;
    }

    /**
     * setter de la edad minima para ir a la aventura
     * @param edadMinima 
     */
    public void setEdadMinima(short edadMinima) {
        this.edadMinima = edadMinima;
    }

    /**
     * getter de los turnos de la aventura
     * @return Set de turnos de la aventura
     */
    public Set<Turno> getTurnos() {
        return turnos;
    }

    /**
     * setter de los turnos de la aventura
     * @param turnos 
     */
    public void setTurnos(Set<Turno> turnos) {
        this.turnos = turnos;
    }

    //Metodos heredados por la propia creaacion de la clase para hibernate
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idAventura != null ? idAventura.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof AventuraDAO)) {
            return false;
        }
        AventuraDAO other = (AventuraDAO) object;
        if ((this.idAventura == null && other.idAventura != null) || (this.idAventura != null && !this.idAventura.equals(other.idAventura))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Modelo.Aventura[ idAventura=" + idAventura + " ]";
    }

}
