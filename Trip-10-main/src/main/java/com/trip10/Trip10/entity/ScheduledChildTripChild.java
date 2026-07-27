package com.trip10.Trip10.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Join row linking a ScheduledChildTrip to one of the children riding on it. */
@Entity
@Table(name = "scheduled_child_trip_child")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ScheduledChildTripChild {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "scheduled_trip_id", nullable = false)
    private int scheduledTripId;

    @Column(name = "child_id", nullable = false)
    private int childId;
}
