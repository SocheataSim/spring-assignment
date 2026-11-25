package co.istad.restfulemployeeapi.service;

import co.istad.restfulemployeeapi.domain.Department;
import co.istad.restfulemployeeapi.dto.department.CreateDepartmentRequest;
import co.istad.restfulemployeeapi.dto.department.DepartmentResponse;
import co.istad.restfulemployeeapi.dto.department.DepartmentStatisticsResponse;
import co.istad.restfulemployeeapi.dto.employee.EmployeeResponse;
import co.istad.restfulemployeeapi.utils.PageResponse;
import jakarta.validation.Valid;

import java.util.List;

public interface DepartmentService {
    List<DepartmentResponse> getAllDeparment();

    DepartmentResponse createDepartment(
            CreateDepartmentRequest request
    );

    PageResponse<DepartmentResponse> getAllWithPage(int page, int size);

    DepartmentResponse bulkCreate(@Valid List<CreateDepartmentRequest> createRequest);

    void updateStatusById(String id, Boolean isActive);

    PageResponse<EmployeeResponse> getEmployeesByDepartment(
            String departmentId, int page, int size, String sortBy, String direction);

    DepartmentStatisticsResponse getStatistics(String departmentId);
}
