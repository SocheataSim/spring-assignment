package co.istad.restfulemployeeapi.dto.employee;

import jakarta.validation.constraints.NotBlank;

public record TransferEmployeeRequest(
        @NotBlank(message = "departmentId is required")
        String departmentId
) {
}
