package com.trip10.Trip10.repos;

import com.trip10.Trip10.entity.ScheduledChildTripChild;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScheduledChildTripChildRepo extends JpaRepository<ScheduledChildTripChild, Integer> {

    List<ScheduledChildTripChild> findByScheduledTripId(int scheduledTripId);

    void deleteByScheduledTripId(int scheduledTripId);
}
