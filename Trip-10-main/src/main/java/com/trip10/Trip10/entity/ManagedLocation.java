package com.trip10.Trip10.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * A saved, reusable location for pickup/destination selection. Two kinds share
 * this table:
 * - Admin-curated (categoryId set, customerId null): a vetted school/club/etc,
 *   discovered via Google Places search and imported once by an admin, visible
 *   to every customer as a pick-list entry.
 * - Customer-private (categoryId null, customerId set): auto-created the first
 *   time a customer types a custom pickup/destination not already in the
 *   curated list, so they can reselect the same spot later without retyping.
 *   Not visible to any other customer, and not part of the admin's curated
 *   category pick-lists.
 */
@Entity
@Table(name = "managed_location")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ManagedLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    /** Set when an admin imported this via Discover & Import — null for a customer-private location. */
    @Column(name = "created_by_admin_id")
    private Integer createdByAdminId;

    /** Set when a customer's own custom pickup/destination auto-created this — null for admin-curated locations. */
    @Column(name = "created_by_customer_id")
    private Integer createdByCustomerId;

    /** Owning customer for a private location — null means shared/admin-curated, visible to everyone. */
    @Column(name = "customer_id")
    private Integer customerId;

    /** Null for a customer-private location (it isn't a "type" of place, just an ad-hoc saved spot). */
    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "lat", nullable = false)
    private double lat;

    @Column(name = "lng", nullable = false)
    private double lng;

    /** The area/district this was searched under (e.g. "Nasr City, Cairo, Egypt") — display only. */
    @Column(name = "area")
    private String area;

    /** Google's place_id, kept for reference/dedup — not required. */
    @Column(name = "google_place_id")
    private String googlePlaceId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
