package ma.uir.awd.metier.ml;

/**
 * Métriques d'évaluation d'un classifieur binaire (classe positive = « en retard »).
 * Écrites ici plutôt qu'avec Weka pour pouvoir être testées et expliquées simplement.
 */
public final class Metriques {

    private Metriques() {
    }

    /**
     * Aire sous la courbe ROC : probabilité qu'un retard tiré au hasard reçoive un score plus élevé
     * qu'une location à l'heure tirée au hasard (0,5 = hasard, 1 = parfait). Ne dépend d'aucun seuil.
     * Calculée par les rangs (statistique de Mann-Whitney), ex aequo comptés pour moitié.
     */
    public static double auc(double[] scores, boolean[] positifs) {
        int n = scores.length;
        Integer[] ordre = new Integer[n];
        for (int i = 0; i < n; i++) ordre[i] = i;
        java.util.Arrays.sort(ordre, (a, b) -> Double.compare(scores[a], scores[b]));
        double[] rangs = new double[n];
        int i = 0;
        while (i < n) {
            int j = i;
            while (j + 1 < n && scores[ordre[j + 1]] == scores[ordre[i]]) j++;
            double rangMoyen = (i + j) / 2.0 + 1;
            for (int k = i; k <= j; k++) rangs[ordre[k]] = rangMoyen;
            i = j + 1;
        }
        long nPos = 0;
        double sommeRangsPos = 0;
        for (int k = 0; k < n; k++) {
            if (positifs[k]) {
                nPos++;
                sommeRangsPos += rangs[k];
            }
        }
        long nNeg = n - nPos;
        if (nPos == 0 || nNeg == 0) return 0.5;
        return (sommeRangsPos - nPos * (nPos + 1) / 2.0) / ((double) nPos * nNeg);
    }

    /** Matrice de confusion au seuil donné : score >= seuil => prédit « en retard ». */
    public static int[] confusion(double[] scores, boolean[] positifs, double seuil) {
        int vp = 0, fp = 0, fn = 0, vn = 0;
        for (int k = 0; k < scores.length; k++) {
            boolean predit = scores[k] >= seuil;
            if (predit && positifs[k]) vp++;
            else if (predit) fp++;
            else if (positifs[k]) fn++;
            else vn++;
        }
        return new int[] {vp, fp, fn, vn};
    }

    public static double precision(int[] c) {
        return c[0] + c[1] == 0 ? 0 : c[0] / (double) (c[0] + c[1]);
    }

    public static double rappel(int[] c) {
        return c[0] + c[2] == 0 ? 0 : c[0] / (double) (c[0] + c[2]);
    }

    public static double f1(int[] c) {
        double p = precision(c), r = rappel(c);
        return p + r == 0 ? 0 : 2 * p * r / (p + r);
    }

    public static double exactitude(int[] c) {
        int total = c[0] + c[1] + c[2] + c[3];
        return total == 0 ? 0 : (c[0] + c[3]) / (double) total;
    }

    /** Seuil qui maximise le F1 sur les données fournies (à appeler sur le jeu d'APPRENTISSAGE). */
    public static double meilleurSeuil(double[] scores, boolean[] positifs) {
        double[] candidats = scores.clone();
        java.util.Arrays.sort(candidats);
        double meilleur = 0.5, meilleurF1 = -1;
        for (double s : candidats) {
            double f = f1(confusion(scores, positifs, s));
            if (f > meilleurF1) {
                meilleurF1 = f;
                meilleur = s;
            }
        }
        return meilleur;
    }

    public static double taux(boolean[] positifs) {
        int n = 0;
        for (boolean p : positifs) if (p) n++;
        return positifs.length == 0 ? 0 : n / (double) positifs.length;
    }
}
