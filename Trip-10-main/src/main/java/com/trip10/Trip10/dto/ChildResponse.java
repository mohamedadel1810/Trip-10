package com.trip10.Trip10.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChildResponse {
    private int id;
    private String name;
    private LocalDate dateOfBirth;
    private int age;
    private String phoneNumber;
}
