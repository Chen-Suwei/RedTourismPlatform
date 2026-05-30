-- ============================================
-- 为所有景点创建景点管理员
-- 用户名: scenic_ + 景点ID(3位补零)
-- 密码: 景点ID(3位补零)
-- 名称: 景点名称 + 管理员
-- 角色: scenic_admin
-- ============================================
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_003','003',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=3;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 3,id,NOW() FROM admin WHERE username='scenic_003';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_004','004',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=4;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 4,id,NOW() FROM admin WHERE username='scenic_004';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_005','005',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=5;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 5,id,NOW() FROM admin WHERE username='scenic_005';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_006','006',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=6;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 6,id,NOW() FROM admin WHERE username='scenic_006';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_007','007',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=7;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 7,id,NOW() FROM admin WHERE username='scenic_007';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_008','008',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=8;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 8,id,NOW() FROM admin WHERE username='scenic_008';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_009','009',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=9;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 9,id,NOW() FROM admin WHERE username='scenic_009';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_010','010',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=10;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 10,id,NOW() FROM admin WHERE username='scenic_010';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_011','011',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=11;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 11,id,NOW() FROM admin WHERE username='scenic_011';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_012','012',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=12;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 12,id,NOW() FROM admin WHERE username='scenic_012';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_013','013',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=13;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 13,id,NOW() FROM admin WHERE username='scenic_013';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_014','014',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=14;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 14,id,NOW() FROM admin WHERE username='scenic_014';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_015','015',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=15;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 15,id,NOW() FROM admin WHERE username='scenic_015';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_016','016',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=16;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 16,id,NOW() FROM admin WHERE username='scenic_016';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_017','017',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=17;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 17,id,NOW() FROM admin WHERE username='scenic_017';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_018','018',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=18;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 18,id,NOW() FROM admin WHERE username='scenic_018';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_019','019',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=19;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 19,id,NOW() FROM admin WHERE username='scenic_019';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_020','020',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=20;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 20,id,NOW() FROM admin WHERE username='scenic_020';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_021','021',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=21;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 21,id,NOW() FROM admin WHERE username='scenic_021';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_022','022',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=22;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 22,id,NOW() FROM admin WHERE username='scenic_022';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_023','023',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=23;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 23,id,NOW() FROM admin WHERE username='scenic_023';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_024','024',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=24;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 24,id,NOW() FROM admin WHERE username='scenic_024';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_025','025',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=25;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 25,id,NOW() FROM admin WHERE username='scenic_025';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_026','026',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=26;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 26,id,NOW() FROM admin WHERE username='scenic_026';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_027','027',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=27;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 27,id,NOW() FROM admin WHERE username='scenic_027';
INSERT IGNORE INTO admin (username,password,name,role,role_type,scenic_id) SELECT 'scenic_028','028',CONCAT(name,'管理员'),'管理员','scenic_admin',id FROM scenic WHERE id=28;
INSERT IGNORE INTO scenic_admin_link (scenic_id,admin_id,create_time) SELECT 28,id,NOW() FROM admin WHERE username='scenic_028';

-- 验证
SELECT id,username,password,name,role_type,scenic_id FROM admin WHERE role_type='scenic_admin' ORDER BY id;
