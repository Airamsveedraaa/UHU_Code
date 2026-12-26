/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa la reserva de un cliente en un turno, de la tabla
 * RESERVA. La clave primaria es idReserva ({@code @Id}).
 * <p>
 * Relaciones: cada reserva es de un cliente y de un turno ({@code @ManyToOne} con
 * {@code @JoinColumn} a las columnas idCliente e idTurno). La {@code @NamedQuery}
 * Reserva.findByTurno es propia y la usa la ventana de reservas.
 *
 * @author Airam
 */
@Entity
@Table(name = "RESERVA")
@NamedQueries({
    @NamedQuery(name = "Reserva.findAll", query = "SELECT r FROM Reserva r"),
    @NamedQuery(name = "Reserva.findByIdReserva", query = "SELECT r FROM Reserva r WHERE r.idReserva = :idReserva"),
    @NamedQuery(name = "Reserva.findByFechaReserva", query = "SELECT r FROM Reserva r WHERE r.fechaReserva = :fechaReserva"),
    @NamedQuery(name = "Reserva.findByImporte", query = "SELECT r FROM Reserva r WHERE r.importe = :importe"),
    @NamedQuery(name = "Reserva.findByEstado", query = "SELECT r FROM Reserva r WHERE r.estado = :estado"),
    @NamedQuery(name = "Reserva.findByTurno", query = "SELECT r FROM Reserva r WHERE r.turno.idTurno = :idTurno ORDER BY r.idReserva"),
    @NamedQuery(name = "Reserva.findByValoracion", query = "SELECT r FROM Reserva r WHERE r.valoracion = :valoracion")})
public class Reserva implements Serializable {

    /** Versión de serialización (la entidad implementa Serializable). */
    private static final long serialVersionUID = 1L;
    /** Identificador de la reserva (por ejemplo "R0001"); clave primaria. */
    @Id
    @Basic(optional = false)
    @Column(name = "idReserva")
    private String idReserva;
    /** Fecha y hora en que se hizo la reserva (el instante del alta). */
    @Basic(optional = false)
    @Column(name = "fechaReserva")
    private LocalDateTime fechaReserva;
    /** Importe cobrado: el precio de la aventura en el momento de reservar (R9). */
    @Basic(optional = false)
    @Column(name = "importe")
    private BigDecimal importe;
    /** Estado de la reserva: PENDIENTE, CONFIRMADA o CANCELADA. */
    @Basic(optional = false)
    @Column(name = "estado")
    private String estado;
    /** Valoración de 1 a 5, o null si no está valorada (R10). */
    @Column(name = "valoracion")
    private Short valoracion;
    /** Cliente que hace la reserva (@ManyToOne, columna idCliente). */
    @JoinColumn(name = "idCliente", referencedColumnName = "idCliente")
    @ManyToOne(optional = false)
    private Cliente cliente;
    /** Turno reservado (@ManyToOne, columna idTurno). */
    @JoinColumn(name = "idTurno", referencedColumnName = "idTurno")
    @ManyToOne(optional = false)
    private Turno turno;

    /**
     * Constructor vacio de la clase
     */
    public Reserva() {
    }

    /**
     * Constructor con un unico parametro de la clase
     *
     * @param idReserva -> id de la reserva
     */
    public Reserva(String idReserva) {
        this.idReserva = idReserva;
    }

    /**
     * Constructor parametrizado de la clase
     *
     * @param idReserva -> identificador de la reserva (por ejemplo "R0001"); clave primaria
     * @param fechaReserva -> fecha de la reserva
     * @param importe -> importe de la reserva
     * @param estado -> estado de la reserva
     */
    public Reserva(String idReserva, LocalDateTime fechaReserva, BigDecimal importe, String estado) {
        this.idReserva = idReserva;
        this.fechaReserva = fechaReserva;
        this.importe = importe;
        this.estado = estado;
    }

