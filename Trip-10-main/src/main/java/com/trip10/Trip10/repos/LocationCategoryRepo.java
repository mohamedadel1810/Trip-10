package com.trip10.Trip10.repos;

import com.trip10.Trip10.entity.LocationCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LocationCategoryRepo extends JpaRepository<LocationCategory, Integer> {

    List<LocationCategory> findAllByOrderByNameAsc();

    Optional<LocationCategory> findByNameIgnoreCase(String name);
}
