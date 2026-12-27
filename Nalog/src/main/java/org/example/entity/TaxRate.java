package org.example.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "tax_rates", uniqueConstraints = @UniqueConstraint(columnNames = {"tax_type_id", "year"}))
@Getter
@Setter
@NoArgsConstructor
public class TaxRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tax_type_id", nullable = false)
    private TaxType taxType;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "rate", nullable = false, precision = 10, scale = 4)
    private BigDecimal rate;
}
