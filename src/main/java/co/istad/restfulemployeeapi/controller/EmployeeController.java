package co.istad.restfulemployeeapi.controller;

import co.istad.restfulemployeeapi.domain.Employee;
import co.istad.restfulemployeeapi.dto.employee.*;
import co.istad.restfulemployeeapi.service.EmployeeService;
import co.istad.restfulemployeeapi.utils.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService service;

    @GetMapping("/search")
    public PageResponse<EmployeeResponse> findActiveHighEarner(
            @RequestParam("salary") BigDecimal salary,
            @RequestParam(defaultValue = "0", required = false) int page,
            @RequestParam(defaultValue = "8", required = false) int size
            ) {
        return service.findActiveHighEarner(salary, page, size);
    }


    @GetMapping
    public PageResponse<EmployeeResponse> getAllEmployees(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "8") int size
    ) {
        return service.getAllWithPage(page, size);
    }

    @GetMapping("/{employeeId}")
    public EmployeeResponse getEmployeeById(@PathVariable String employeeId) {
        return service.getEmployeeById(employeeId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse createEmployee(
            @Valid @RequestBody CreateEmployeeRequest createRequest
            ) {
        return service.createEmployee(createRequest);
    }

    @PostMapping("/bulkCreate")
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse bulkCreate(
            @Valid @RequestBody List<CreateEmployeeRequest> createRequest
    ) {
        return service.bulkCreate(createRequest);
    }

    @PutMapping("/{id}")
    public EmployeeResponse updateEmployeeById(@PathVariable String id,
                                               @Valid @RequestBody UpdateEmployeeRequest updateEmployeeRequest){
        return service.updateEmployeeById(id,updateEmployeeRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployeeById(@PathVariable String id){
        service.deleteEmployeeById(id);
    }

    @GetMapping("/searchs")
    public List<EmployeeResponse> searchEmployees(@RequestParam String keyword) {
        return service.searchEmployees(keyword);
    }

    @PatchMapping("/{id}")
    public EmployeeResponse patchEmployeeRequest(
            @PathVariable String id,@Valid @RequestBody PatchEmployeeRequest patchEmployeeRequest){
        return service.patchEmployeeById(id,patchEmployeeRequest);
    }

    @PutMapping("/{id}/status") ///status?isActive=false
    public void updateEmployeeStatus(@PathVariable String id,
                                     @RequestParam Boolean isActive){
        service.updateEmployeeStatus(id,isActive);
    }

    @PatchMapping("/{employeeId}/transfer")
    public EmployeeResponse transferEmployee(
            @PathVariable String employeeId,
            @Valid @RequestBody TransferEmployeeRequest request
            ){
        return service.transferEmployee(employeeId, request);
    }

}
