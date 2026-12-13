package com.hrm.employee;

import com.hrm.employee.dto.EmployeeRequest;
import com.hrm.employee.dto.EmployeeResponse;
import com.hrm.employee.entity.ContractType;
import com.hrm.employee.exception.ApiException;
import com.hrm.employee.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class EmployeeServiceTest {

    @Autowired
    EmployeeService service;

    private EmployeeRequest req(String code) {
        return new EmployeeRequest(code, "Test User", code.toLowerCase() + "@test.vn", "0911111111", "Nam",
                null, null, null, new BigDecimal("10000000"), ContractType.FULL_TIME, null, 1L, 1L);
    }

    @Test
    void createAndFindEmployee() {
        EmployeeResponse created = service.create(req("T100"));
        assertThat(service.findById(created.id()).fullName()).isEqualTo("Test User");
        assertThat(created.departmentName()).isNotNull();
    }

    @Test
    void duplicateCodeIsRejected() {
        service.create(req("T200"));
        assertThatThrownBy(() -> service.create(req("T200"))).isInstanceOf(ApiException.class);
    }

    @Test
    void deleteIsSoftDelete() {
        EmployeeResponse created = service.create(req("T300"));
        service.delete(created.id());
        assertThat(service.findById(created.id()).status()).isEqualTo("RESIGNED");
    }

    @Test
    void searchByKeyword() {
        assertThat(service.search("Nguyễn", null, 0, 10).totalElements()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void createWithoutCodeAutoGeneratesNvCode() {
        EmployeeResponse first = service.create(new EmployeeRequest(null, "Auto User 1", "auto1@test.vn", "0911111112", "Nam",
                null, null, null, new BigDecimal("10000000"), ContractType.FULL_TIME, null, 1L, 1L));
        EmployeeResponse second = service.create(new EmployeeRequest("  ", "Auto User 2", "auto2@test.vn", "0911111113", "Nữ",
                null, null, null, new BigDecimal("10000000"), ContractType.FULL_TIME, null, 1L, 1L));
        assertThat(first.code()).isEqualTo("NV005");
        assertThat(second.code()).isEqualTo("NV006");
    }
}
