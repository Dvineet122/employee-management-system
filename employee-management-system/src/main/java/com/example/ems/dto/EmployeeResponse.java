package com.example.ems.dto;

import com.example.ems.entity.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        BigDecimal salary,
        LocalDate hireDate,
        Long departmentId,
        String departmentName
) {
    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(
                e.getId(),
                e.getFirstName(),
                e.getLastName(),
                e.getEmail(),
                e.getPhone(),
                e.getSalary(),
                e.getHireDate(),
                e.getDepartment().getId(),
                e.getDepartment().getName()
        );
    }
}
