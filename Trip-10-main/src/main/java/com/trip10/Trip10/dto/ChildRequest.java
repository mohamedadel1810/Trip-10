package com.trip10.Trip10.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class ChildRequest {

    @NotBlank(message = "Child name is required")
    private String name;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @Pattern(
            regexp = "^(\\+20|0)(10|11|12|15)\\d{8}$",
            message = "Phone number must be a valid Egyptian number (e.g. 01012345678 or +201012345678)"
    )
    private String phoneNumber;
}
