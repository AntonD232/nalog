package org.example.repo;

import org.example.entity.Charge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ChargeRepository extends JpaRepository<Charge, Integer> {
    List<Charge> findAllByYear(Integer year);

    interface Totals {
        long getChargeCount();
        BigDecimal getTotalAmount();
    }

    @Query("select count(c) as chargeCount, sum(c.amount) as totalAmount from Charge c")
    Totals totals();

    @Modifying
    @Query(value = """
        DELETE FROM charges c
        WHERE c.year = :year
          AND NOT EXISTS (
            SELECT 1 FROM objects o
            JOIN object_types ot ON ot.id = o.type
            WHERE o.id = c.object_id AND ot.tax_type_id = c.tax_type_id
              AND o.registration_date <= make_date(:year, 12, 31)
          )
        """, nativeQuery = true)
    int deleteObsolete(@Param("year") int year);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
        INSERT INTO charges (calculator_id, object_id, tax_type_id, year, amount, created_at)
        SELECT :calculatorId, o.id, tt.id, :year,
               ROUND(o.tax_base * COALESCE(tr.rate, tt.rate)
                     * (1 - COALESCE(MAX(b.reduction_percent), 0) / 100.0), 2),
               CURRENT_TIMESTAMP
        FROM objects o
        JOIN object_types ot ON ot.id = o.type
        JOIN tax_types tt ON tt.id = ot.tax_type_id
        LEFT JOIN tax_rates tr ON tr.tax_type_id = tt.id AND tr.year = :year
        LEFT JOIN benefits b ON b.taxpayer_id = o.taxpayer_id
            AND b.tax_type_id = tt.id
            AND b.start_date <= make_date(:year, 12, 31)
            AND (b.end_date IS NULL OR b.end_date >= make_date(:year, 1, 1))
        WHERE o.registration_date <= make_date(:year, 12, 31)
        GROUP BY o.id, o.tax_base, tt.id, tt.rate, tr.rate
        ON CONFLICT (object_id, tax_type_id, year)
        DO UPDATE SET amount = EXCLUDED.amount,
                      calculator_id = EXCLUDED.calculator_id,
                      created_at = EXCLUDED.created_at
        """, nativeQuery = true)
    int generate(@Param("year") int year, @Param("calculatorId") int calculatorId);
}
