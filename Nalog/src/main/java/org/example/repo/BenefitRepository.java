package org.example.repo;

import org.example.entity.Benefit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BenefitRepository extends JpaRepository<Benefit, Integer> {
    List<Benefit> findAllByTaxpayer_Id(Integer taxpayerId);

}
