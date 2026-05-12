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
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE t_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(128) NOT NULL,
  real_name VARCHAR(64) NOT NULL,
  role VARCHAR(32) NOT NULL,
  org_id BIGINT NOT NULL,
  org_name VARCHAR(128) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE t_device (
  device_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_code VARCHAR(64) NOT NULL UNIQUE,
  device_name VARCHAR(128) NOT NULL,
  device_type VARCHAR(64),
  model VARCHAR(128),
  manufacturer VARCHAR(128) NOT NULL,
  supplier_id BIGINT NOT NULL,
  supplier_name VARCHAR(128) NOT NULL,
  batch_no VARCHAR(64),
  serial_no VARCHAR(64),
  production_date DATE,
  valid_until DATE,
  current_owner_org_id BIGINT NOT NULL,
  current_owner_org_name VARCHAR(128) NOT NULL,
  current_holder_org_id BIGINT NOT NULL,
  current_holder_org_name VARCHAR(128) NOT NULL,
  status VARCHAR(32) NOT NULL,
  maintenance_status VARCHAR(64),
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE t_purchase_order (
  order_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_id BIGINT NOT NULL,
  device_code VARCHAR(64) NOT NULL,
  supplier_id BIGINT NOT NULL,
  supplier_name VARCHAR(128) NOT NULL,
  hospital_id BIGINT NOT NULL,
  hospital_name VARCHAR(128) NOT NULL,
  apply_time DATETIME NOT NULL,
  approve_time DATETIME,
  receive_time DATETIME,
  status VARCHAR(32) NOT NULL,
  remark VARCHAR(512),
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE t_borrow_order (
  borrow_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_id BIGINT NOT NULL,
  device_code VARCHAR(64) NOT NULL,
  lender_hospital_id BIGINT NOT NULL,
  lender_hospital_name VARCHAR(128) NOT NULL,
  borrower_hospital_id BIGINT NOT NULL,
  borrower_hospital_name VARCHAR(128) NOT NULL,
  reason VARCHAR(512),
  expected_return_date DATE,
  apply_time DATETIME NOT NULL,
  approve_time DATETIME,
  lend_time DATETIME,
  receive_time DATETIME,
  return_apply_time DATETIME,
  return_confirm_time DATETIME,
  status VARCHAR(32) NOT NULL,
  remark VARCHAR(512),
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE t_flow_record (
  flow_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_id BIGINT NOT NULL,
  device_code VARCHAR(64) NOT NULL,
  event_type VARCHAR(64) NOT NULL,
  from_org_id BIGINT,
  from_org_name VARCHAR(128),
  to_org_id BIGINT,
  to_org_name VARCHAR(128),
  operator VARCHAR(64) NOT NULL,
  operate_time DATETIME NOT NULL,
  business_id BIGINT,
  business_type VARCHAR(32) NOT NULL,
  remark VARCHAR(512),
  data_hash VARCHAR(64) NOT NULL,
  tx_hash VARCHAR(66) NOT NULL,
  block_number BIGINT,
  chain_status VARCHAR(32) NOT NULL,
  verify_status VARCHAR(32)
);

CREATE TABLE t_audit_log (
  audit_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  username VARCHAR(64),
  role VARCHAR(32),
  org_id BIGINT,
  org_name VARCHAR(128),
  action VARCHAR(64) NOT NULL,
  resource_type VARCHAR(64),
  resource_id VARCHAR(128),
  ip_address VARCHAR(64),
  user_agent VARCHAR(512),
  success TINYINT NOT NULL DEFAULT 1,
  message VARCHAR(512),
  created_at DATETIME
);
