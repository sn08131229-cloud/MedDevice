USE medical_device_trace;

CREATE TABLE IF NOT EXISTS t_audit_log (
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

UPDATE t_user
SET password = '{bcrypt}$2a$12$08gQuy6CkY.1cCvX4w.ine3NPRtqlgUhHbuIy2zt2abs0o4VERZPS'
WHERE username IN (
  'admin',
  'regulator',
  'supplier1',
  'supplier2',
  'hospitalA',
  'hospitalB',
  'hospitalC'
);
