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
 * Entidad JPA que representa una aventura (actividad de turismo activo) de la
 * tabla AVENTURA. Cada atributo corresponde a una columna ({@code @Column}) y la clave
 * primaria es idAventura ({@code @Id}).
 * <p>
 * Relaciones: una aventura tiene muchos turnos ({@code @OneToMany}, atributo
 * "aventura" de Turno). Las {@code @NamedQuery} son consultas HQL con nombre que se
 * usan desde los DAO con createNamedQuery("Aventura.findAll"...).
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
public class Aventura implements Serializable {

    /** Versión de serialización (la entidad implementa Serializable). */
    private static final long serialVersionUID = 1L;
    /** Identificador de la aventura (por ejemplo "AV001"); clave primaria. */
    @Id
    @Basic(optional = false)
    @Column(name = "idAventura")
    private String idAventura;
    /** Nombre de la aventura (obligatorio, máximo 100 caracteres). */
    @Basic(optional = false)
    @Column(name = "nombre")
    private String nombre;
    /** Descripción de la aventura (opcional). */
    @Lob
    @Column(name = "descripcion")
    private String descripcion;
    /** Tipo de actividad (SENDERISMO, KAYAK, ESCALADA...). */
    @Basic(optional = false)
    @Column(name = "tipo")
    private String tipo;
    /** Dificultad: BAJA, MEDIA o ALTA. */
    @Basic(optional = false)
    @Column(name = "dificultad")
    private String dificultad;
    /** Duración de cada turno en minutos (mayor que 0). */
    @Basic(optional = false)
    @Column(name = "duracion")
    private short duracion;
    /** Precio actual de la aventura; es el importe de las reservas nuevas (R9). */
    @Basic(optional = false)
    @Column(name = "precio")
    private BigDecimal precio;
    /** Edad mínima para participar (R7). */
    @Basic(optional = false)
    @Column(name = "edadMinima")
    private short edadMinima;
    /** Turnos programados de la aventura; relación @OneToMany con carga perezosa (solo se puede recorrer con la sesión abierta). */
    @OneToMany(mappedBy = "aventura")
    private Set<Turno> turnos = new HashSet<Turno>();

    /**
     * Constructor vacio de la clase Aventura
     */
    public Aventura() {
    }

    /**
     * Constructor con un unico parametro de la clase Aventura
     *
     * @param idAventura -> identificador de la aventura
     */
    public Aventura(String idAventura) {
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
    public Aventura(String idAventura, String nombre, String tipo, String dificultad, short duracion, BigDecimal precio, short edadMinima) {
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
     * @param idAventura -> identificador de la aventura (por ejemplo "AV001"); clave primaria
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
     * @param nombre -> nombre de la aventura (obligatorio, máximo 100 caracteres)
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
     * @param descripcion -> descripción de la aventura (opcional)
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
     * @param tipo -> tipo de actividad (SENDERISMO, KAYAK, ESCALADA...)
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
     * @param dificultad -> dificultad: BAJA, MEDIA o ALTA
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
     * @param duracion -> duración de cada turno en minutos (mayor que 0)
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
     * @param precio -> precio actual de la aventura; es el importe de las reservas nuevas (R9)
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
     * @param edadMinima -> edad mínima para participar (R7)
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
     * @param turnos -> turnos programados de la aventura; relación @OneToMany con carga perezosa (solo se puede recorrer con la sesión abierta)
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
        hash += (idAventura != null ? idAventura.hashCode() : 0);
        return hash;
    }

    /**
     * Dos aventuras son iguales si tienen el mismo identificador
     * (idAventura). Método generado por NetBeans.
     *
     * @param object objeto con el que se compara
     * @return {@code true} si es un Aventura con el mismo identificador
     */
    @Override
    public boolean equals(Object object) {
        // Si el identificador todavía no está asignado (null), la comparación no es fiable
        if (!(object instanceof Aventura)) {
            return false;
        }
        Aventura other = (Aventura) object;
        if ((this.idAventura == null && other.idAventura != null) || (this.idAventura != null && !this.idAventura.equals(other.idAventura))) {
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
        return "Modelo.Aventura[ idAventura=" + idAventura + " ]";
    }

}
