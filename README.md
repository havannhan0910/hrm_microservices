# HRM Microservices – Hệ thống quản lý nhân sự

Spring Boot 3 + Spring Cloud (Eureka, Gateway, OpenFeign, Resilience4j) · ReactJS (Vite) · MySQL 8.

## Kiến trúc

| Thành phần | Cổng | CSDL | Chức năng |
|---|------|---|---|
| discovery-server | 8761 | – | Eureka Service Registry |
| api-gateway | 8080 | – | Điểm vào duy nhất, xác thực JWT, định tuyến |
| auth-service | 8081 | hrm_auth | Đăng nhập, phát JWT, quản lý tài khoản |
| employee-service | 8082 | hrm_employee | Nhân viên, phòng ban, chức vụ |
| attendance-service | 8083 | hrm_attendance | Chấm công, nghỉ phép |
| payroll-service | 8084 | hrm_payroll | Tính lương, phiếu lương |
| frontend | 3000 | – | Giao diện ReactJS |

## Chạy bằng Docker

```bash
./mvnw clean package -DskipTests     # build 6 file jar
docker compose up --build         # MySQL + 6 service + frontend
```

Mở http://localhost:3000 · Eureka dashboard: http://localhost:8761

## Chạy thủ công (dev)

1. Cài MySQL 8 (user `root` / mật khẩu `root`, hoặc đặt biến `DB_USER`, `DB_PASSWORD`). Các schema được tạo tự động.
2. Khởi động lần lượt: `discovery-server` → `auth-service`, `employee-service`, `attendance-service`, `payroll-service` → `api-gateway`
   (`mvn -pl <tên-module> spring-boot:run`).
3. Frontend: `cd frontend && npm install && npm run dev` → http://localhost:3000

## Tài khoản demo

| Tài khoản | Mật khẩu | Vai trò |
|---|---|---|
| admin | admin123 | ADMIN |
| hr | hr123456 | HR (gắn nhân viên NV002) |
| nhanvien | nv123456 | EMPLOYEE (gắn nhân viên NV001) |

## API chính (qua Gateway, header `Authorization: Bearer <token>`)

| Method | Endpoint | Quyền |
|---|---|---|
| POST | /api/auth/login | Công khai |
| POST | /api/auth/register | ADMIN |
| GET | /api/users · PATCH /api/users/{id}/toggle | ADMIN |
| GET | /api/employees?keyword=&departmentId=&page=&size= | Đã đăng nhập |
| POST/PUT/DELETE | /api/employees[/{id}] | HR, ADMIN |
| GET/POST/PUT/DELETE | /api/departments[/{id}] | xem: tất cả · sửa: HR, ADMIN |
| POST | /api/attendances/check-in · /check-out | Nhân viên |
| GET | /api/attendances?month=&year=&employeeId= | NV xem của mình, HR xem tất cả |
| GET | /api/attendances/summary?employeeId=&month=&year= | Nội bộ (payroll) |
| POST | /api/leaves · PUT /api/leaves/{id}/approve\|reject\|cancel | NV tạo/hủy, HR duyệt |
| POST | /api/payroll/calculate?month=&year= | HR, ADMIN |
| GET | /api/payroll?month=&year= · /api/payroll/my | HR · Nhân viên |
| PUT | /api/payroll/{id}/confirm · /paid | HR, ADMIN |

## Mẫu thiết kế đã áp dụng

- **Kiến trúc:** API Gateway, Service Registry & Discovery, Database per Service, Circuit Breaker.
- **GoF / mẫu ứng dụng:** Strategy (`payroll/strategy`), Factory (`SalaryStrategyFactory`, `LeaveStateFactory`),
  State (`attendance/state`), Observer (`LeaveStatusChangedEvent`), Builder (Lombok `@Builder`),
  Proxy (Feign client), Facade (`PayrollService`), Chain of Responsibility (Gateway filter),
  Repository, DTO + Mapper, Singleton (Spring bean).

## Kiểm thử

```bash
./mvnw test        # JUnit 5 + Mockito + H2
```

Ghi chú: tham số bảo hiểm và giảm trừ thuế TNCN nằm trong `payroll-service/src/main/resources/application.yml`
(`payroll.insurance-rate`, `payroll.personal-deduction`), cập nhật theo quy định hiện hành khi triển khai thực tế.