    /**
     * Constructor totalmente parametrizado de la reserva
     *
     * @param idReserva -> identificador de la reserva (por ejemplo "R0001"); clave primaria
     * @param fechaReserva -> fecha y hora en que se hizo la reserva (el instante del alta)
     * @param importe -> importe cobrado: el precio de la aventura en el momento de reservar (R9)
     * @param estado -> estado de la reserva: PENDIENTE, CONFIRMADA o CANCELADA
     * @param valoracion -> valoracion de la reserva
     * @param cliente -> cliente que ha hecho la reserva
     * @param turno -> turno al que pertenece la reserva
     */
    public Reserva(String idReserva, LocalDateTime fechaReserva, BigDecimal importe, String estado,
            Short valoracion, Cliente cliente, Turno turno) {
        this.idReserva = idReserva;
        this.fechaReserva = fechaReserva;
        this.importe = importe;
        this.estado = estado;
        this.valoracion = valoracion;
        this.cliente = cliente;
        this.turno = turno;
    }

    /**
     * getter del id de la reserva
     * @return id de la reserva
     */
    public String getIdReserva() {
        return idReserva;
    }

    /**
     * setter del id de la reserva
     * @param idReserva -> identificador de la reserva (por ejemplo "R0001"); clave primaria
     */
    public void setIdReserva(String idReserva) {
        this.idReserva = idReserva;
    }

    /**
     * getter de la fecha de la reserva
     * @return fecha de la reserva
     */
    public LocalDateTime getFechaReserva() {
        return fechaReserva;
    }

    /**
     * setter de la fecha de la reserva
     * @param fechaReserva -> fecha y hora en que se hizo la reserva (el instante del alta)
     */
    public void setFechaReserva(LocalDateTime fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    /**
     * getter del importe de la reserva
     * @return importe de la reserva
     */
    public BigDecimal getImporte() {
        return importe;
    }

    /**
     * setter del importe de la reserva
     * @param importe -> importe cobrado: el precio de la aventura en el momento de reservar (R9)
     */
    public void setImporte(BigDecimal importe) {
        this.importe = importe;
    }

    /**
     * getter del estado de la reserva
     * @return estado de la reserva
     */
    public String getEstado() {
        return estado;
    }

    /**
     * setter del estado de la reserva
     * @param estado -> estado de la reserva: PENDIENTE, CONFIRMADA o CANCELADA
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * getter de la valoracion de la reserva
     * @return valoracion de la reserva
     */
    public Short getValoracion() {
        return valoracion;
    }

    /**
     * setter de la valoracion de la reserva
     * @param valoracion -> valoración de 1 a 5, o null si no está valorada (R10)
     */
    public void setValoracion(Short valoracion) {
        this.valoracion = valoracion;
    }

    /**
     * getter del cliente que ha hecho la reserva
     * @return cliente que ha hecho la reserva
     */
    public Cliente getCliente() {
        return cliente;
    }

    /**
     * setter del cliente que ha hecho la reserva
     * @param cliente -> cliente que hace la reserva (@ManyToOne, columna idCliente)
     */
    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    /**
     * getter del turno al que pertenece la reserva
     * @return turno al que pertenece la reserva
     */
    public Turno getTurno() {
        return turno;
    }

    /**
     * setter del turno al que pertenece la reserva
     * @param turno -> turno reservado (@ManyToOne, columna idTurno)
     */
    public void setTurno(Turno turno) {
        this.turno = turno;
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
        hash += (idReserva != null ? idReserva.hashCode() : 0);
        return hash;
    }

    /**
     * Dos reservas son iguales si tienen el mismo identificador
     * (idReserva). Método generado por NetBeans.
     *
     * @param object objeto con el que se compara
     * @return {@code true} si es un Reserva con el mismo identificador
     */
    @Override
    public boolean equals(Object object) {
        // Si el identificador todavía no está asignado (null), la comparación no es fiable
        if (!(object instanceof Reserva)) {
            return false;
        }
        Reserva other = (Reserva) object;
        if ((this.idReserva == null && other.idReserva != null) || (this.idReserva != null && !this.idReserva.equals(other.idReserva))) {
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
        return "Modelo.Reserva[ idReserva=" + idReserva + " ]";
    }

}
