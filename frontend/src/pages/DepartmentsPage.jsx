import { useEffect, useState } from 'react';
import { departmentApi, errorMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';
import Modal from '../components/Modal';

export default function DepartmentsPage() {
  const { isManager } = useAuth();
  const [list, setList] = useState([]);
  const [editing, setEditing] = useState(null);
  const [error, setError] = useState('');

  const load = () => departmentApi.list().then(setList);
  useEffect(() => { load(); }, []);

  const save = async (e) => {
    e.preventDefault();
    try {
      if (editing.id) await departmentApi.update(editing.id, editing);
      else await departmentApi.create(editing);
      setEditing(null);
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  const remove = async (d) => {
    if (!window.confirm(`Xóa phòng ban ${d.name}?`)) return;
    try {
      await departmentApi.remove(d.id);
      load();
    } catch (err) {
      alert(errorMessage(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <h2>Phòng ban</h2>
        {isManager && <button className="btn btn-primary" onClick={() => { setError(''); setEditing({ code: '', name: '', description: '' }); }}>+ Thêm phòng ban</button>}
      </div>
      <table className="table">
        <thead><tr><th>Mã</th><th>Tên phòng ban</th><th>Mô tả</th><th>Số nhân viên</th>{isManager && <th />}</tr></thead>
        <tbody>
          {list.map((d) => (
            <tr key={d.id}>
              <td>{d.code}</td><td>{d.name}</td><td>{d.description}</td><td>{d.employeeCount}</td>
              {isManager && (
                <td className="actions">
                  <button className="btn btn-sm" onClick={() => { setError(''); setEditing(d); }}>Sửa</button>
                  <button className="btn btn-sm btn-danger" onClick={() => remove(d)}>Xóa</button>
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
      {editing && (
        <Modal title={editing.id ? 'Cập nhật phòng ban' : 'Thêm phòng ban'} onClose={() => setEditing(null)}>
          <form className="form-grid" onSubmit={save}>
            <label>Mã<input value={editing.code} onChange={(e) => setEditing({ ...editing, code: e.target.value })} required /></label>
            <label>Tên<input value={editing.name} onChange={(e) => setEditing({ ...editing, name: e.target.value })} required /></label>
            <label className="full">Mô tả<input value={editing.description || ''} onChange={(e) => setEditing({ ...editing, description: e.target.value })} /></label>
            {error && <div className="alert full">{error}</div>}
            <div className="full form-actions"><button className="btn btn-primary">Lưu</button></div>
          </form>
        </Modal>
      )}
    </div>
  );
}
