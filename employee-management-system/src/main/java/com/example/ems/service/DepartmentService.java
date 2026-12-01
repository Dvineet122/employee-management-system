package com.example.ems.service;

import com.example.ems.dto.DepartmentRequest;
import com.example.ems.dto.DepartmentResponse;
import com.example.ems.entity.Department;
import com.example.ems.exception.BusinessRuleException;
import com.example.ems.exception.DuplicateResourceException;
import com.example.ems.exception.ResourceNotFoundException;
import com.example.ems.repository.DepartmentRepository;
import com.example.ems.repository.EmployeeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public DepartmentResponse create(DepartmentRequest request) {
        String name = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Department already exists with name: " + name);
        }
        Department saved = departmentRepository.save(new Department(name, request.description()));
        return DepartmentResponse.from(saved, 0);
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAll() {
        return departmentRepository.findAll(Sort.by("name")).stream()
                .map(d -> DepartmentResponse.from(d, employeeRepository.countByDepartmentId(d.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getById(Long id) {
        Department department = findOrThrow(id);
        return DepartmentResponse.from(department, employeeRepository.countByDepartmentId(id));
    }

    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = findOrThrow(id);
        String name = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Department already exists with name: " + name);
        }
        department.setName(name);
        department.setDescription(request.description());
        Department saved = departmentRepository.save(department);
        return DepartmentResponse.from(saved, employeeRepository.countByDepartmentId(id));
    }

    public void delete(Long id) {
        Department department = findOrThrow(id);
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete department '" + department.getName() + "' because it still has employees");
        }
        departmentRepository.delete(department);
    }

    private Department findOrThrow(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
    }
}
