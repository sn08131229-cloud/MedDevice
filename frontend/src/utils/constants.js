export const ROLE_MAP = {
  ADMIN: '平台管理员',
  SUPPLIER: '供应商',
  HOSPITAL: '医院',
  REGULATOR: '监管方',
}

export const ORG_TYPE_MAP = {
  ADMIN: '平台管理方',
  SUPPLIER: '供应商',
  HOSPITAL: '医院',
  REGULATOR: '监管机构',
}

export const DEVICE_STATUS_MAP = {
  PRODUCED: '已生产',
  SUPPLIED: '已供应',
  IN_STOCK: '医院已入库',
  IN_USE: '使用中',
  BORROW_APPLYING: '借用申请中',
  BORROWED: '借用中',
  RETURNING: '归还中',
  RETURNED: '已归还',
  MAINTENANCE: '维修/保养中',
  QUALITY_CHECK: '质检中',
  DISINFECTION: '消毒中',
  RECALLED: '已召回',
  SCRAPPED: '已报废',
}

export const PURCHASE_STATUS_MAP = {
  PURCHASE_APPLIED: '待供应商审批',
  PURCHASE_APPROVED: '已审批待收货',
  PURCHASE_REJECTED: '已拒绝',
  PURCHASE_RECEIVED: '已收货入库',
}

export const BORROW_STATUS_MAP = {
  BORROW_APPLIED: '待借出医院审批',
  BORROW_APPROVED: '已审批待借出',
  BORROW_REJECTED: '已拒绝',
  LENT_OUT: '已借出待签收',
  BORROW_RECEIVED: '借入方已收到',
  RETURN_APPLIED: '归还申请中',
  RETURN_CONFIRMED: '已确认归还',
}

export const EVENT_TYPE_MAP = {
  DEVICE_REGISTER: '设备登记',
  PURCHASE_APPLY: '采购申请',
  PURCHASE_APPROVE: '采购审批通过',
  PURCHASE_REJECT: '采购审批拒绝',
  PURCHASE_RECEIVE: '采购收货入库',
  BORROW_APPLY: '借用申请',
  BORROW_APPROVE: '借用审批通过',
  BORROW_REJECT: '借用审批拒绝',
  DEVICE_LEND_OUT: '确认借出',
  BORROW_RECEIVE: '借入方确认收到',
  RETURN_APPLY: '发起归还',
  RETURN_CONFIRM: '确认归还',
  DEVICE_MAINTENANCE: '维修/保养',
  DEVICE_QUALITY_CHECK: '质检',
  DEVICE_DISINFECTION: '消毒',
  DEVICE_RECALL: '召回',
  DEVICE_SCRAP: '报废',
}

export const demoAccounts = [
  { label: '管理员', username: 'admin', password: '123456', role: 'ADMIN' },
  { label: '监管方', username: 'regulator', password: '123456', role: 'REGULATOR' },
  { label: '供应商 1', username: 'supplier1', password: '123456', role: 'SUPPLIER' },
  { label: '供应商 2', username: 'supplier2', password: '123456', role: 'SUPPLIER' },
  { label: '医院 A', username: 'hospitalA', password: '123456', role: 'HOSPITAL' },
  { label: '医院 B', username: 'hospitalB', password: '123456', role: 'HOSPITAL' },
  { label: '医院 C', username: 'hospitalC', password: '123456', role: 'HOSPITAL' },
]
