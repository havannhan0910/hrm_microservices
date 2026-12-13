import { useEffect, useState } from 'react';
import { departmentApi, employeeApi, leaveApi } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function DashboardPage() {
  const { user } = useAuth();
  const [stats, setStats] = useState(null);
  const [departments, setDepartments] = useState([]);
  const [pending, setPending] = useState(0);

  useEffect(() => {
    employeeApi.stats().then(setStats).catch(() => {});
    departmentApi.list().then(setDepartments).catch(() => {});
    leaveApi.list().then((l) => setPending(l.filter((x) => x.status === 'PENDING').length)).catch(() => {});
  }, []);

  const max = Math.max(1, ...departments.map((d) => d.employeeCount || 0));

  return (
    <div>
      <h2>Xin chào, {user.fullName || user.username}</h2>
      <div className="cards">
        <div className="card stat"><span>Tổng nhân viên</span><b>{stats?.total ?? '–'}</b></div>
        <div className="card stat"><span>Đang làm việc</span><b>{stats?.active ?? '–'}</b></div>
        <div className="card stat"><span>Phòng ban</span><b>{stats?.departments ?? '–'}</b></div>
        <div className="card stat"><span>Đơn nghỉ chờ duyệt</span><b>{pending}</b></div>
      </div>
      <div className="card">
        <h3>Nhân sự theo phòng ban</h3>
        {departments.map((d) => (
          <div key={d.id} className="bar-row">
            <span>{d.name}</span>
            <div className="bar"><div style={{ width: `${((d.employeeCount || 0) / max) * 100}%` }} /></div>
            <b>{d.employeeCount}</b>
          </div>
        ))}
      </div>
    </div>
  );
}
