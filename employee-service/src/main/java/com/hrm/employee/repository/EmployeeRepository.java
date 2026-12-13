package com.hrm.employee.repository;

import com.hrm.employee.entity.Employee;
import com.hrm.employee.entity.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByCode(String code);

    boolean existsByEmail(String email);

    long countByStatus(EmployeeStatus status);

    long countByDepartmentId(Long departmentId);

    List<Employee> findByStatus(EmployeeStatus status);

    @Query("SELECT e.code FROM Employee e WHERE e.code LIKE 'NV%'")
    List<String> findAllNvCodes();

    @Query("""
            SELECT e FROM Employee e
            WHERE (:keyword IS NULL OR LOWER(e.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(e.code) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:departmentId IS NULL OR e.department.id = :departmentId)
            """)
    Page<Employee> search(@Param("keyword") String keyword,
                          @Param("departmentId") Long departmentId,
                          Pageable pageable);
}
