package co.istad.restfulemployeeapi.dto.department;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDepartmentRequest(
    @NotBlank
    @Size(min = 5, max =50, message  = "Name must be at least 5 characters")
    String name,

    String description
) {
}
