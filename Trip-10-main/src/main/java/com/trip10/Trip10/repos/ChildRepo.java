package com.trip10.Trip10.repos;

import com.trip10.Trip10.entity.Child;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChildRepo extends JpaRepository<Child, Integer> {

    List<Child> findByCustomerId(int customerId);

    Optional<Child> findByIdAndCustomerId(int id, int customerId);
}
