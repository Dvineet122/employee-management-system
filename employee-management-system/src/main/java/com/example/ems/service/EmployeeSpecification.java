package com.example.ems.service;

import com.example.ems.entity.Employee;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds dynamic search criteria: keyword (name/email) and/or department.
 */
public final class EmployeeSpecification {

    private EmployeeSpecification() {
    }

    public static Specification<Employee> search(String keyword, Long departmentId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                Predicate byFirst = cb.like(cb.lower(root.get("firstName")), like);
                Predicate byLast = cb.like(cb.lower(root.get("lastName")), like);
                Predicate byEmail = cb.like(cb.lower(root.get("email")), like);
                Predicate byFullName = cb.like(
                        cb.lower(cb.concat(cb.concat(root.get("firstName"), " "), root.get("lastName"))), like);
                predicates.add(cb.or(byFirst, byLast, byEmail, byFullName));
            }

            if (departmentId != null) {
                predicates.add(cb.equal(root.get("department").get("id"), departmentId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
