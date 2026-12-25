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
 * Clase Reserva generada automaticamente para hibernate y poder usarla contra
 * la BD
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

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "idReserva")
    private String idReserva;
    @Basic(optional = false)
    @Column(name = "fechaReserva")
    private LocalDateTime fechaReserva;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @Column(name = "importe")
    private BigDecimal importe;
    @Basic(optional = false)
    @Column(name = "estado")
    private String estado;
    @Column(name = "valoracion")
    private Short valoracion;
    @JoinColumn(name = "idCliente", referencedColumnName = "idCliente")
    @ManyToOne(optional = false)
    private Cliente cliente;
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
     * @param idReserva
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
     * @param idReserva
     * @param fechaReserva
     * @param importe
     * @param estado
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
     * @param idReserva 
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
     * @param fechaReserva 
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
     * @param importe 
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
     * @param estado 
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
     * @param valoracion 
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
     * @param cliente 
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
     * @param turno 
     */
    public void setTurno(Turno turno) {
        this.turno = turno;
    }

    //Metodos heredados por la propia creaacion de la clase para hibernate
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idReserva != null ? idReserva.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Reserva)) {
            return false;
        }
        Reserva other = (Reserva) object;
        if ((this.idReserva == null && other.idReserva != null) || (this.idReserva != null && !this.idReserva.equals(other.idReserva))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Modelo.Reserva[ idReserva=" + idReserva + " ]";
    }

}
