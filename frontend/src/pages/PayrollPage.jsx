import { useEffect, useState } from 'react';
import { errorMessage, payrollApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { Badge, contractLabel, money } from '../utils';

export default function PayrollPage() {
  const { isManager } = useAuth();
  const now = new Date();
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [year, setYear] = useState(now.getFullYear());
  const [rows, setRows] = useState([]);
  const [msg, setMsg] = useState('');
  const [loading, setLoading] = useState(false);

  const loadList = () =>
    (isManager ? payrollApi.list(month, year) : payrollApi.mine())
      .then(setRows)
      .catch((e) => setMsg(errorMessage(e)));

  useEffect(() => {
    let cancelled = false;

    if (!isManager) {
      payrollApi.mine()
        .then((data) => {
          if (!cancelled) setRows(data);
        })
        .catch((e) => {
          if (!cancelled) setMsg(errorMessage(e));
        });
      return () => {
        cancelled = true;
      };
    }

    if (!Number.isInteger(year) || year < 2000 || year > 2100) {
      return undefined;
    }

    const timer = setTimeout(async () => {
      setLoading(true);
      setMsg('');
      try {
        const calculated = await payrollApi.calculate(month, year);
        const list = await payrollApi.list(month, year);
        if (!cancelled) {
          setRows(list);
          setMsg(`Đã tính lương tháng ${month}/${year} cho ${calculated.length} nhân viên`);
        }
      } catch (e) {
        if (!cancelled) {
          setMsg(errorMessage(e));
          payrollApi.list(month, year)
            .then((list) => {
              if (!cancelled) setRows(list);
            })
            .catch(() => {});
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    }, 150);

    return () => {
      cancelled = true;
      clearTimeout(timer);
    };
  }, [month, year, isManager]);

  const calculate = async () => {
    setLoading(true);
    setMsg('');
    try {
      const r = await payrollApi.calculate(month, year);
      const list = await payrollApi.list(month, year);
      setRows(list);
      setMsg(`Đã tính lương tháng ${month}/${year} cho ${r.length} nhân viên`);
    } catch (e) {
      setMsg(errorMessage(e));
    } finally {
      setLoading(false);
    }
  };

  const act = async (fn, id) => {
    try {
      await fn(id);
      await loadList();
    } catch (e) {
      setMsg(errorMessage(e));
    }
  };

  const total = rows.reduce((s, r) => s + Number(r.netSalary || 0), 0);

  return (
    <div>
      <div className="page-header"><h2>{isManager ? 'Bảng lương' : 'Phiếu lương của tôi'}</h2></div>
      {isManager && (
        <div className="toolbar">
          <select value={month} onChange={(e) => setMonth(+e.target.value)}>
            {Array.from({ length: 12 }, (_, i) => <option key={i} value={i + 1}>Tháng {i + 1}</option>)}
          </select>
          <input type="number" value={year} onChange={(e) => setYear(+e.target.value)} style={{ width: 100 }} />
          <button className="btn btn-primary" onClick={calculate} disabled={loading}>{loading ? 'Đang tính...' : 'Tính lại lương'}</button>
        </div>
      )}
      {msg && <div className="info">{msg}</div>}
      <table className="table">
        <thead>
          <tr><th>Kỳ</th><th>Mã NV</th><th>Họ tên</th><th>Hợp đồng</th><th>Công</th><th>Lương gộp</th><th>Bảo hiểm</th><th>Thuế TNCN</th><th>Thực lĩnh</th><th>Trạng thái</th>{isManager && <th />}</tr>
        </thead>
        <tbody>
          {rows.map((p) => (
            <tr key={p.id}>
              <td>{p.month}/{p.year}</td><td>{p.employeeCode}</td><td>{p.employeeName}</td>
              <td>{contractLabel[p.contractType]}</td><td>{p.workedDays}/{p.standardDays}</td>
              <td>{money(p.grossSalary)}</td><td>{money(p.insurance)}</td><td>{money(p.personalTax)}</td>
              <td><b>{money(p.netSalary)}</b></td><td><Badge value={p.status} /></td>
              {isManager && (
                <td className="actions">
                  {p.status === 'DRAFT' && <button className="btn btn-sm" onClick={() => act(payrollApi.confirm, p.id)}>Chốt</button>}
                  {p.status === 'CONFIRMED' && <button className="btn btn-sm btn-primary" onClick={() => act(payrollApi.paid, p.id)}>Đã trả</button>}
                </td>
              )}
            </tr>
          ))}
          {rows.length === 0 && (
            <tr><td colSpan={isManager ? 11 : 10} className="muted">{loading ? 'Đang tính lương...' : 'Chưa có dữ liệu'}</td></tr>
          )}
        </tbody>
        {isManager && rows.length > 0 && (
          <tfoot><tr><td colSpan={8}>Tổng thực lĩnh</td><td colSpan={3}><b>{money(total)}</b></td></tr></tfoot>
        )}
      </table>
    </div>
  );
}
