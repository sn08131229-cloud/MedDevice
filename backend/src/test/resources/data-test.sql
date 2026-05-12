INSERT INTO t_organization (org_id, org_name, org_type, contact_name, contact_phone, address, license_no, created_at, updated_at) VALUES
(1, '平台管理中心', 'ADMIN', '管理员', '010-10000000', '北京', 'ADMIN-TEST', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '监管局', 'REGULATOR', '监管员', '010-20000000', '北京', 'REG-TEST', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, '测试供应商', 'SUPPLIER', '供应商', '13800000001', '上海', 'SUP-TEST', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(20, '测试医院 A', 'HOSPITAL', '医院A', '13800000002', '杭州', 'HOS-A', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(21, '测试医院 B', 'HOSPITAL', '医院B', '13800000003', '杭州', 'HOS-B', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO t_user (id, username, password, real_name, role, org_id, org_name, status, created_at, updated_at) VALUES
(1, 'admin', '{noop}123456', '平台管理员', 'ADMIN', 1, '平台管理中心', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'supplier1', '{noop}123456', '测试供应商', 'SUPPLIER', 10, '测试供应商', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(20, 'hospitalA', '{noop}123456', '测试医院A', 'HOSPITAL', 20, '测试医院 A', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(21, 'hospitalB', '{noop}123456', '测试医院B', 'HOSPITAL', 21, '测试医院 B', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(30, 'regulator', '{noop}123456', '监管员', 'REGULATOR', 2, '监管局', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
