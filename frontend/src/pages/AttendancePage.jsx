import { useEffect, useMemo, useState } from 'react';
import { attendanceApi, employeeApi, errorMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { Badge } from '../utils';

export default function AttendancePage() {
  const { user, isManager } = useAuth();
  const now = new Date();
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [year, setYear] = useState(now.getFullYear());
  const [rows, setRows] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [msg, setMsg] = useState('');

  const load = () => attendanceApi.history({ month, year }).then(setRows).catch((e) => setMsg(errorMessage(e)));
  useEffect(() => { load(); }, [month, year]); // eslint-disable-line

  useEffect(() => {
    if (isManager) {
      employeeApi.search({ page: 0, size: 1000 })
        .then((res) => setEmployees(res?.content || []))
        .catch(() => {});
    }
  }, [isManager]);

  const empMap = useMemo(() => new Map(employees.map((e) => [e.id, e])), [employees]);

  const act = async (fn, label) => {
    try {
      const r = await fn();
      setMsg(`${label} lúc ${r.checkOut || r.checkIn}`);
      load();
    } catch (e) {
      setMsg(errorMessage(e));
    }
  };

  return (
    <div>
      <div className="page-header"><h2>Chấm công</h2></div>
      {user.employeeId && (
        <div className="card checkin">
          <div><b>Hôm nay</b><div className="muted">{now.toLocaleDateString('vi-VN')}</div></div>
          <button className="btn btn-primary" onClick={() => act(attendanceApi.checkIn, 'Đã chấm công vào')}>Chấm công vào</button>
          <button className="btn" onClick={() => act(attendanceApi.checkOut, 'Đã chấm công ra')}>Chấm công ra</button>
        </div>
      )}
      {msg && <div className="info">{msg}</div>}
      <div className="toolbar">
        <select value={month} onChange={(e) => setMonth(+e.target.value)}>
          {Array.from({ length: 12 }, (_, i) => <option key={i} value={i + 1}>Tháng {i + 1}</option>)}
        </select>
        <input type="number" value={year} onChange={(e) => setYear(+e.target.value)} style={{ width: 100 }} />
      </div>
      <table className="table">
        <thead><tr>{isManager && <th>Mã NV</th>}<th>Ngày</th><th>Giờ vào</th><th>Giờ ra</th><th>Số giờ</th><th>Trạng thái</th></tr></thead>
        <tbody>
          {rows.map((r) => {
            const emp = empMap.get(r.employeeId);
            return (
              <tr key={r.id}>
                {isManager && <td>{emp ? `${emp.code} - ${emp.fullName}` : r.employeeId}</td>}
                <td>{r.workDate}</td><td>{r.checkIn}</td><td>{r.checkOut || '—'}</td>
                <td>{r.workingHours ?? '—'}</td><td><Badge value={r.status} /></td>
              </tr>
            );
          })}
          {rows.length === 0 && <tr><td colSpan={isManager ? 6 : 5} className="muted">Chưa có dữ liệu</td></tr>}
        </tbody>
      </table>
    </div>
  );
}
