
package tn.fst.location_voitures.statistiques.dto;

import java.math.BigDecimal;

public class RevenuMensuelDTO {

    private int annee;
    private int mois;
    private BigDecimal revenu;

    public RevenuMensuelDTO(int annee, int mois, BigDecimal revenu) {
        this.annee = annee;
        this.mois = mois;
        this.revenu = revenu;
    }

    public int getAnnee() {
        return annee;
    }

    public int getMois() {
        return mois;
    }

    public BigDecimal getRevenu() {
        return revenu;
    }
}
