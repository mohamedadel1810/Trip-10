package com.trip10.Trip10.repos;

import com.trip10.Trip10.entity.ManagedLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ManagedLocationRepo extends JpaRepository<ManagedLocation, Integer> {

    // ── admin-curated (customerId is null) ──────────────────────────────────
    List<ManagedLocation> findByCategoryIdAndCustomerIdIsNullOrderByNameAsc(int categoryId);

    List<ManagedLocation> findByCustomerIdIsNullOrderByNameAsc();

    List<ManagedLocation> findByCategoryIdAndCustomerIdIsNullAndNameContainingIgnoreCaseOrderByNameAsc(int categoryId, String search);

    List<ManagedLocation> findByCustomerIdIsNullAndNameContainingIgnoreCaseOrderByNameAsc(String search);

    // ── customer-private ─────────────────────────────────────────────────────
    List<ManagedLocation> findByCustomerIdOrderByIdDesc(int customerId);

    List<ManagedLocation> findByCustomerIdAndNameContainingIgnoreCaseOrderByIdDesc(int customerId, String search);

    /** A location a customer may pick for pickup/destination: shared (customerId null) or their own. */
    Optional<ManagedLocation> findByIdAndCustomerIdIsNull(int id);

    Optional<ManagedLocation> findByIdAndCustomerId(int id, int customerId);

    boolean existsByGooglePlaceId(String googlePlaceId);

    boolean existsByCategoryId(int categoryId);
}
