package ma.uir.awd.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/** Un entraînement du modèle ML et ses métriques sur le jeu de test (affiché à l'administrateur). */
@Entity
@Table(name = "entrainement_ml")
public class EntrainementMl implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_execution", nullable = false)
    private LocalDateTime dateExecution;

    @Column(nullable = false, length = 100)
    private String tache;

    @Column(nullable = false, length = 100)
    private String algorithme;

    /** Métrique principale (AUC). */
    @Column(nullable = false, length = 30)
    private String metrique;

    @Column(name = "score_modele", nullable = false, precision = 8, scale = 4)
    private BigDecimal scoreModele;

    @Column(name = "score_baseline", nullable = false, precision = 8, scale = 4)
    private BigDecimal scoreBaseline;

    @Column(name = "f1_modele", precision = 8, scale = 4)
    private BigDecimal f1Modele;

    @Column(name = "f1_baseline", precision = 8, scale = 4)
    private BigDecimal f1Baseline;

    @Column(name = "precision_modele", precision = 8, scale = 4)
    private BigDecimal precisionModele;

    @Column(name = "rappel_modele", precision = 8, scale = 4)
    private BigDecimal rappelModele;

    @Column(precision = 8, scale = 4)
    private BigDecimal seuil;

    @Column(name = "taux_retard_test", precision = 8, scale = 4)
    private BigDecimal tauxRetardTest;

    @Column(length = 150)
    private String decoupage;

    @Column(name = "nb_train", nullable = false)
    private int nbTrain;

    @Column(name = "nb_test", nullable = false)
    private int nbTest;

    @Column(name = "chemin_modele", nullable = false, length = 255)
    private String cheminModele;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getDateExecution() { return dateExecution; }
    public void setDateExecution(LocalDateTime dateExecution) { this.dateExecution = dateExecution; }
    public String getTache() { return tache; }
    public void setTache(String tache) { this.tache = tache; }
    public String getAlgorithme() { return algorithme; }
    public void setAlgorithme(String algorithme) { this.algorithme = algorithme; }
    public String getMetrique() { return metrique; }
    public void setMetrique(String metrique) { this.metrique = metrique; }
    public BigDecimal getScoreModele() { return scoreModele; }
    public void setScoreModele(BigDecimal scoreModele) { this.scoreModele = scoreModele; }
    public BigDecimal getScoreBaseline() { return scoreBaseline; }
    public void setScoreBaseline(BigDecimal scoreBaseline) { this.scoreBaseline = scoreBaseline; }
    public BigDecimal getF1Modele() { return f1Modele; }
    public void setF1Modele(BigDecimal f1Modele) { this.f1Modele = f1Modele; }
    public BigDecimal getF1Baseline() { return f1Baseline; }
    public void setF1Baseline(BigDecimal f1Baseline) { this.f1Baseline = f1Baseline; }
    public BigDecimal getPrecisionModele() { return precisionModele; }
    public void setPrecisionModele(BigDecimal precisionModele) { this.precisionModele = precisionModele; }
    public BigDecimal getRappelModele() { return rappelModele; }
    public void setRappelModele(BigDecimal rappelModele) { this.rappelModele = rappelModele; }
    public BigDecimal getSeuil() { return seuil; }
    public void setSeuil(BigDecimal seuil) { this.seuil = seuil; }
    public BigDecimal getTauxRetardTest() { return tauxRetardTest; }
    public void setTauxRetardTest(BigDecimal tauxRetardTest) { this.tauxRetardTest = tauxRetardTest; }
    public String getDecoupage() { return decoupage; }
    public void setDecoupage(String decoupage) { this.decoupage = decoupage; }
    public int getNbTrain() { return nbTrain; }
    public void setNbTrain(int nbTrain) { this.nbTrain = nbTrain; }
    public int getNbTest() { return nbTest; }
    public void setNbTest(int nbTest) { this.nbTest = nbTest; }
    public String getCheminModele() { return cheminModele; }
    public void setCheminModele(String cheminModele) { this.cheminModele = cheminModele; }
}
