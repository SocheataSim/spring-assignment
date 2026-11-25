package co.istad.restfulemployeeapi.service.impl;

import co.istad.restfulemployeeapi.domain.Department;
import co.istad.restfulemployeeapi.domain.Employee;
import co.istad.restfulemployeeapi.dto.department.CreateDepartmentRequest;
import co.istad.restfulemployeeapi.dto.department.DepartmentResponse;
import co.istad.restfulemployeeapi.dto.department.DepartmentStatisticsResponse;
import co.istad.restfulemployeeapi.dto.employee.CreateEmployeeRequest;
import co.istad.restfulemployeeapi.dto.employee.EmployeeResponse;
import co.istad.restfulemployeeapi.mapper.DepartmentMapper;
import co.istad.restfulemployeeapi.mapper.EmployeeMapper;
import co.istad.restfulemployeeapi.repository.DepartmentRepository;
import co.istad.restfulemployeeapi.repository.EmployeeRepository;
import co.istad.restfulemployeeapi.service.DepartmentService;
import co.istad.restfulemployeeapi.utils.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {
    //injecting bean
    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    private static final Set<String> SORTABLE_FIELDS =
            Set.of("name", "email", "salary", "hireDate");

    @Override
    public List<DepartmentResponse> getAllDeparment() {
        return departmentRepository.findAll()
                .stream()
                .map(department -> departmentMapper.toResponse(department))
                .toList();
    }

    @Override
    public DepartmentResponse createDepartment(CreateDepartmentRequest request) {
        Department department = departmentMapper.fromCreateRequest(request);
        department.setIsActive(Boolean.TRUE);

        departmentRepository.save(department);
        return departmentMapper.toResponse(department);
    }

    @Override
    public PageResponse<DepartmentResponse> getAllWithPage(int page, int size) {
        if(page < 0 || size < 1){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    """
                            Invalid Page Request
                            Page and size must be positive"""
            );
        }

        Pageable pageable = PageRequest.of(page,size);
        Page<Department> departments = departmentRepository.findAll(pageable);

//        return employees.map(employeeMapper::toResponse);
        //build that page response object
        return PageResponse.<DepartmentResponse>builder()
                .content(departments.getContent().stream().map(departmentMapper::toResponse).toList())
                .pageNumber(departments.getNumber())
                .size(departments.getSize())
                .totalElements(departments.getTotalElements())
                .totalPages(departments.getTotalPages())
                .build();
    }

    @Override
    public DepartmentResponse bulkCreate(List<CreateDepartmentRequest> createRequest) {

        for (CreateDepartmentRequest request: createRequest){

            Department department = departmentMapper.fromCreateRequest(request);
            department.setIsActive(Boolean.TRUE);

            departmentRepository.save(department);
        }

        return null;
    }

    @Override
    public void updateStatusById(String id, Boolean isActive) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Department has not been found"
                        )
                );
        department.setIsActive(Boolean.FALSE);
        department.getEmployees()
                        .forEach(
                                emp -> emp.setIsActive(Boolean.FALSE)
                        );
        departmentRepository.save(department);
    }

    @Override
    public PageResponse<EmployeeResponse> getEmployeesByDepartment(
            String departmentId, int page, int size, String sortBy, String direction) {

        if (page < 0 || size < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Page must be >= 0 and size must be >= 1");
        }
        if (!SORTABLE_FIELDS.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid sortBy. Allowed: " + SORTABLE_FIELDS);
        }
        if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Direction must be asc or desc");
        }

        // 404 if the department doesn't exist
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Department has not been found");
        }

        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Employee> employees = employeeRepository.findByDepartmentId(departmentId, pageable);

        return PageResponse.<EmployeeResponse>builder()
                .content(employees.getContent().stream().map(employeeMapper::toResponse).toList())
                .pageNumber(employees.getNumber())
                .size(employees.getSize())
                .totalElements(employees.getTotalElements())
                .totalPages(employees.getTotalPages())
                .build();
    }

    @Override
    public DepartmentStatisticsResponse getStatistics(String departmentId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Department has not been found"
                ));

        long total = employeeRepository.countByDepartmentId(departmentId);
        long active = employeeRepository.countByDepartmentIdAndIsActiveTrue(departmentId);
        //Double can be null wile double can not be null
        Double average = employeeRepository.findAverageSalaryByDepartmentId(departmentId);
        double averageSalary = Optional.ofNullable(average)
                .map(a -> Math.round(a * 100.0) / 100.0)
                .orElse(0.0);
        return new DepartmentStatisticsResponse(
                department.getId(),
                department.getName(),
                total,
                active,
                averageSalary
        );
    }

}
