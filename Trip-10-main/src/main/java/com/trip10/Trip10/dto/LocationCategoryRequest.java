package com.trip10.Trip10.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LocationCategoryRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Search term is required")
    private String searchTerm;

    private String placeType;
}
