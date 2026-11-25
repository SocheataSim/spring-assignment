package co.istad.restfulemployeeapi.controller;

import co.istad.restfulemployeeapi.domain.Department;
import co.istad.restfulemployeeapi.dto.department.CreateDepartmentRequest;
import co.istad.restfulemployeeapi.dto.department.DepartmentResponse;
import co.istad.restfulemployeeapi.dto.department.DepartmentStatisticsResponse;
import co.istad.restfulemployeeapi.dto.employee.CreateEmployeeRequest;
import co.istad.restfulemployeeapi.dto.employee.EmployeeResponse;
import co.istad.restfulemployeeapi.service.DepartmentService;
import co.istad.restfulemployeeapi.utils.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/departments")
public class DepartmentController {
    private final DepartmentService departmentService;

    @GetMapping
    public PageResponse<DepartmentResponse> getAll(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "8") int size
    ){
        return departmentService.getAllWithPage(page, size);
    }

    @PostMapping
    public DepartmentResponse createDepartment(
            @Valid @RequestBody CreateDepartmentRequest request
            ){
        return departmentService.createDepartment(request);

    }

    @PostMapping("/bulkCreate")
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse bulkCreate(
            @Valid @RequestBody List<CreateDepartmentRequest> createRequest
    ) {
        return departmentService.bulkCreate(createRequest);
    }

    @PutMapping("/{id}/status")
    public void updateDepartmentStatus(
            @PathVariable String id,
            @RequestParam Boolean isActive
    ){
        departmentService.updateStatusById(id, isActive);
    }

    @GetMapping("/{departmentId}/employees")
    public PageResponse<EmployeeResponse> getEmployeesByDepartment(
            @PathVariable String departmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ){
        return departmentService.getEmployeesByDepartment(departmentId, page, size,sortBy, direction);
    }

    @GetMapping("/{departmentId}/statistics")
    public DepartmentStatisticsResponse getStatistics(@PathVariable String departmentId){
        return departmentService.getStatistics(departmentId);
    }
}
