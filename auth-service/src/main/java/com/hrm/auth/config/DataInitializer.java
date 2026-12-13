package com.hrm.auth.config;

import com.hrm.auth.entity.Role;
import com.hrm.auth.entity.User;
import com.hrm.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Tạo sẵn tài khoản demo khi CSDL còn trống. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public DataInitializer(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        repo.save(User.builder().username("admin").password(encoder.encode("admin123"))
                .fullName("Quản trị hệ thống").role(Role.ADMIN).build());
        repo.save(User.builder().username("hr").password(encoder.encode("hr123456"))
                .fullName("Phòng Nhân sự").role(Role.HR).employeeId(2L).build());
        repo.save(User.builder().username("nhanvien").password(encoder.encode("nv123456"))
                .fullName("Nguyễn Văn An").role(Role.EMPLOYEE).employeeId(1L).build());
    }
}
