package com.trip10.Trip10.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * A managed-location category (e.g. "Schools", "Clubs") — admin-managed and
 * dynamic rather than a fixed set, so new categories can be added without a
 * code change. Replaces the earlier fixed LocationCategory enum.
 */
@Entity
@Table(name = "location_category")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LocationCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    /** Plugged into the Places Text Search query: "{searchTerm} in {area}". */
    @Column(name = "search_term", nullable = false)
    private String searchTerm;

    /** Optional Google Places "type" param to bias/filter results (e.g. "school", "hospital"). */
    @Column(name = "place_type")
    private String placeType;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
