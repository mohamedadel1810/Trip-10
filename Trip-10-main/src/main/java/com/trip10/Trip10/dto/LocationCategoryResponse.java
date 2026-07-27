package com.trip10.Trip10.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LocationCategoryResponse {
    private int id;
    private String name;
    private String searchTerm;
    private String placeType;
}
