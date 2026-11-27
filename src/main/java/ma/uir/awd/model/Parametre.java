package ma.uir.awd.model;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "parametre")
public class Parametre implements Serializable {
    @Id
    @Column(name = "cle", length = 50)
    private String cle;
    @Column(name = "valeur", nullable = false, length = 255)
    private String valeur;
    public String getCle() { return cle; }
    public void setCle(String cle) { this.cle = cle; }
    public String getValeur() { return valeur; }
    public void setValeur(String valeur) { this.valeur = valeur; }
}
