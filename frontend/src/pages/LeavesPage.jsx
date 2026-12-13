import { useEffect, useMemo, useState } from 'react';
import { employeeApi, errorMessage, leaveApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import Modal from '../components/Modal';
import { Badge, leaveTypeLabel, todayIso } from '../utils';

export default function LeavesPage() {
  const { user, isManager } = useAuth();
  const [list, setList] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [form, setForm] = useState(null);
  const [error, setError] = useState('');

  const load = () => leaveApi.list().then(setList).catch((e) => setError(errorMessage(e)));

  useEffect(() => {
    load();
    if (isManager) {
      employeeApi.search({ page: 0, size: 1000 })
        .then((res) => {
          const items = [...(res?.content || [])].sort((a, b) => (a.code || '').localeCompare(b.code || ''));
          setEmployees(items);
        })
        .catch(() => {});
    }
  }, [isManager]); // eslint-disable-line

  const empMap = useMemo(() => new Map(employees.map((e) => [e.id, e])), [employees]);
  const selfEmp = user?.employeeId ? empMap.get(user.employeeId) : null;
  const selectableEmployees = useMemo(
    () => employees.filter((e) => e.status !== 'RESIGNED'),
    [employees]
  );

  const openCreate = () => {
    const today = todayIso();
    setError('');
    setForm({
      employeeId: user?.employeeId ? String(user.employeeId) : '',
      fromDate: today,
      toDate: today,
      type: 'ANNUAL',
      reason: '',
    });
  };

  const submit = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        ...form,
        employeeId: isManager ? (form.employeeId ? Number(form.employeeId) : null) : null,
      };
      await leaveApi.create(payload);
      setForm(null);
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  const act = async (fn, id) => {
    try {
      await fn(id);
      load();
    } catch (err) {
      alert(errorMessage(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <h2>Nghỉ phép</h2>
        <button className="btn btn-primary" onClick={openCreate}>+ Tạo đơn nghỉ</button>
      </div>
      <table className="table">
        <thead><tr><th>#</th>{isManager && <th>Mã NV</th>}<th>Từ ngày</th><th>Đến ngày</th><th>Loại</th><th>Lý do</th><th>Trạng thái</th><th>Người duyệt</th><th /></tr></thead>
        <tbody>
          {list.map((l) => {
            const emp = empMap.get(l.employeeId);
            return (
              <tr key={l.id}>
                <td>{l.id}</td>
                {isManager && <td>{emp ? `${emp.code} - ${emp.fullName}` : l.employeeId}</td>}
                <td>{l.fromDate}</td><td>{l.toDate}</td><td>{leaveTypeLabel[l.type]}</td><td>{l.reason}</td>
                <td><Badge value={l.status} /></td><td>{l.reviewedBy || '—'}</td>
                <td className="actions">
                  {l.status === 'PENDING' && isManager && (
                    <>
                      <button className="btn btn-sm btn-primary" onClick={() => act(leaveApi.approve, l.id)}>Duyệt</button>
                      <button className="btn btn-sm btn-danger" onClick={() => act(leaveApi.reject, l.id)}>Từ chối</button>
                    </>
                  )}
                  {l.status === 'PENDING' && !isManager && (
                    <button className="btn btn-sm" onClick={() => act(leaveApi.cancel, l.id)}>Hủy</button>
                  )}
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
      {form && (
        <Modal title="Tạo đơn nghỉ phép" onClose={() => setForm(null)}>
          <form className="form-grid" onSubmit={submit}>
            {isManager && (
              <label className="full">Nhân viên
                <select
                  value={form.employeeId}
                  onChange={(e) => setForm({ ...form, employeeId: e.target.value })}
                  required={!user?.employeeId}
                >
                  {user?.employeeId ? (
                    <option value={String(user.employeeId)}>
                      Bản thân ({selfEmp ? `${selfEmp.code} - ${selfEmp.fullName}` : (user.fullName || user.username)})
                    </option>
                  ) : (
                    <option value="">-- Chọn nhân viên --</option>
                  )}
                  {selectableEmployees
                    .filter((emp) => emp.id !== user?.employeeId)
                    .map((emp) => (
                      <option key={emp.id} value={String(emp.id)}>
                        {emp.code} - {emp.fullName}
                      </option>
                    ))}
                </select>
              </label>
            )}
            <label>Từ ngày
              <input
                type="date"
                value={form.fromDate}
                onChange={(e) => {
                  const nextFrom = e.target.value;
                  setForm((prev) => ({
                    ...prev,
                    fromDate: nextFrom,
                    toDate: prev.toDate && prev.toDate < nextFrom ? nextFrom : prev.toDate,
                  }));
                }}
                required
              />
            </label>
            <label>Đến ngày
              <input
                type="date"
                value={form.toDate}
                min={form.fromDate}
                onChange={(e) => setForm({ ...form, toDate: e.target.value })}
                required
              />
            </label>
            <label className="full">Loại nghỉ
              <select value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })}>
                {Object.entries(leaveTypeLabel).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
              </select>
            </label>
            <label className="full">Lý do<input value={form.reason} onChange={(e) => setForm({ ...form, reason: e.target.value })} /></label>
            {error && <div className="alert full">{error}</div>}
            <div className="full form-actions"><button className="btn btn-primary">Gửi đơn</button></div>
          </form>
        </Modal>
      )}
    </div>
  );
}
