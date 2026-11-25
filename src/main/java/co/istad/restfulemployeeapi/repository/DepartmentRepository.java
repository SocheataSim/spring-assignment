package co.istad.restfulemployeeapi.repository;

import co.istad.restfulemployeeapi.domain.Department;
import co.istad.restfulemployeeapi.domain.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, String> {
}
