package org.example.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "objects")
@Getter
@Setter
@NoArgsConstructor
public class TaxObject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inspector_id", nullable = false)
    private User inspector;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "taxpayer_id", nullable = false)
    private Taxpayer taxpayer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "type", nullable = false)
    private ObjectType type;

    @Column(name = "cadastral_number", length = 50)
    private String cadastralNumber;

    @Column(name = "registration_number", length = 50)
    private String registrationNumber;

    @Column(name = "tax_base", nullable = false, precision = 15, scale = 2)
    private BigDecimal taxBase;

    @Column(name = "registration_date", nullable = false)
    private LocalDate registrationDate;
}
