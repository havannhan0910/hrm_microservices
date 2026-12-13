export const money = (v) =>
  v == null ? '' : Number(v).toLocaleString('vi-VN', { maximumFractionDigits: 0 }) + ' ₫';

export const contractLabel = { FULL_TIME: 'Toàn thời gian', PART_TIME: 'Bán thời gian', INTERN: 'Thực tập' };
export const statusLabel = {
  ACTIVE: 'Đang làm', ON_LEAVE: 'Tạm nghỉ', RESIGNED: 'Đã nghỉ',
  PENDING: 'Chờ duyệt', APPROVED: 'Đã duyệt', REJECTED: 'Từ chối', CANCELLED: 'Đã hủy',
  PRESENT: 'Đúng giờ', LATE: 'Đi muộn', ABSENT: 'Vắng',
  DRAFT: 'Nháp', CONFIRMED: 'Đã chốt', PAID: 'Đã trả',
};
export const leaveTypeLabel = { ANNUAL: 'Phép năm', SICK: 'Nghỉ ốm', UNPAID: 'Không lương' };

export const todayIso = () => {
  const d = new Date();
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
};

export const Badge = ({ value }) => <span className={`badge badge-${value}`}>{statusLabel[value] || value}</span>;
