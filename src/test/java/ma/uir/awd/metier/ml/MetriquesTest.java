package ma.uir.awd.metier.ml;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MetriquesTest {

    private static final boolean[] Y = {true, true, false, false, false};

    @Test
    void aucParfaiteQuandLesRetardsOntLesPlusHautsScores() {
        assertEquals(1.0, Metriques.auc(new double[] {0.9, 0.8, 0.3, 0.2, 0.1}, Y), 1e-9);
    }

    @Test
    void aucDuHasardPourUnScoreConstant() {
        // C'est la baseline « jamais en retard » : même score pour tout le monde.
        assertEquals(0.5, Metriques.auc(new double[] {0, 0, 0, 0, 0}, Y), 1e-9);
    }

    @Test
    void aucCompteLesPairesBienClassees() {
        // Paires (retard, à l'heure) : 2 x 3 = 6 ; le retard à 0.25 est sous 0.3 -> 5 paires bien classées sur 6.
        assertEquals(5.0 / 6, Metriques.auc(new double[] {0.9, 0.25, 0.3, 0.2, 0.1}, Y), 1e-9);
    }

    @Test
    void confusionPrecisionRappelF1() {
        int[] c = Metriques.confusion(new double[] {0.9, 0.1, 0.6, 0.2, 0.1}, Y, 0.5);
        assertArrayEquals(new int[] {1, 1, 1, 2}, c); // VP, FP, FN, VN
        assertEquals(0.5, Metriques.precision(c), 1e-9);
        assertEquals(0.5, Metriques.rappel(c), 1e-9);
        assertEquals(0.5, Metriques.f1(c), 1e-9);
    }

    @Test
    void baselineMajoritaireAUnF1Nul() {
        assertEquals(0.0, Metriques.f1(Metriques.confusion(new double[5], Y, 0.5)), 1e-9);
    }

    @Test
    void meilleurSeuilSepareLesDeuxClasses() {
        double seuil = Metriques.meilleurSeuil(new double[] {0.9, 0.8, 0.3, 0.2, 0.1}, Y);
        assertEquals(1.0, Metriques.f1(Metriques.confusion(new double[] {0.9, 0.8, 0.3, 0.2, 0.1}, Y, seuil)), 1e-9);
    }
}
