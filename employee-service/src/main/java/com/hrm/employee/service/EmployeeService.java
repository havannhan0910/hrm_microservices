package com.hrm.employee.service;

import com.hrm.employee.dto.EmployeeRequest;
import com.hrm.employee.dto.EmployeeResponse;
import com.hrm.employee.dto.PageResponse;
import com.hrm.employee.entity.Employee;
import com.hrm.employee.entity.EmployeeStatus;
import com.hrm.employee.exception.ApiException;
import com.hrm.employee.mapper.EmployeeMapper;
import com.hrm.employee.repository.DepartmentRepository;
import com.hrm.employee.repository.EmployeeRepository;
import com.hrm.employee.repository.PositionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional
public class EmployeeService {

    private static final Pattern NV_CODE_PATTERN = Pattern.compile("^NV(\\d+)$", Pattern.CASE_INSENSITIVE);

    private final EmployeeRepository employeeRepo;
    private final DepartmentRepository departmentRepo;
    private final PositionRepository positionRepo;
    private final EmployeeMapper mapper;

    public EmployeeService(EmployeeRepository employeeRepo, DepartmentRepository departmentRepo,
                           PositionRepository positionRepo, EmployeeMapper mapper) {
        this.employeeRepo = employeeRepo;
        this.departmentRepo = departmentRepo;
        this.positionRepo = positionRepo;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> search(String keyword, Long departmentId, int page, int size) {
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        var result = employeeRepo.search(kw, departmentId, PageRequest.of(page, size, Sort.by("id").descending()))
                .map(mapper::toResponse);
        return PageResponse.of(result);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return mapper.toResponse(get(id));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findActive() {
        return employeeRepo.findByStatus(EmployeeStatus.ACTIVE).stream().map(mapper::toResponse).toList();
    }

    public EmployeeResponse create(EmployeeRequest req) {
        String code = (req.code() == null || req.code().isBlank())
                ? generateNextCode()
                : req.code().trim();
        if (employeeRepo.existsByCode(code)) {
            throw new ApiException(HttpStatus.CONFLICT, "Mã nhân viên đã tồn tại");
        }
        if (req.email() != null && !req.email().isBlank() && employeeRepo.existsByEmail(req.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email đã được sử dụng");
        }
        Employee e = new Employee();
        mapper.copy(req, e);
        e.setCode(code);
        attachRelations(req, e);
        return mapper.toResponse(employeeRepo.save(e));
    }

    public EmployeeResponse update(Long id, EmployeeRequest req) {
        Employee e = get(id);
        String newCode = (req.code() == null || req.code().isBlank()) ? e.getCode() : req.code().trim();
        if (!e.getCode().equals(newCode) && employeeRepo.existsByCode(newCode)) {
            throw new ApiException(HttpStatus.CONFLICT, "Mã nhân viên đã tồn tại");
        }
        mapper.copy(req, e);
        e.setCode(newCode);
        attachRelations(req, e);
        return mapper.toResponse(employeeRepo.save(e));
    }

    private String generateNextCode() {
        int max = 0;
        for (String c : employeeRepo.findAllNvCodes()) {
            if (c == null) continue;
            Matcher m = NV_CODE_PATTERN.matcher(c.trim());
            if (m.matches()) {
                try {
                    max = Math.max(max, Integer.parseInt(m.group(1)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        int next = max + 1;
        String candidate = String.format("NV%03d", next);
        while (employeeRepo.existsByCode(candidate)) {
            next++;
            candidate = String.format("NV%03d", next);
        }
        return candidate;
    }

    /** Xóa mềm: chuyển trạng thái sang RESIGNED để giữ lịch sử chấm công/lương. */
    public void delete(Long id) {
        Employee e = get(id);
        e.setStatus(EmployeeStatus.RESIGNED);
        employeeRepo.save(e);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> stats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("total", employeeRepo.count());
        m.put("active", employeeRepo.countByStatus(EmployeeStatus.ACTIVE));
        m.put("onLeave", employeeRepo.countByStatus(EmployeeStatus.ON_LEAVE));
        m.put("resigned", employeeRepo.countByStatus(EmployeeStatus.RESIGNED));
        m.put("departments", departmentRepo.count());
        return m;
    }

    private void attachRelations(EmployeeRequest req, Employee e) {
        e.setDepartment(req.departmentId() == null ? null : departmentRepo.findById(req.departmentId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Phòng ban không tồn tại")));
        e.setPosition(req.positionId() == null ? null : positionRepo.findById(req.positionId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Chức vụ không tồn tại")));
    }

    private Employee get(Long id) {
        return employeeRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy nhân viên id=" + id));
    }
}
