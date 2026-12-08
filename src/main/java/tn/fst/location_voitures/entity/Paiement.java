package tn.fst.location_voitures.entity;

import tn.fst.location_voitures.enums.ModePaiement;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "paiements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false)
    private LocalDate datePaiement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModePaiement mode;

    @ManyToOne(optional = false)
    @JoinColumn(name = "contrat_id", nullable = false)
    @JsonBackReference
    private Contrat contrat;

    // le contrat est masqué dans le JSON (@JsonBackReference) : on expose seulement son id
    @JsonProperty("contratId")
    public Long getContratId() {
        return contrat != null ? contrat.getId() : null;
    }
}
