/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gestion_stock;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

/**
 *
 * @author Alexandro COCOUVI
 */
@Entity
@Table(name = "colis")
@NamedQueries({
    @NamedQuery(name = "Colis.findAll", query = "SELECT c FROM Colis c"),
    @NamedQuery(name = "Colis.findByReference", query = "SELECT c FROM Colis c WHERE c.reference = :reference"),
    @NamedQuery(name = "Colis.findByNomcolis", query = "SELECT c FROM Colis c WHERE c.nomcolis = :nomcolis"),
    @NamedQuery(name = "Colis.findByPoidscolis", query = "SELECT c FROM Colis c WHERE c.poidscolis = :poidscolis"),
    @NamedQuery(name = "Colis.findByIdtype", query = "SELECT c FROM Colis c WHERE c.idtype = :idtype"),
    @NamedQuery(name = "Colis.findByIdclient", query = "SELECT c FROM Colis c WHERE c.idclient = :idclient")})
public class Colis implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Reference")
    private Integer reference;
    @Basic(optional = false)
    @Column(name = "Nom_colis")
    private String nomcolis;
    @Basic(optional = false)
    @Column(name = "Poids_colis")
    private int poidscolis;
    @Basic(optional = false)
    @Column(name = "Id_type")
    private int idtype;
    @Basic(optional = false)
    @Column(name = "Id_client")
    private int idclient;

    public Colis() {
    }

    public Colis(Integer reference) {
        this.reference = reference;
    }

    public Colis(Integer reference, String nomcolis, int poidscolis, int idtype, int idclient) {
        this.reference = reference;
        this.nomcolis = nomcolis;
        this.poidscolis = poidscolis;
        this.idtype = idtype;
        this.idclient = idclient;
    }

    public Integer getReference() {
        return reference;
    }

    public void setReference(Integer reference) {
        this.reference = reference;
    }

    public String getNomcolis() {
        return nomcolis;
    }

    public void setNomcolis(String nomcolis) {
        this.nomcolis = nomcolis;
    }

    public int getPoidscolis() {
        return poidscolis;
    }

    public void setPoidscolis(int poidscolis) {
        this.poidscolis = poidscolis;
    }

    public int getIdtype() {
        return idtype;
    }

    public void setIdtype(int idtype) {
        this.idtype = idtype;
    }

    public int getIdclient() {
        return idclient;
    }

    public void setIdclient(int idclient) {
        this.idclient = idclient;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (reference != null ? reference.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Colis)) {
            return false;
        }
        Colis other = (Colis) object;
        if ((this.reference == null && other.reference != null) || (this.reference != null && !this.reference.equals(other.reference))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "gestion_stock.Colis[ reference=" + reference + " ]";
    }
    
}
