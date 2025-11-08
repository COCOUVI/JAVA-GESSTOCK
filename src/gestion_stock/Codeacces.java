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
@Table(name = "codeacces")
@NamedQueries({
    @NamedQuery(name = "Codeacces.findAll", query = "SELECT c FROM Codeacces c"),
    @NamedQuery(name = "Codeacces.findByIdcode", query = "SELECT c FROM Codeacces c WHERE c.idcode = :idcode"),
    @NamedQuery(name = "Codeacces.findByCleacces", query = "SELECT c FROM Codeacces c WHERE c.cleacces = :cleacces"),
    @NamedQuery(name = "Codeacces.findByDureecode", query = "SELECT c FROM Codeacces c WHERE c.dureecode = :dureecode")})
public class Codeacces implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "Id_code")
    private Integer idcode;
    @Basic(optional = false)
    @Column(name = "Cle_acces")
    private String cleacces;
    @Basic(optional = false)
    @Column(name = "Duree_code")
    private int dureecode;

    public Codeacces() {
    }

    public Codeacces(Integer idcode) {
        this.idcode = idcode;
    }

    public Codeacces(Integer idcode, String cleacces, int dureecode) {
        this.idcode = idcode;
        this.cleacces = cleacces;
        this.dureecode = dureecode;
    }

    public Integer getIdcode() {
        return idcode;
    }

    public void setIdcode(Integer idcode) {
        this.idcode = idcode;
    }

    public String getCleacces() {
        return cleacces;
    }

    public void setCleacces(String cleacces) {
        this.cleacces = cleacces;
    }

    public int getDureecode() {
        return dureecode;
    }

    public void setDureecode(int dureecode) {
        this.dureecode = dureecode;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idcode != null ? idcode.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Codeacces)) {
            return false;
        }
        Codeacces other = (Codeacces) object;
        if ((this.idcode == null && other.idcode != null) || (this.idcode != null && !this.idcode.equals(other.idcode))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "gestion_stock.Codeacces[ idcode=" + idcode + " ]";
    }
    
}
