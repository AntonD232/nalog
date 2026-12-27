package org.example.repo;

import org.example.entity.BenefitType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BenefitTypeRepository extends JpaRepository<BenefitType, Integer> {
}
