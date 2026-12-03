package co.istad.restfulemployeeapi.repository;

import co.istad.restfulemployeeapi.domain.Employee;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, String> {

    boolean existsByEmail(String email);
    //SELECT u1_0.id
    //FROM users u1_0
    //WHERE u1_0.email = ?
    //FETCH FIRST 1 ROWS ONLY;

    Page<Employee> findActiveHighEarner(BigDecimal salary, Pageable pageable);

    List<Employee> findAllByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name, String email);

    List<Employee> findByNameStartsWithIgnoreCase(String name);

    //normal sql
    @Query(value = "select * from employees where name = :name", nativeQuery = true)
    Optional<Employee> getByName(String name);

    //JPQL
    @Query(value = "select e from Employee e where e.hireDate = :hireDate")
    Optional<Employee> getByHireDate(LocalDate hireDate);

    @Modifying
    @Query(value = "update Employee e set e.isActive = :status where e.id = :id")
    void updateEmployeeStatus(String id, Boolean status);

    Page<Employee> findAllByIsActiveTrue(Pageable pageable);

    Page<Employee> findByDepartmentId(String departmentId, Pageable pageable);

    long countByDepartmentId(String departmentId);

    long countByDepartmentIdAndIsActiveTrue(String departmentId);

    @Query("SELECT AVG(e.salary) FROM Employee e where e.department.id = :departmentId")
    Double findAverageSalaryByDepartmentId(@Param("departmentId") String departmentId);
}
