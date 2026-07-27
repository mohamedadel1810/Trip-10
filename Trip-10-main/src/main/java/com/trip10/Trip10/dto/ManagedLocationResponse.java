package com.trip10.Trip10.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ManagedLocationResponse {
    private int id;
    private Integer createdByAdminId;
    private String createdByAdminName;
    private Integer categoryId;
    private String categoryName;
    private String name;
    private double lat;
    private double lng;
    private String area;
    private String googlePlaceId;
    private LocalDateTime createdAt;
}
