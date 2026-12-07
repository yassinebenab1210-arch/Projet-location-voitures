package tn.fst.location_voitures.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String nom;

    @NotBlank
    private String prenom;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String cin;

    @Email
    private String email;

    private String telephone;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String numPermis;

    @NotNull
    private LocalDate dateExpirationPermis;
    @OneToMany(mappedBy = "client")
    @JsonIgnore
     private List<Reservation> reservations = new ArrayList<>();
}