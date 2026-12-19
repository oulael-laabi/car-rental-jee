package ma.uir.awd.metier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ma.uir.awd.dao.IParametreDao;

class ParametreMetierImplTest {

    private final Map<String, String> table = new HashMap<>(Map.of("TAUX_TVA", "0.20", "TAUX_PENALITE_RETARD", "0.10"));
    private final IParametreDao dao = new IParametreDao() {
        @Override public String findValeur(String cle) { return table.get(cle); }
        @Override public void enregistrerValeur(String cle, String valeur) { table.put(cle, valeur); }
    };
    private final ParametreMetierImpl metier = new ParametreMetierImpl(dao);

    @Test
    void litLesTaux() {
        assertEquals(new BigDecimal("0.20"), metier.tauxTva());
        assertEquals(new BigDecimal("0.10"), metier.tauxPenaliteRetard());
    }

    @Test
    void enregistreLesNouveauxTaux() {
        metier.modifierTaux(new BigDecimal("0.14"), new BigDecimal("0.1500"));
        assertEquals("0.14", table.get("TAUX_TVA"));
        assertEquals("0.15", table.get("TAUX_PENALITE_RETARD"));
    }

    @Test
    void refuseUnTauxHorsBornesSansRienModifier() {
        assertThrows(MetierException.class, () -> metier.modifierTaux(new BigDecimal("1.2"), new BigDecimal("0.1")));
        assertThrows(MetierException.class, () -> metier.modifierTaux(new BigDecimal("0.2"), new BigDecimal("-0.1")));
        assertThrows(MetierException.class, () -> metier.modifierTaux(new BigDecimal("0.2"), new BigDecimal("2.5")));
        assertEquals("0.20", table.get("TAUX_TVA"));
    }
}
