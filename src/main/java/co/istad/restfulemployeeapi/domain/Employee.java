package co.istad.restfulemployeeapi.domain;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "employees") //optional like define name, like all names in database is plural and lowercase
@NamedQuery(
        name= "Employee.findActiveHighEarner",
        query= """
                select e from Employee e where e.isActive = true
                and e.salary >:salary
               """
)
public class Employee {

//    private static int nextId = 3;
    @Id
    @GeneratedValue(strategy = GenerationType.UUID) //standard one
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String profileUrl;


    @Column(
            nullable = false,
            check = @CheckConstraint(
                    constraint = "salary > 0"
            ),
            precision = 10,
            scale = 2
    )
    private BigDecimal salary;

    private LocalDate hireDate;

    private Boolean isActive;

    private String thumbnail;

    private List<String> images;

    @ManyToOne
    @JoinColumn(
            name = "department_id",
            referencedColumnName = "id"
    )
    private Department department;

//    public Employee(String name, String email, BigDecimal salary, LocalDate hireDate) {
//        this.id = nextId++;
//        this.name = name;
//        this.email = email;
//        this.salary = salary;
//        this.hireDate = hireDate;
//        this.isActive = Boolean.TRUE;
//    }
}

//precision: number of digits
//scale: number of digit after .
