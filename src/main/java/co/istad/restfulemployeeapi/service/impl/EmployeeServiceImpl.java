package co.istad.restfulemployeeapi.service.impl;

import co.istad.restfulemployeeapi.domain.Department;
import co.istad.restfulemployeeapi.domain.Employee;
import co.istad.restfulemployeeapi.dto.employee.*;
import co.istad.restfulemployeeapi.mapper.EmployeeMapper;
import co.istad.restfulemployeeapi.repository.DepartmentRepository;
import co.istad.restfulemployeeapi.repository.EmployeeRepository;
import co.istad.restfulemployeeapi.service.EmployeeService;
import co.istad.restfulemployeeapi.utils.PageResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
//@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;

    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;

    @Override
    public PageResponse<EmployeeResponse> findActiveHighEarner(BigDecimal salary, int page, int size) {
        if(page < 0 || size <0){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient page request"
            );
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<Employee> employees = repository.findActiveHighEarner(salary, pageable);
        return PageResponse.<EmployeeResponse>builder()
                .content(employees.map(employeeMapper::toResponse).toList())
                .size(employees.getSize())
                .totalPages(employees.getTotalPages())
                .pageNumber(page)
                .totalElements(employees.getTotalElements())
                .build();

    }

    @Override
    public List<EmployeeResponse> getAll() {
        List<Employee> employees = repository.findAll();
        return employees.stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public EmployeeResponse getEmployeeById(String id) {
//        Employee foundEmployee = repository.findById(id).orElseThrow(
//                () -> new ResponseStatusException(
//                        HttpStatus.NOT_FOUND,
//                        "Employee has not been found")
//        );
//        return mapper.toResponse(foundEmployee);
//        return repository.findById(id)
//                .map(mapper::toResponse)
//                .orElseThrow(
//                        () -> new ResponseStatusException(
//                                HttpStatus.NOT_FOUND,
//                                "Employee has not been found"
//                        )
//                );

        Employee emp = getById(id);
        return mapper.toResponse(emp);

    }

    @Override
    public EmployeeResponse createEmployee(CreateEmployeeRequest employeeRequest) {

        Department existDepartment = departmentRepository
                .findById(employeeRequest.departmentId())
                        .orElseThrow(
                                () -> new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Department has not been found"
                                )
                        );

        if(repository.existsByEmail(employeeRequest.email())){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email is already exists"
            );
        }

        Employee employee = mapper.fromCreateEmployeeRequest(employeeRequest);
        employee.setIsActive(Boolean.TRUE);
        employee.setDepartment(existDepartment);

        repository.save(employee);
        return mapper.toResponse(employee);
    }

    @Transactional
    @Override
    public EmployeeResponse updateEmployeeById(String id, UpdateEmployeeRequest updateEmployeeRequest) {
        Employee emp = repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee has not been found"
                )
        );
        String newEmail = updateEmployeeRequest.email();
        if(repository.existsByEmail(newEmail)){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }
        mapper.updateEntity(emp, updateEmployeeRequest);
        Employee saved = repository.save(emp);
        return mapper.toResponse(saved);
    }

    @Transactional
    @Override
    public void deleteEmployeeById(String id) {
        if(!repository.existsById(id)){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Employee has not been found"
            );
        }
        repository.deleteById(id);
    }

    @Override
    public List<EmployeeResponse> searchEmployees(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Keyword must not be blank");
        }

        String k = keyword.trim();
        return repository
                .findAllByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(k, k)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    @Override
    public EmployeeResponse patchEmployeeById(String id, PatchEmployeeRequest patchEmployeeRequest) {
        Employee emp = repository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Employee has not been found"
                        )
                );
        String newEmail = patchEmployeeRequest.email();
        if(repository.existsByEmail(newEmail)){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email alredy exists"
            );
        }
        mapper.patchEntity(emp, patchEmployeeRequest);
        Employee saved = repository.save(emp);
        return mapper.toResponse(saved);

    }
    @Transactional
    @Override
    public void updateEmployeeStatus(String id, Boolean status) {
        checkIdExists(id);

        repository.updateEmployeeStatus(id, status);
    }

    @Override
    public EmployeeResponse bulkCreate(List<CreateEmployeeRequest> createRequest) {

//        createRequest.stream()
//                .map(request -> {
//                    Employee emp = employeeMapper.fromCreateEmployeeRequest(request);
//                    emp.setIsActive(true);
//                    emp
//                })
        for (CreateEmployeeRequest request: createRequest){
            Department existDepartment = departmentRepository
                    .findById(request.departmentId())
                    .orElseThrow(
                            () -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Department has not been found"
                            )
                    );

            if(repository.existsByEmail(request.email())){
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Email is already exists"
                );
            }

            Employee employee = mapper.fromCreateEmployeeRequest(request);
            employee.setIsActive(Boolean.TRUE);
            employee.setDepartment(existDepartment);

            repository.save(employee);
        }

        return null;
    }

    @Override
    public PageResponse<EmployeeResponse> getAllWithPage(int page, int size) {

        if(page < 0 || size < 1){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    """
                            Invalid Page Request
                            Page and size must be positive"""
            );
        }

        Pageable pageable = PageRequest.of(page,size);
//        Page<Employee> employees = repository.findAll(pageable);

        //to get only active employee
        Page<Employee> employees = repository.findAllByIsActiveTrue(pageable);

//        return employees.map(employeeMapper::toResponse);
        //build that page response object
        return PageResponse.<                       EmployeeResponse>builder()
                .content(employees.getContent().stream().map(employeeMapper::toResponse).toList())
                .pageNumber(employees.getNumber())
                .size(employees.getSize())
                .totalElements(employees.getTotalElements())
                .totalPages(employees.getTotalPages())
                .build();
    }

    @Override
    @Transactional
    public EmployeeResponse transferEmployee(String employeeId, TransferEmployeeRequest request) {
        Employee employee = repository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee has not been found"
                ));
        Department destination = departmentRepository.findById(request.departmentId())
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Destination department has not been found"
                ));
        if(!Boolean.TRUE.equals(destination.getIsActive())){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Destination department is not active"
            );
        }
        if(employee.getDepartment() != null && employee.getDepartment().getId().equals(destination.getId())){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Employee already belongs to this department"
            );
        }
        employee.setDepartment(destination);
        repository.save(employee);

        return mapper.toResponse(employee);
    }

    private void checkIdExists(String id){
        if (!repository.existsById(id)){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Employee has not been found"
            );
        }
    }
    private Employee getById(String id){
        return repository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Employee has not been found"
                        )
                );
    }
}

