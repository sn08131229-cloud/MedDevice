CREATE DATABASE IF NOT EXISTS medical_device_trace
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE medical_device_trace;

DROP TABLE IF EXISTS t_flow_record;
DROP TABLE IF EXISTS t_audit_log;
DROP TABLE IF EXISTS t_borrow_order;
DROP TABLE IF EXISTS t_purchase_order;
DROP TABLE IF EXISTS t_device;
DROP TABLE IF EXISTS t_user;
DROP TABLE IF EXISTS t_organization;

CREATE TABLE t_organization (
  org_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  org_name VARCHAR(128) NOT NULL,
  org_type VARCHAR(32) NOT NULL,
  contact_name VARCHAR(64) DEFAULT '',
  contact_phone VARCHAR(32) DEFAULT '',
  address VARCHAR(255) DEFAULT '',
  license_no VARCHAR(128) DEFAULT '',
  created_at DATETIME NULL,
  updated_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(128) NOT NULL,
  real_name VARCHAR(64) NOT NULL,
  role VARCHAR(32) NOT NULL,
  org_id BIGINT NOT NULL,
  org_name VARCHAR(128) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NULL,
  updated_at DATETIME NULL,
  INDEX idx_user_org (org_id),
  INDEX idx_user_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_device (
  device_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_code VARCHAR(64) NOT NULL UNIQUE,
  device_name VARCHAR(128) NOT NULL,
  device_type VARCHAR(64) DEFAULT '',
  model VARCHAR(128) DEFAULT '',
  manufacturer VARCHAR(128) NOT NULL,
  supplier_id BIGINT NOT NULL,
  supplier_name VARCHAR(128) NOT NULL,
  batch_no VARCHAR(64) DEFAULT '',
  serial_no VARCHAR(64) DEFAULT '',
  production_date DATE NULL,
  valid_until DATE NULL,
  current_owner_org_id BIGINT NOT NULL,
  current_owner_org_name VARCHAR(128) NOT NULL,
  current_holder_org_id BIGINT NOT NULL,
  current_holder_org_name VARCHAR(128) NOT NULL,
  status VARCHAR(32) NOT NULL,
  maintenance_status VARCHAR(64) DEFAULT 'NORMAL',
  created_at DATETIME NULL,
  updated_at DATETIME NULL,
  INDEX idx_device_supplier (supplier_id),
  INDEX idx_device_owner (current_owner_org_id),
  INDEX idx_device_holder (current_holder_org_id),
  INDEX idx_device_status (status),
  INDEX idx_device_batch (batch_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_purchase_order (
  order_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_id BIGINT NOT NULL,
  device_code VARCHAR(64) NOT NULL,
  supplier_id BIGINT NOT NULL,
  supplier_name VARCHAR(128) NOT NULL,
  hospital_id BIGINT NOT NULL,
  hospital_name VARCHAR(128) NOT NULL,
  apply_time DATETIME NOT NULL,
  approve_time DATETIME NULL,
  receive_time DATETIME NULL,
  status VARCHAR(32) NOT NULL,
  remark VARCHAR(512) DEFAULT '',
  created_at DATETIME NULL,
  updated_at DATETIME NULL,
  INDEX idx_purchase_device (device_code),
  INDEX idx_purchase_supplier (supplier_id),
  INDEX idx_purchase_hospital (hospital_id),
  INDEX idx_purchase_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_borrow_order (
  borrow_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_id BIGINT NOT NULL,
  device_code VARCHAR(64) NOT NULL,
  lender_hospital_id BIGINT NOT NULL,
  lender_hospital_name VARCHAR(128) NOT NULL,
  borrower_hospital_id BIGINT NOT NULL,
  borrower_hospital_name VARCHAR(128) NOT NULL,
  reason VARCHAR(512) DEFAULT '',
  expected_return_date DATE NULL,
  apply_time DATETIME NOT NULL,
  approve_time DATETIME NULL,
  lend_time DATETIME NULL,
  receive_time DATETIME NULL,
  return_apply_time DATETIME NULL,
  return_confirm_time DATETIME NULL,
  status VARCHAR(32) NOT NULL,
  remark VARCHAR(512) DEFAULT '',
  created_at DATETIME NULL,
  updated_at DATETIME NULL,
  INDEX idx_borrow_device (device_code),
  INDEX idx_borrow_lender (lender_hospital_id),
  INDEX idx_borrow_borrower (borrower_hospital_id),
  INDEX idx_borrow_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_flow_record (
  flow_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_id BIGINT NOT NULL,
  device_code VARCHAR(64) NOT NULL,
  event_type VARCHAR(64) NOT NULL,
  from_org_id BIGINT NULL,
  from_org_name VARCHAR(128) DEFAULT '',
  to_org_id BIGINT NULL,
  to_org_name VARCHAR(128) DEFAULT '',
  operator VARCHAR(64) NOT NULL,
  operate_time DATETIME NOT NULL,
  business_id BIGINT NULL,
  business_type VARCHAR(32) NOT NULL,
  remark VARCHAR(512) DEFAULT '',
  data_hash VARCHAR(64) NOT NULL,
  tx_hash VARCHAR(66) NOT NULL,
  block_number BIGINT DEFAULT 0,
  chain_status VARCHAR(32) NOT NULL,
  verify_status VARCHAR(32) DEFAULT 'PASS',
  INDEX idx_flow_device (device_code),
  INDEX idx_flow_tx (tx_hash),
  INDEX idx_flow_event (event_type),
  INDEX idx_flow_org_from (from_org_id),
  INDEX idx_flow_org_to (to_org_id),
  INDEX idx_flow_time (operate_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE t_audit_log (
  audit_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NULL,
  username VARCHAR(64) DEFAULT '',
  role VARCHAR(32) DEFAULT '',
  org_id BIGINT NULL,
  org_name VARCHAR(128) DEFAULT '',
  action VARCHAR(64) NOT NULL,
  resource_type VARCHAR(64) DEFAULT '',
  resource_id VARCHAR(128) DEFAULT '',
  ip_address VARCHAR(64) DEFAULT '',
  user_agent VARCHAR(512) DEFAULT '',
  success TINYINT NOT NULL DEFAULT 1,
  message VARCHAR(512) DEFAULT '',
  created_at DATETIME NULL,
  INDEX idx_audit_user (user_id),
  INDEX idx_audit_action (action),
  INDEX idx_audit_resource (resource_type, resource_id),
  INDEX idx_audit_time (created_at),
  INDEX idx_audit_success (success)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO t_organization (org_id, org_name, org_type, contact_name, contact_phone, address, license_no) VALUES
(1, 'Platform Admin Center', 'ADMIN', 'System Admin', '010-10000000', 'Beijing Medical Alliance Center', 'ADMIN-2026-001'),
(2, 'Provincial Medical Device Regulator', 'REGULATOR', 'Regulator', '010-20000000', 'Beijing Regulator Street 1', 'REG-2026-001'),
(10, 'Huakang Medical Supply Co Ltd', 'SUPPLIER', 'Li Supply', '13800001001', 'Shanghai Zhangjiang Park', 'SUP-2026-001'),
(11, 'Ruiyuan Biomed Tech Co Ltd', 'SUPPLIER', 'Zhou Supply', '13800001002', 'Suzhou BioBay', 'SUP-2026-002'),
(20, 'First Peoples Hospital', 'HOSPITAL', 'Director Wang', '13800002001', 'Hangzhou Health Road 100', 'HOS-2026-001'),
(21, 'Second Central Hospital', 'HOSPITAL', 'Director Zhao', '13800002002', 'Hangzhou MedLink Road 88', 'HOS-2026-002'),
(22, 'Third Rehabilitation Hospital', 'HOSPITAL', 'Director Chen', '13800002003', 'Hangzhou Rehab Road 66', 'HOS-2026-003');

INSERT INTO t_user (id, username, password, real_name, role, org_id, org_name, status) VALUES
(1, 'admin', '{bcrypt}$2a$12$08gQuy6CkY.1cCvX4w.ine3NPRtqlgUhHbuIy2zt2abs0o4VERZPS', 'Platform Admin', 'ADMIN', 1, 'Platform Admin Center', 1),
(2, 'regulator', '{bcrypt}$2a$12$08gQuy6CkY.1cCvX4w.ine3NPRtqlgUhHbuIy2zt2abs0o4VERZPS', 'Regulator Account', 'REGULATOR', 2, 'Provincial Medical Device Regulator', 1),
(10, 'supplier1', '{bcrypt}$2a$12$08gQuy6CkY.1cCvX4w.ine3NPRtqlgUhHbuIy2zt2abs0o4VERZPS', 'Huakang Supplier', 'SUPPLIER', 10, 'Huakang Medical Supply Co Ltd', 1),
(11, 'supplier2', '{bcrypt}$2a$12$08gQuy6CkY.1cCvX4w.ine3NPRtqlgUhHbuIy2zt2abs0o4VERZPS', 'Ruiyuan Supplier', 'SUPPLIER', 11, 'Ruiyuan Biomed Tech Co Ltd', 1),
(20, 'hospitalA', '{bcrypt}$2a$12$08gQuy6CkY.1cCvX4w.ine3NPRtqlgUhHbuIy2zt2abs0o4VERZPS', 'Hospital A Account', 'HOSPITAL', 20, 'First Peoples Hospital', 1),
(21, 'hospitalB', '{bcrypt}$2a$12$08gQuy6CkY.1cCvX4w.ine3NPRtqlgUhHbuIy2zt2abs0o4VERZPS', 'Hospital B Account', 'HOSPITAL', 21, 'Second Central Hospital', 1),
(22, 'hospitalC', '{bcrypt}$2a$12$08gQuy6CkY.1cCvX4w.ine3NPRtqlgUhHbuIy2zt2abs0o4VERZPS', 'Hospital C Account', 'HOSPITAL', 22, 'Third Rehabilitation Hospital', 1);

INSERT INTO t_device (
  device_id, device_code, device_name, device_type, model, manufacturer,
  supplier_id, supplier_name, batch_no, serial_no, production_date, valid_until,
  current_owner_org_id, current_owner_org_name, current_holder_org_id, current_holder_org_name,
  status, maintenance_status, created_at, updated_at
) VALUES
(1, 'MD-2026-XR-001', 'Mobile Digital X-Ray System', 'Imaging', 'XR-Mobile-A1', 'Huakang Precision Medical Factory',
 10, 'Huakang Medical Supply Co Ltd', 'BATCH-XR-202605', 'SN-XR-0001', '2026-04-18', '2031-04-18',
 20, 'First Peoples Hospital', 20, 'First Peoples Hospital', 'RETURNED', 'NORMAL', '2026-05-01 09:00:00', '2026-05-07 16:30:00'),
(2, 'MD-2026-MRI-001', 'MRI Compatible Infusion Pump', 'Infusion', 'MRI-INF-P2', 'Huakang Precision Medical Factory',
 10, 'Huakang Medical Supply Co Ltd', 'BATCH-INF-202605', 'SN-INF-0001', '2026-04-20', '2031-04-20',
 10, 'Huakang Medical Supply Co Ltd', 10, 'Huakang Medical Supply Co Ltd', 'SUPPLIED', 'NORMAL', '2026-05-02 09:00:00', '2026-05-02 09:00:00'),
(3, 'MD-2026-MON-001', 'Multi-Parameter Patient Monitor', 'Monitor', 'VITAL-M8', 'Ruiyuan Life Tech Factory',
 11, 'Ruiyuan Biomed Tech Co Ltd', 'BATCH-MON-202605', 'SN-MON-0001', '2026-04-12', '2031-04-12',
 21, 'Second Central Hospital', 21, 'Second Central Hospital', 'IN_STOCK', 'NORMAL', '2026-05-03 09:00:00', '2026-05-03 09:00:00'),
(4, 'MD-2026-ENDO-001', 'HD Electronic Endoscope System', 'Endoscope', 'ENDO-HD-9', 'Ruiyuan Life Tech Factory',
 11, 'Ruiyuan Biomed Tech Co Ltd', 'BATCH-ENDO-202605', 'SN-ENDO-0001', '2026-04-22', '2031-04-22',
 11, 'Ruiyuan Biomed Tech Co Ltd', 11, 'Ruiyuan Biomed Tech Co Ltd', 'SUPPLIED', 'NORMAL', '2026-05-04 09:00:00', '2026-05-04 09:00:00');

INSERT INTO t_purchase_order (
  order_id, device_id, device_code, supplier_id, supplier_name, hospital_id, hospital_name,
  apply_time, approve_time, receive_time, status, remark, created_at, updated_at
) VALUES
(1001, 1, 'MD-2026-XR-001', 10, 'Huakang Medical Supply Co Ltd', 20, 'First Peoples Hospital',
 '2026-05-01 10:00:00', '2026-05-01 11:00:00', '2026-05-02 15:00:00',
 'PURCHASE_RECEIVED', 'Demo purchase path for mobile DR device', '2026-05-01 10:00:00', '2026-05-02 15:00:00');

INSERT INTO t_borrow_order (
  borrow_id, device_id, device_code, lender_hospital_id, lender_hospital_name,
  borrower_hospital_id, borrower_hospital_name, reason, expected_return_date,
  apply_time, approve_time, lend_time, receive_time, return_apply_time, return_confirm_time,
  status, remark, created_at, updated_at
) VALUES
(2001, 1, 'MD-2026-XR-001', 20, 'First Peoples Hospital', 21, 'Second Central Hospital',
 'Temporary expansion requires mobile DR device', '2026-05-10',
 '2026-05-05 09:30:00', '2026-05-05 10:00:00', '2026-05-05 14:00:00',
 '2026-05-05 15:30:00', '2026-05-07 09:00:00', '2026-05-07 16:30:00',
 'RETURN_CONFIRMED', 'Demo borrow and return path completed', '2026-05-05 09:30:00', '2026-05-07 16:30:00');

INSERT INTO t_flow_record (
  flow_id, device_id, device_code, event_type, from_org_id, from_org_name, to_org_id, to_org_name,
  operator, operate_time, business_id, business_type, remark, data_hash, tx_hash, block_number, chain_status, verify_status
) VALUES
(1, 1, 'MD-2026-XR-001', 'DEVICE_REGISTER', 10, 'Huakang Medical Supply Co Ltd', 10, 'Huakang Medical Supply Co Ltd',
 'supplier1', '2026-05-01 09:00:00', 1, 'DEVICE', 'Supplier registered device',
 SHA2(CONCAT_WS('|','MD-2026-XR-001','DEVICE_REGISTER','10','10','1','DEVICE','supplier1','2026-05-01 09:00:00','Supplier registered device'),256),
 CONCAT('0x',SHA2('tx|MD-2026-XR-001|DEVICE_REGISTER|1',256)), 12001, 'MOCK_SUCCESS', 'PASS'),
(2, 1, 'MD-2026-XR-001', 'PURCHASE_APPLY', 20, 'First Peoples Hospital', 10, 'Huakang Medical Supply Co Ltd',
 'hospitalA', '2026-05-01 10:00:00', 1001, 'PURCHASE', 'Demo purchase path for mobile DR device',
 SHA2(CONCAT_WS('|','MD-2026-XR-001','PURCHASE_APPLY','20','10','1001','PURCHASE','hospitalA','2026-05-01 10:00:00','Demo purchase path for mobile DR device'),256),
 CONCAT('0x',SHA2('tx|MD-2026-XR-001|PURCHASE_APPLY|1001',256)), 12002, 'MOCK_SUCCESS', 'PASS'),
(3, 1, 'MD-2026-XR-001', 'PURCHASE_APPROVE', 10, 'Huakang Medical Supply Co Ltd', 20, 'First Peoples Hospital',
 'supplier1', '2026-05-01 11:00:00', 1001, 'PURCHASE', 'Supplier approved delivery',
 SHA2(CONCAT_WS('|','MD-2026-XR-001','PURCHASE_APPROVE','10','20','1001','PURCHASE','supplier1','2026-05-01 11:00:00','Supplier approved delivery'),256),
 CONCAT('0x',SHA2('tx|MD-2026-XR-001|PURCHASE_APPROVE|1001',256)), 12003, 'MOCK_SUCCESS', 'PASS'),
(4, 1, 'MD-2026-XR-001', 'PURCHASE_RECEIVE', 10, 'Huakang Medical Supply Co Ltd', 20, 'First Peoples Hospital',
 'hospitalA', '2026-05-02 15:00:00', 1001, 'PURCHASE', 'Hospital confirmed stock-in',
 SHA2(CONCAT_WS('|','MD-2026-XR-001','PURCHASE_RECEIVE','10','20','1001','PURCHASE','hospitalA','2026-05-02 15:00:00','Hospital confirmed stock-in'),256),
 CONCAT('0x',SHA2('tx|MD-2026-XR-001|PURCHASE_RECEIVE|1001',256)), 12004, 'MOCK_SUCCESS', 'PASS'),
(5, 1, 'MD-2026-XR-001', 'BORROW_APPLY', 21, 'Second Central Hospital', 20, 'First Peoples Hospital',
 'hospitalB', '2026-05-05 09:30:00', 2001, 'BORROW', 'Temporary expansion requires mobile DR device',
 SHA2(CONCAT_WS('|','MD-2026-XR-001','BORROW_APPLY','21','20','2001','BORROW','hospitalB','2026-05-05 09:30:00','Temporary expansion requires mobile DR device'),256),
 CONCAT('0x',SHA2('tx|MD-2026-XR-001|BORROW_APPLY|2001',256)), 12005, 'MOCK_SUCCESS', 'PASS'),
(6, 1, 'MD-2026-XR-001', 'BORROW_APPROVE', 20, 'First Peoples Hospital', 21, 'Second Central Hospital',
 'hospitalA', '2026-05-05 10:00:00', 2001, 'BORROW', 'Lender hospital approved borrowing',
 SHA2(CONCAT_WS('|','MD-2026-XR-001','BORROW_APPROVE','20','21','2001','BORROW','hospitalA','2026-05-05 10:00:00','Lender hospital approved borrowing'),256),
 CONCAT('0x',SHA2('tx|MD-2026-XR-001|BORROW_APPROVE|2001',256)), 12006, 'MOCK_SUCCESS', 'PASS'),
(7, 1, 'MD-2026-XR-001', 'DEVICE_LEND_OUT', 20, 'First Peoples Hospital', 21, 'Second Central Hospital',
 'hospitalA', '2026-05-05 14:00:00', 2001, 'BORROW', 'Lender confirmed device sent out',
 SHA2(CONCAT_WS('|','MD-2026-XR-001','DEVICE_LEND_OUT','20','21','2001','BORROW','hospitalA','2026-05-05 14:00:00','Lender confirmed device sent out'),256),
 CONCAT('0x',SHA2('tx|MD-2026-XR-001|DEVICE_LEND_OUT|2001',256)), 12007, 'MOCK_SUCCESS', 'PASS'),
(8, 1, 'MD-2026-XR-001', 'BORROW_RECEIVE', 20, 'First Peoples Hospital', 21, 'Second Central Hospital',
 'hospitalB', '2026-05-05 15:30:00', 2001, 'BORROW', 'Borrower confirmed device received',
 SHA2(CONCAT_WS('|','MD-2026-XR-001','BORROW_RECEIVE','20','21','2001','BORROW','hospitalB','2026-05-05 15:30:00','Borrower confirmed device received'),256),
 CONCAT('0x',SHA2('tx|MD-2026-XR-001|BORROW_RECEIVE|2001',256)), 12008, 'MOCK_SUCCESS', 'PASS'),
(9, 1, 'MD-2026-XR-001', 'RETURN_APPLY', 21, 'Second Central Hospital', 20, 'First Peoples Hospital',
 'hospitalB', '2026-05-07 09:00:00', 2001, 'BORROW', 'Borrower applied for return',
 SHA2(CONCAT_WS('|','MD-2026-XR-001','RETURN_APPLY','21','20','2001','BORROW','hospitalB','2026-05-07 09:00:00','Borrower applied for return'),256),
 CONCAT('0x',SHA2('tx|MD-2026-XR-001|RETURN_APPLY|2001',256)), 12009, 'MOCK_SUCCESS', 'PASS'),
(10, 1, 'MD-2026-XR-001', 'RETURN_CONFIRM', 21, 'Second Central Hospital', 20, 'First Peoples Hospital',
 'hospitalA', '2026-05-07 16:30:00', 2001, 'BORROW', 'Lender confirmed return stock-in',
 SHA2(CONCAT_WS('|','MD-2026-XR-001','RETURN_CONFIRM','21','20','2001','BORROW','hospitalA','2026-05-07 16:30:00','Lender confirmed return stock-in'),256),
 CONCAT('0x',SHA2('tx|MD-2026-XR-001|RETURN_CONFIRM|2001',256)), 12010, 'MOCK_SUCCESS', 'PASS');
