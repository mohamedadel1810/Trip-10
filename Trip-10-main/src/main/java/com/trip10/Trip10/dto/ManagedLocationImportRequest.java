package com.trip10.Trip10.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/** Bulk-import shape: the admin searches once, then saves several results in one call. */
@Getter
@Setter
@NoArgsConstructor
public class ManagedLocationImportRequest {

    @NotNull(message = "Category is required")
    private Integer categoryId;

    @NotEmpty(message = "Select at least one location to import")
    private List<ManagedLocationRequest> locations;
}
