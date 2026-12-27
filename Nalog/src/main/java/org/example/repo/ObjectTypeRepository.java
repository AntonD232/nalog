package org.example.repo;

import org.example.entity.ObjectType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ObjectTypeRepository extends JpaRepository<ObjectType, Integer> {
}
