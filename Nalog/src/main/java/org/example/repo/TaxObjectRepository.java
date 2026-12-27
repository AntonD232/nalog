package org.example.repo;

import org.example.entity.TaxObject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaxObjectRepository extends JpaRepository<TaxObject, Integer> {
    List<TaxObject> findAllByTaxpayer_Id(Integer taxpayerId);

}
