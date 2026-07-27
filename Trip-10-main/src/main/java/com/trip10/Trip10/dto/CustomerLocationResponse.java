package com.trip10.Trip10.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Mobile-facing shape for pickup/destination selection — deliberately excludes admin-only fields (createdBy*). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerLocationResponse {
    private int id;
    /** Null for the customer's own previously-used private locations — they aren't a "type" of place. */
    private Integer categoryId;
    private String categoryName;
    private String name;
    private double lat;
    private double lng;
    private String area;
    /** True when this is one of the customer's own previously-used spots, not part of the shared curated list. */
    private boolean mine;
}
