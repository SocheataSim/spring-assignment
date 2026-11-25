package co.istad.restfulemployeeapi.mapper;

import co.istad.restfulemployeeapi.domain.Employee;
import co.istad.restfulemployeeapi.dto.employee.CreateEmployeeRequest;
import co.istad.restfulemployeeapi.dto.employee.EmployeeResponse;
import co.istad.restfulemployeeapi.dto.employee.PatchEmployeeRequest;
import co.istad.restfulemployeeapi.dto.employee.UpdateEmployeeRequest;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {DepartmentMapper.class} //map department to department response when getting data from employees, but optional
)
public interface EmployeeMapper {

    // Map from Domain to DTO
//    @Mapping(target = "departmentId", source = "department.id") //to get department id and display in employee
    EmployeeResponse toResponse(Employee employee);

    // Map from DTO to Domain
    Employee fromCreateEmployeeRequest(CreateEmployeeRequest createEmployeeRequest);

    Employee fromUpdateEmployeeRequest(UpdateEmployeeRequest updateEmployeeRequest);

    @BeanMapping(
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
    )
    void updateEntity(
            @MappingTarget Employee employee,
            UpdateEmployeeRequest updateEmployeeRequest

            );
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void patchEntity(
            @MappingTarget Employee employee,
            PatchEmployeeRequest request);
}
