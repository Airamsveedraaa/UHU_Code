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
 * Clase Cliente generada automaticamente para hibernate y poder usarla contra
 * la BD
 *
 * @author Airam
 */
@Entity
@Table(name = "CLIENTE")
@NamedNativeQueries({
    @NamedNativeQuery(name = "Cliente.findPorIdioma", query = "SELECT * FROM CLIENTE C WHERE C.IDIOMAPREFERIDO= :idiomaPreferido", resultClass = ClienteDAO.class)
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
public class ClienteDAO implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Column(name = "idCliente")
    private String idCliente;
    @Basic(optional = false)
    @Column(name = "nombre")
    private String nombre;
    @Basic(optional = false)
    @Column(name = "apellidos")
    private String apellidos;
    @Column(name = "telefono")
    private String telefono;
    @Basic(optional = false)
    @Column(name = "fechaNacimiento")
    private LocalDate fechaNacimiento;
    @Column(name = "email")
    private String email;
    @Basic(optional = false)
    @Column(name = "idiomaPreferido")
    private String idiomaPreferido;
    @Basic(optional = false)
    @Column(name = "categoria")
    private String categoria;
    @OneToMany(mappedBy = "cliente")
    private Set<Reserva> reservas = new HashSet<Reserva>();

    /**
     * Constructor vacio
     */
    public ClienteDAO() {
    }

    /**
     * Constructor con un unico parametro de la clase cliente
     *
     * @param idCliente -> identificador del cliente
     */
    public ClienteDAO(String idCliente) {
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
    public ClienteDAO(String idCliente, String nombre, String apellidos, LocalDate fechaNacimiento, String idiomaPreferido, String categoria) {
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
     * @param idCliente
     * @param nombre
     * @param apellidos
     * @param telefono -> telefono del cliente
     * @param fechaNacimiento
     * @param email -> email del cliente
     * @param idiomaPreferido
     * @param categoria
     */
    public ClienteDAO(String idCliente, String nombre, String apellidos, String telefono, LocalDate fechaNacimiento, String email, String idiomaPreferido, String categoria) {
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
     * @param idCliente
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
     * @param nombre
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
     * @param apellidos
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
     * @param telefono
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
     * @param fechaNacimiento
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
     * @param email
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
     * @param idiomaPreferido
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
     * @param categoria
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
     * @param reservaSet
     */
    public void setReservas(Set<Reserva> reservaSet) {
        this.reservas = reservaSet;
    }

    //Metodos heredados por la propia creaacion de la clase para hibernate
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idCliente != null ? idCliente.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ClienteDAO)) {
            return false;
        }
        ClienteDAO other = (ClienteDAO) object;
        if ((this.idCliente == null && other.idCliente != null) || (this.idCliente != null && !this.idCliente.equals(other.idCliente))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Modelo.Cliente[ idCliente=" + idCliente + " ]";
    }

}
