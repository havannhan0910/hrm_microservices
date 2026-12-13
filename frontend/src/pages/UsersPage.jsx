import { useEffect, useState } from 'react';
import { authApi, errorMessage } from '../api/client';
import Modal from '../components/Modal';

export default function UsersPage() {
  const [users, setUsers] = useState([]);
  const [form, setForm] = useState(null);
  const [error, setError] = useState('');

  const load = () => authApi.users().then(setUsers);
  useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault();
    try {
      await authApi.register({ ...form, employeeId: form.employeeId || null });
      setForm(null);
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <h2>Tài khoản</h2>
        <button className="btn btn-primary" onClick={() => { setError(''); setForm({ username: '', password: '', fullName: '', role: 'EMPLOYEE', employeeId: '' }); }}>+ Tạo tài khoản</button>
      </div>
      <table className="table">
        <thead><tr><th>ID</th><th>Tên đăng nhập</th><th>Họ tên</th><th>Vai trò</th><th>Mã NV</th><th>Trạng thái</th><th /></tr></thead>
        <tbody>
          {users.map((u) => (
            <tr key={u.id}>
              <td>{u.id}</td><td>{u.username}</td><td>{u.fullName}</td><td>{u.role}</td><td>{u.employeeId ?? '—'}</td>
              <td>{u.enabled ? 'Hoạt động' : 'Đã khóa'}</td>
              <td><button className="btn btn-sm" onClick={() => authApi.toggleUser(u.id).then(load)}>{u.enabled ? 'Khóa' : 'Mở khóa'}</button></td>
            </tr>
          ))}
        </tbody>
      </table>
      {form && (
        <Modal title="Tạo tài khoản" onClose={() => setForm(null)}>
          <form className="form-grid" onSubmit={submit}>
            <label>Tên đăng nhập<input value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} required /></label>
            <label>Mật khẩu<input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required minLength={6} /></label>
            <label>Họ tên<input value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} /></label>
            <label>Vai trò
              <select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
                <option>EMPLOYEE</option><option>HR</option><option>ADMIN</option>
              </select>
            </label>
            <label className="full">Mã nhân viên liên kết<input type="number" value={form.employeeId} onChange={(e) => setForm({ ...form, employeeId: e.target.value })} /></label>
            {error && <div className="alert full">{error}</div>}
            <div className="full form-actions"><button className="btn btn-primary">Tạo</button></div>
          </form>
        </Modal>
      )}
    </div>
  );
}
