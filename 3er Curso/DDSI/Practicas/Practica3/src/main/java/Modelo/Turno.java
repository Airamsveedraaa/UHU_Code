/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidad JPA que representa un turno (una sesión concreta de una aventura en
 * una fecha y hora, con un guía) de la tabla TURNO. La clave primaria es
 * idTurno ({@code @Id}).
 * <p>
 * Relaciones: cada turno pertenece a una aventura y tiene un guía
 * ({@code @ManyToOne} con {@code @JoinColumn} a las columnas idAventura e idGuia; se cargan
 * siempre junto al turno) y tiene muchas reservas ({@code @OneToMany}). Las
 * {@code @NamedQuery} Turno.findByAventura y Turno.findByGuia son propias y las usan
 * las reglas R4 y R5.
 *
 * @author Airam
 */
@Entity
@Table(name = "TURNO")
@NamedQueries({
    @NamedQuery(name = "Turno.findAll", query = "SELECT t FROM Turno t"),
    @NamedQuery(name = "Turno.findByIdTurno", query = "SELECT t FROM Turno t WHERE t.idTurno = :idTurno"),
    @NamedQuery(name = "Turno.findByFechaHora", query = "SELECT t FROM Turno t WHERE t.fechaHora = :fechaHora"),
    @NamedQuery(name = "Turno.findByAventura", query = "SELECT t FROM Turno t WHERE t.aventura.idAventura = :idAventura ORDER BY t.fechaHora"),
    @NamedQuery(name = "Turno.findByGuia", query = "SELECT t FROM Turno t WHERE t.guia.idGuia = :idGuia"),
    @NamedQuery(name = "Turno.findByCapacidad", query = "SELECT t FROM Turno t WHERE t.capacidad = :capacidad")})

public class Turno implements Serializable {

    /** Versión de serialización (la entidad implementa Serializable). */
    private static final long serialVersionUID = 1L;
    /** Identificador del turno (por ejemplo "T0001"); clave primaria. */
    @Id
    @Basic(optional = false)
    @Column(name = "idTurno")
    private String idTurno;
    /** Fecha y hora de inicio del turno. */
    @Basic(optional = false)
    @Column(name = "fechaHora")
    private LocalDateTime fechaHora;
    /** Número máximo de reservas confirmadas (R8); mayor que 0. */
    @Basic(optional = false)
    @Column(name = "capacidad")
    private short capacidad;
    /** Aventura a la que pertenece el turno (@ManyToOne, columna idAventura). */
    @JoinColumn(name = "idAventura", referencedColumnName = "idAventura")
    @ManyToOne(optional = false)
    private Aventura aventura;
    /** Guía que realiza el turno (@ManyToOne, columna idGuia). */
    @JoinColumn(name = "idGuia", referencedColumnName = "idGuia")
    @ManyToOne(optional = false)
    private Guia guia;
    /** Reservas del turno; relación @OneToMany con carga perezosa (solo se puede recorrer con la sesión abierta). */
    @OneToMany(mappedBy = "turno")
    private Set<Reserva> reservas = new HashSet<Reserva>();

    /**
     * Constructor vacio de la clase
     */
    public Turno() {
    }

    /**
     * Constructor con un unico parametro de la clase
     *
     * @param idTurno -> id del turno
     */
    public Turno(String idTurno) {
        this.idTurno = idTurno;
    }

    /**
     * Constructor parametrizado de la clase
     *
     * @param idTurno -> identificador del turno (por ejemplo "T0001"); clave primaria
     * @param fechaHora -> fecha y hora del turno
     * @param capacidad -> capaacidad del turno
     */
    public Turno(String idTurno, LocalDateTime fechaHora, short capacidad) {
        this.idTurno = idTurno;
        this.fechaHora = fechaHora;
        this.capacidad = capacidad;
    }

    /**
     * Constructor totalmente parametrizado de la clase
     *
     * @param idTurno -> identificador del turno (por ejemplo "T0001"); clave primaria
     * @param fechaHora -> fecha y hora de inicio del turno
     * @param capacidad -> número máximo de reservas confirmadas (R8); mayor que 0
     * @param aventura -> aventura a la que pertenece el turno
     * @param guia -> guia que lleva el turno
     */
    public Turno(String idTurno, LocalDateTime fechaHora, short capacidad, Aventura aventura, Guia guia) {
        this.idTurno = idTurno;
        this.fechaHora = fechaHora;
        this.capacidad = capacidad;
        this.aventura = aventura;
        this.guia = guia;
    }

    /**
     * getter del id del turno
     *
     * @return id del turno
     */
    public String getIdTurno() {
        return idTurno;
    }

    /**
     * setter del id del turno
     *
     * @param idTurno -> identificador del turno (por ejemplo "T0001"); clave primaria
     */
    public void setIdTurno(String idTurno) {
        this.idTurno = idTurno;
    }

    /**
     * getter de la fecha y hora del turno
     *
     * @return fecha y hora del turno
     */
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    /**
     * setter de la fecha y hora del turno
     *
     * @param fechaHora -> fecha y hora de inicio del turno
     */
    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    /**
     * getter de la capacidad del turno
     *
     * @return capacidad del turno
     */
    public short getCapacidad() {
        return capacidad;
    }

    /**
     * setter de la capacidad del turno
     *
     * @param capacidad -> número máximo de reservas confirmadas (R8); mayor que 0
     */
    public void setCapacidad(short capacidad) {
        this.capacidad = capacidad;
    }

    /**
     * getter de la aventura a la que pertenece el turno
     *
     * @return aventura a la que pertenece el turno
     */
    public Aventura getAventura() {
        return aventura;
    }

    /**
     * setter de la aventura a la que pertenece el turno
     *
     * @param aventura -> aventura a la que pertenece el turno (@ManyToOne, columna idAventura)
     */
    public void setAventura(Aventura aventura) {
        this.aventura = aventura;
    }

    /**
     * getter del guia que lleva el turno
     *
     * @return guia que lleva el turno
     */
    public Guia getGuia() {
        return guia;
    }

    /**
     * setter del guia que lleva el turno
     *
     * @param guia -> guía que realiza el turno (@ManyToOne, columna idGuia)
     */
    public void setGuia(Guia guia) {
        this.guia = guia;
    }

    /**
     * getter del conjunto de reservas
     *
     * @return conjunto de reservas
     */
    public Set<Reserva> getReservas() {
        return reservas;
    }

    /**
     * setter del conjunto de reservas
     *
     * @param reservas -> reservas del turno; relación @OneToMany con carga perezosa (solo se puede recorrer con la sesión abierta)
     */
    public void setReservas(Set<Reserva> reservas) {
        this.reservas = reservas;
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
        hash += (idTurno != null ? idTurno.hashCode() : 0);
        return hash;
    }

    /**
     * Dos turnos son iguales si tienen el mismo identificador
     * (idTurno). Método generado por NetBeans.
     *
     * @param object objeto con el que se compara
     * @return {@code true} si es un Turno con el mismo identificador
     */
    @Override
    public boolean equals(Object object) {
        // Si el identificador todavía no está asignado (null), la comparación no es fiable
        if (!(object instanceof Turno)) {
            return false;
        }
        Turno other = (Turno) object;
        if ((this.idTurno == null && other.idTurno != null) || (this.idTurno != null && !this.idTurno.equals(other.idTurno))) {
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
        return "Modelo.Turno[ idTurno=" + idTurno + " ]";
    }

}
