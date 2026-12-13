import { useEffect, useState } from 'react';
import { departmentApi, employeeApi, errorMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';
import Modal from '../components/Modal';
import { Badge, contractLabel, money } from '../utils';

const empty = {
  fullName: '', email: '', phone: '', gender: 'Nam', dateOfBirth: '', address: '',
  hireDate: '', baseSalary: '', contractType: 'FULL_TIME', status: 'ACTIVE', departmentId: '', positionId: '',
};

export default function EmployeesPage() {
  const { isManager } = useAuth();
  const [data, setData] = useState({ content: [], totalPages: 0, page: 0 });
  const [keyword, setKeyword] = useState('');
  const [departmentId, setDepartmentId] = useState('');
  const [page, setPage] = useState(0);
  const [departments, setDepartments] = useState([]);
  const [positions, setPositions] = useState([]);
  const [editing, setEditing] = useState(null);
  const [error, setError] = useState('');

  const load = () =>
    employeeApi.search({ keyword, departmentId: departmentId || undefined, page, size: 10 })
      .then(setData).catch((e) => setError(errorMessage(e)));

  useEffect(() => { load(); }, [page, departmentId]); // eslint-disable-line
  useEffect(() => {
    departmentApi.list().then(setDepartments);
    departmentApi.positions().then(setPositions);
  }, []);

  const save = async (e) => {
    e.preventDefault();
    const { code, id, ...rest } = editing;
    const common = {
      ...rest,
      email: rest.email?.trim() || null,
      phone: rest.phone?.trim() || null,
      departmentId: rest.departmentId || null,
      positionId: rest.positionId || null,
      dateOfBirth: rest.dateOfBirth || null,
      hireDate: rest.hireDate || null,
    };
    try {
      if (id) await employeeApi.update(id, { ...common, code });
      else await employeeApi.create(common);
      setEditing(null);
      setError('');
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  const remove = async (emp) => {
    if (!window.confirm(`Chuyển nhân viên ${emp.fullName} sang trạng thái "Đã nghỉ"?`)) return;
    await employeeApi.remove(emp.id);
    load();
  };

  const field = (name, label, type = 'text', props = {}) => (
    <label>{label}
      <input type={type} value={editing[name] ?? ''} onChange={(e) => setEditing({ ...editing, [name]: e.target.value })} {...props} />
    </label>
  );

  return (
    <div>
      <div className="page-header">
        <h2>Nhân viên</h2>
        {isManager && (
          <button
            className="btn btn-primary"
            onClick={() => {
              setError('');
              setEditing({ ...empty });
            }}
          >
            + Thêm nhân viên
          </button>
        )}
      </div>
      <div className="toolbar">
        <input placeholder="Tìm theo tên hoặc mã..." value={keyword} onChange={(e) => setKeyword(e.target.value)}
               onKeyDown={(e) => e.key === 'Enter' && (setPage(0), load())} />
        <select value={departmentId} onChange={(e) => { setDepartmentId(e.target.value); setPage(0); }}>
          <option value="">Tất cả phòng ban</option>
          {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
        </select>
        <button className="btn" onClick={() => { setPage(0); load(); }}>Tìm</button>
      </div>
      {error && !editing && <div className="alert">{error}</div>}
      <table className="table">
        <thead>
          <tr><th>Mã</th><th>Họ tên</th><th>Phòng ban</th><th>Chức vụ</th><th>Hợp đồng</th><th>Lương cơ bản</th><th>Trạng thái</th>{isManager && <th />}</tr>
        </thead>
        <tbody>
          {data.content.map((e) => (
            <tr key={e.id}>
              <td>{e.code}</td><td>{e.fullName}<div className="muted small">{e.email}</div></td>
              <td>{e.departmentName}</td><td>{e.positionName}</td>
              <td>{contractLabel[e.contractType]}</td><td>{money(e.baseSalary)}</td>
              <td><Badge value={e.status} /></td>
              {isManager && (
                <td className="actions">
                  <button className="btn btn-sm" onClick={() => { setError(''); setEditing({ ...empty, ...e }); }}>Sửa</button>
                  {e.status !== 'RESIGNED' && <button className="btn btn-sm btn-danger" onClick={() => remove(e)}>Xóa</button>}
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
      <div className="pagination">
        <button className="btn btn-sm" disabled={page === 0} onClick={() => setPage(page - 1)}>‹ Trước</button>
        <span>Trang {data.totalPages === 0 ? 0 : page + 1}/{data.totalPages}</span>
        <button className="btn btn-sm" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Sau ›</button>
      </div>

      {editing && (
        <Modal title={editing.id ? 'Cập nhật nhân viên' : 'Thêm nhân viên'} onClose={() => setEditing(null)}>
          <form className="form-grid" onSubmit={save}>
            {editing.id ? (
              <>
                {field('code', 'Mã nhân viên', 'text', { readOnly: true, className: 'input-readonly' })}
                {field('fullName', 'Họ tên', 'text', { required: true })}
              </>
            ) : (
              <div className="full">{field('fullName', 'Họ tên', 'text', { required: true })}</div>
            )}
            {field('email', 'Email', 'email')}
            {field('phone', 'Số điện thoại')}
            <label>Giới tính
              <select value={editing.gender} onChange={(e) => setEditing({ ...editing, gender: e.target.value })}>
                <option>Nam</option><option>Nữ</option><option>Khác</option>
              </select>
            </label>
            {field('dateOfBirth', 'Ngày sinh', 'date')}
            {field('hireDate', 'Ngày vào làm', 'date')}
            {field('baseSalary', 'Lương cơ bản', 'number', { required: true, min: 0 })}
            <label>Loại hợp đồng
              <select value={editing.contractType} onChange={(e) => setEditing({ ...editing, contractType: e.target.value })}>
                {Object.entries(contractLabel).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
              </select>
            </label>
            <label>Trạng thái
              <select value={editing.status} onChange={(e) => setEditing({ ...editing, status: e.target.value })}>
                <option value="ACTIVE">Đang làm</option><option value="ON_LEAVE">Tạm nghỉ</option><option value="RESIGNED">Đã nghỉ</option>
              </select>
            </label>
            <label>Phòng ban
              <select value={editing.departmentId ?? ''} onChange={(e) => setEditing({ ...editing, departmentId: e.target.value })}>
                <option value="">-- Chọn --</option>
                {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
              </select>
            </label>
            <label>Chức vụ
              <select value={editing.positionId ?? ''} onChange={(e) => setEditing({ ...editing, positionId: e.target.value })}>
                <option value="">-- Chọn --</option>
                {positions.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
              </select>
            </label>
            <div className="full">{field('address', 'Địa chỉ')}</div>
            {error && <div className="alert full">{error}</div>}
            <div className="full form-actions">
              <button type="button" className="btn" onClick={() => setEditing(null)}>Hủy</button>
              <button className="btn btn-primary">Lưu</button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
}
