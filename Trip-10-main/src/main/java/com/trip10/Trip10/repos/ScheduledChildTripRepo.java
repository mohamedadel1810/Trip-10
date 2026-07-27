package com.trip10.Trip10.repos;

import com.trip10.Trip10.entity.ScheduledChildTrip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScheduledChildTripRepo extends JpaRepository<ScheduledChildTrip, Integer> {

    List<ScheduledChildTrip> findByCustomerIdOrderByIdDesc(int customerId);

    Optional<ScheduledChildTrip> findByIdAndCustomerId(int id, int customerId);
}
