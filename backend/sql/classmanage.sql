-- ============================================
-- 高校班级管理系统 数据库脚本（MySQL 5.7+/8.0）
-- ============================================
CREATE DATABASE IF NOT EXISTS classmanage DEFAULT CHARACTER SET utf8mb4;
USE classmanage;

-- 用户表（登录用：系统管理员 / 班委 / 学生，班委与学生用学号登录，登录时自动识别）
CREATE TABLE IF NOT EXISTS t_user (
  id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(20) NOT NULL UNIQUE COMMENT '管理员账号或学号',
  password VARCHAR(32) NOT NULL,
  real_name VARCHAR(20) NOT NULL,
  role VARCHAR(10) NOT NULL DEFAULT 'user' COMMENT 'admin=管理员 committee=班委 student=学生'
) COMMENT '系统用户表';

-- 登录密码表（学生 / 班委的独立密码，学号 → 密码；无记录视为初始密码 123456，登录后可在左下角 🔑 自行修改）
CREATE TABLE IF NOT EXISTS t_login_pwd (
  username VARCHAR(20) PRIMARY KEY COMMENT '学号',
  password VARCHAR(32) NOT NULL,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '学生/班委登录密码表';

-- 班级人员表
CREATE TABLE IF NOT EXISTS t_person (
  id INT PRIMARY KEY AUTO_INCREMENT,
  student_no VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
  name VARCHAR(20) NOT NULL,
  gender VARCHAR(2) DEFAULT '男',
  dorm VARCHAR(20),
  phone VARCHAR(15),
  status VARCHAR(10) DEFAULT '在读' COMMENT '在读/休学'
) COMMENT '班级人员表';

-- 班委会表（同一职务同一任期仅一条任命记录，防止重复任命）
CREATE TABLE IF NOT EXISTS t_committee (
  id INT PRIMARY KEY AUTO_INCREMENT,
  position VARCHAR(20) NOT NULL COMMENT '职务名称',
  holder_no VARCHAR(20) NOT NULL COMMENT '担任人学号（t_person.student_no）',
  term VARCHAR(20) DEFAULT '2025-2026' COMMENT '任期',
  UNIQUE KEY uk_position (position)
) COMMENT '班委会表';

-- 值日安排表
CREATE TABLE IF NOT EXISTS t_duty (
  id INT PRIMARY KEY AUTO_INCREMENT,
  duty_date DATE NOT NULL COMMENT '值日日期',
  persons VARCHAR(100) NOT NULL COMMENT '值日人员（顿号分隔的姓名）',
  task VARCHAR(200) COMMENT '任务内容'
) COMMENT '值日安排表';

-- 班级活动表
CREATE TABLE IF NOT EXISTS t_activity (
  id INT PRIMARY KEY AUTO_INCREMENT,
  act_date DATE NOT NULL,
  title VARCHAR(50) NOT NULL,
  type VARCHAR(20) DEFAULT '其他' COMMENT '文体活动/学习活动/志愿服务/主题班会/其他',
  location VARCHAR(50),
  join_count INT DEFAULT 0,
  description VARCHAR(300)
) COMMENT '班级活动记录表';

-- 班级留言簿（同一人不能重复发送相同内容）
CREATE TABLE IF NOT EXISTS t_message (
  id INT PRIMARY KEY AUTO_INCREMENT,
  author VARCHAR(20) NOT NULL,
  content VARCHAR(200) NOT NULL,
  reply VARCHAR(200) COMMENT '兼容旧数据，新回复请使用 t_message_reply',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_author_content (author, content)
) COMMENT '班级留言簿';

-- 留言回复记录（管理员 / 班委 / 学生 均可回复，每条回复独立保留）
CREATE TABLE IF NOT EXISTS t_message_reply (
  id INT PRIMARY KEY AUTO_INCREMENT,
  message_id INT NOT NULL COMMENT '所属留言 id（t_message.id）',
  author VARCHAR(20) NOT NULL COMMENT '回复人姓名',
  role VARCHAR(10) NOT NULL DEFAULT 'student' COMMENT 'admin/committee/student',
  content VARCHAR(200) NOT NULL,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_mid (message_id)
) COMMENT '留言回复记录表';

-- ---------- 初始数据 ----------
INSERT IGNORE INTO t_user (username, password, real_name, role) VALUES
('admin', '123456', '管理员', 'admin');

INSERT IGNORE INTO t_person (student_no, name, gender, dorm, phone, status) VALUES
('20250201','张明','男','4#302','13800000001','在读'),
('20250202','李华','男','4#302','13800000002','在读'),
('20250203','王芳','女','6#201','13800000003','在读'),
('20250204','刘洋','男','4#303','13800000004','在读'),
('20250205','陈静','女','6#201','13800000005','在读'),
('20250206','杨帆','男','4#303','13800000006','在读'),
('20250207','赵雪','女','6#202','13800000007','在读'),
('20250208','孙磊','男','4#304','13800000008','在读'),
('20250209','周婷','女','6#202','13800000009','在读'),
('20250210','吴强','男','4#304','13800000010','在读');

INSERT IGNORE INTO t_committee (position, holder_no, term) VALUES
('班长','20250201','2025-2026'),
('团支书','20250203','2025-2026'),
('学习委员','20250205','2025-2026'),
('生活委员','20250207','2025-2026'),
('体育委员','20250204','2025-2026'),
('文艺委员','20250209','2025-2026');

INSERT IGNORE INTO t_duty (duty_date, persons, task) VALUES
(CURDATE(), '张明、李华', '教室清扫、垃圾清理、黑板擦拭'),
(ADDDATE(CURDATE(),1), '王芳、陈静', '教室清扫、垃圾清理、黑板擦拭'),
(ADDDATE(CURDATE(),2), '刘洋、杨帆', '教室清扫、垃圾清理、黑板擦拭');

INSERT IGNORE INTO t_activity (act_date, title, type, location, join_count, description) VALUES
(ADDDATE(CURDATE(),-40),'开学第一课主题班会','主题班会','教学楼A301',30,'新学期动员，明确班级目标与纪律要求'),
(ADDDATE(CURDATE(),-25),'秋日校园定向越野','文体活动','校园东区',26,'分组打卡定向点标，增进同学感情'),
(ADDDATE(CURDATE(),-12),'图书馆志愿整理服务','志愿服务','校图书馆',18,'协助图书归架与借阅秩序维护'),
(ADDDATE(CURDATE(),-5),'高等数学互助学习小组','学习活动','教学楼B203',22,'期中考前重点章节集中答疑');

INSERT IGNORE INTO t_message (author, content) VALUES
('张明','下周班级篮球赛报名开始啦，想参加的同学找我登记！'),
('王芳','大家记得本周五前把团费交给我~'),
('陈静','有同学捡到一张校园卡吗？在B203教室附近丢的。');

INSERT INTO t_message_reply (message_id, author, role, content)
SELECT m.id, '班长', 'committee', '收到，体育委员负责组织分组。'
FROM t_message m
WHERE m.author='张明' AND m.content='下周班级篮球赛报名开始啦，想参加的同学找我登记！'
  AND NOT EXISTS (SELECT 1 FROM t_message_reply r WHERE r.message_id=m.id AND r.author='班长');

INSERT INTO t_message_reply (message_id, author, role, content)
SELECT m.id, '生活委员', 'committee', '已放到生活委员处，课间来领。'
FROM t_message m
WHERE m.author='陈静' AND m.content='有同学捡到一张校园卡吗？在B203教室附近丢的。'
  AND NOT EXISTS (SELECT 1 FROM t_message_reply r WHERE r.message_id=m.id AND r.author='生活委员');

-- ============ 新增模块：班费管理 / 请假管理 / 荣誉记录 ============

-- 班费收支表
CREATE TABLE IF NOT EXISTS t_fund (
  id INT PRIMARY KEY AUTO_INCREMENT,
  f_date DATE NOT NULL COMMENT '收支日期',
  type VARCHAR(10) NOT NULL COMMENT '类型：收入/支出',
  amount DECIMAL(10,2) NOT NULL COMMENT '金额（元）',
  item VARCHAR(100) NOT NULL COMMENT '来源或用途',
  handler_no VARCHAR(20) DEFAULT NULL COMMENT '经手人学号',
  remark VARCHAR(200) DEFAULT NULL COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班费收支记录';

INSERT INTO t_fund(f_date,type,amount,item,handler_no,remark) VALUES
('2026-09-10','收入',500.00,'新学期班费收缴（每人50元）','20250201','共10人'),
('2026-09-20','支出',85.00,'教师节鲜花与贺卡','20250207',NULL),
('2026-10-15','支出',120.00,'班级篮球赛饮用水与奖品','20250204','院系篮球赛'),
('2026-10-28','收入',30.00,'废纸回收义卖','20250207','生活委员组织'),
('2026-11-02','支出',66.00,'团建烧烤食材采购','20250203','期中放松活动'),
('2026-11-09','支出',40.00,'打印复习资料','20250205','高数/大英各一份'),
('2026-11-12','收入',200.00,'校级合唱比赛奖金','20250201','二等奖奖金');

-- 请假申请表
CREATE TABLE IF NOT EXISTS t_leave (
  id INT PRIMARY KEY AUTO_INCREMENT,
  student_no VARCHAR(20) NOT NULL COMMENT '请假人学号',
  start_date DATE NOT NULL COMMENT '开始日期',
  end_date DATE NOT NULL COMMENT '结束日期',
  reason VARCHAR(200) NOT NULL COMMENT '请假事由',
  status VARCHAR(10) NOT NULL DEFAULT '待审批' COMMENT '状态：待审批/已批准/已驳回',
  reply VARCHAR(200) DEFAULT NULL COMMENT '审批意见',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请记录';

INSERT INTO t_leave(student_no,start_date,end_date,reason,status,reply) VALUES
('20250206','2026-11-10','2026-11-11','回家参加姐姐婚礼','已批准','注意安全，按时返校'),
('20250208','2026-11-18','2026-11-19','参加省程序设计竞赛','待审批',NULL),
('20250202','2026-11-05','2026-11-06','感冒发烧需要休息','已批准','好好休息，补交作业即可');

-- 荣誉记录表
CREATE TABLE IF NOT EXISTS t_honor (
  id INT PRIMARY KEY AUTO_INCREMENT,
  student_no VARCHAR(20) NOT NULL COMMENT '获得者学号',
  type VARCHAR(20) NOT NULL DEFAULT '荣誉称号' COMMENT '类型：奖学金/竞赛获奖/荣誉称号/通报表扬',
  title VARCHAR(100) NOT NULL COMMENT '荣誉名称',
  level VARCHAR(10) NOT NULL DEFAULT '校级' COMMENT '级别：国家级/省级/校级/院级/班级',
  h_date DATE NOT NULL COMMENT '获得日期',
  description VARCHAR(200) DEFAULT NULL COMMENT '说明'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级荣誉记录';

INSERT INTO t_honor(student_no,type,title,level,h_date,description) VALUES
('20250201','奖学金','新生一等奖学金','校级','2026-10-20','综合测评专业第一'),
('20250208','竞赛获奖','蓝桥杯校内选拔赛一等奖','校级','2026-11-01','晋级省赛'),
('20250203','荣誉称号','优秀共青团员','院级','2026-05-04','五四表彰'),
('20250210','竞赛获奖','校运动会男子1500米第二名','校级','2026-10-26','破校运会纪录'),
('20250207','通报表扬','拾金不昧好青年','班级','2026-11-06','捡到校园卡主动上交');
