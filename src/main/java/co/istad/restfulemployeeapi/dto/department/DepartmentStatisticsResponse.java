package co.istad.restfulemployeeapi.dto.department;

public record DepartmentStatisticsResponse(
        String departmentId,
        String departmentName,
        long totalEmployee,
        long activeEmployee,
        double averageSalary
) {
}
