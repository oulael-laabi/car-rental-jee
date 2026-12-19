package ma.uir.awd.dao;

/** Paramètres globaux (table parametre : clé / valeur). */
public interface IParametreDao {

    /** @return la valeur, ou null si la clé n'existe pas */
    String findValeur(String cle);

    /** Crée la clé si elle n'existe pas, sinon remplace sa valeur. */
    void enregistrerValeur(String cle, String valeur);
}
