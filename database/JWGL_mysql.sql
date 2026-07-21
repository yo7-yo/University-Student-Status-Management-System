/*==============================================================*/
/* DBMS name:      MySQL 8.0                                    */
/* 基于JWGL_final.sql，转换为MySQL语法                          */
/*==============================================================*/

-- 创建数据库
CREATE DATABASE IF NOT EXISTS JWGL DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE JWGL;

-- 删除外键约束（如果存在）
SET FOREIGN_KEY_CHECKS = 0;

-- 删除已有表（按外键依赖顺序）
DROP TABLE IF EXISTS stu_mod;
DROP TABLE IF EXISTS pun_pri;
DROP TABLE IF EXISTS sc;
DROP TABLE IF EXISTS graduation;
DROP TABLE IF EXISTS Stu;
DROP TABLE IF EXISTS class;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS worker;
DROP TABLE IF EXISTS the_role;
DROP TABLE IF EXISTS Major;

SET FOREIGN_KEY_CHECKS = 1;

/*==============================================================*/
/* Table: Major                                                 */
/*==============================================================*/
CREATE TABLE Major (
   m_id                 CHAR(6)              NOT NULL,
   m_name               VARCHAR(50)          NULL,
   belongs              VARCHAR(50)          NULL,
   sch_year             INT                  NULL,
   PRIMARY KEY (m_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: class                                                 */
/*==============================================================*/
CREATE TABLE class (
   cl_id                CHAR(6)              NOT NULL,
   m_id                 CHAR(6)              NULL,
   cl_name              VARCHAR(30)          NULL,
   cl_num               CHAR(2)              NULL,
   PRIMARY KEY (cl_id),
   INDEX contain_FK (m_id ASC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: course                                                */
/*==============================================================*/
CREATE TABLE course (
   c_id                 CHAR(8)              NOT NULL,
   c_name               VARCHAR(20)          NULL,
   credit               DECIMAL(3,1)         NULL,
   c_type               VARCHAR(10)          NULL,
   PRIMARY KEY (c_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: the_role                                              */
/*==============================================================*/
CREATE TABLE the_role (
   r_id                 CHAR(4)              NOT NULL,
   r_name               VARCHAR(20)          NULL,
   r_indicate           VARCHAR(100)         NULL,
   PRIMARY KEY (r_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: worker                                                */
/*==============================================================*/
CREATE TABLE worker (
   w_id                 CHAR(5)              NOT NULL,
   r_id                 CHAR(4)              NULL,
   w_name               VARCHAR(30)          NULL,
   password             VARCHAR(100)         NULL,
   PRIMARY KEY (w_id),
   INDEX w_belong_r_FK (r_id ASC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: graduation                                            */
/*==============================================================*/
CREATE TABLE graduation (
   grad_id              CHAR(9)              NOT NULL,
   s_id                 CHAR(8)              NULL,
   w_id                 CHAR(5)              NULL,
   grad_date            DATETIME             NULL,
   conclusion           VARCHAR(10)          NULL,
   diploma_no           CHAR(18)             NULL,
   thesis_status        VARCHAR(10)          NULL,
   check_status         VARCHAR(10)          NULL,
   PRIMARY KEY (grad_id),
   INDEX have2_FK (s_id ASC),
   INDEX look_FK (w_id ASC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: Stu                                                   */
/*==============================================================*/
CREATE TABLE Stu (
   s_id                 CHAR(8)              NOT NULL,
   m_id                 CHAR(6)              NULL,
   cl_id                CHAR(6)              NULL,
   grad_id              CHAR(9)              NULL DEFAULT NULL,
   s_name               VARCHAR(30)          NOT NULL,
   addrress             VARCHAR(50)          NULL,
   pnum                 CHAR(11)             NULL,
   s_sex                CHAR(2)              NOT NULL,
   born_time            DATETIME             NULL,
   time                 DATETIME             NOT NULL,
   state                VARCHAR(20)          NULL,
   card_id              CHAR(18)             NULL,
   dorm_id              CHAR(6)              NULL,
   face                 VARCHAR(10)          NULL,
   password             VARCHAR(100)         NULL DEFAULT 'x123456',
   PRIMARY KEY (s_id),
   INDEX have_FK (grad_id ASC),
   INDEX bblong_FK (m_id ASC),
   INDEX in_FK (cl_id ASC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: pun_pri                                               */
/*==============================================================*/
CREATE TABLE pun_pri (
   p_id                 CHAR(9)              NOT NULL,
   s_id                 CHAR(8)              NULL,
   w_id                 CHAR(5)              NULL,
   p_name               VARCHAR(30)          NULL,
   `plan`               VARCHAR(100)         NULL,
   happen_day           DATETIME             NULL,
   p_type               VARCHAR(10)          NULL,
   p_grade              VARCHAR(10)          NULL,
   duration             VARCHAR(20)          NULL,
   PRIMARY KEY (p_id),
   INDEX acquire_FK (s_id ASC),
   INDEX record_p_FK (w_id ASC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: sc                                                    */
/*==============================================================*/
CREATE TABLE sc (
   s_id                 CHAR(8)              NOT NULL,
   c_id                 CHAR(8)              NOT NULL,
   score                DECIMAL(4,1)         NULL,
   year                 VARCHAR(9)           NULL,
   term                 CHAR(1)              NULL,
   PRIMARY KEY (s_id, c_id),
   INDEX sc_FK (s_id ASC),
   INDEX sc2_FK (c_id ASC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: stu_mod - 学籍异动表（新增proof_image字段）             */
/*==============================================================*/
CREATE TABLE stu_mod (
   change_id            CHAR(12)             NOT NULL,
   s_id                 CHAR(8)              NULL,
   w_id                 CHAR(5)              NULL,
   c_time               DATETIME             NULL,
   c_content            VARCHAR(50)          NULL,
   `old`                VARCHAR(50)          NULL,
   `new`                VARCHAR(50)          NULL,
   check_day            DATETIME             NULL,
   check_ststus         VARCHAR(10)          NULL,
   opinion              VARCHAR(100)         NULL,
   proof_image          VARCHAR(200)         NULL,  -- 新增：证明材料图片路径
   PRIMARY KEY (change_id),
   INDEX apply_FK (s_id ASC),
   INDEX check_up_FK (w_id ASC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*==============================================================*/
/* 外键约束                                                      */
/*==============================================================*/

ALTER TABLE Stu
   ADD CONSTRAINT FK_STU_BBLONG_MAJOR FOREIGN KEY (m_id)
      REFERENCES Major (m_id);

ALTER TABLE Stu
   ADD CONSTRAINT FK_STU_HAVE_GRADUATI FOREIGN KEY (grad_id)
      REFERENCES graduation (grad_id);

ALTER TABLE Stu
   ADD CONSTRAINT FK_STU_IN_CLASS FOREIGN KEY (cl_id)
      REFERENCES class (cl_id);

ALTER TABLE class
   ADD CONSTRAINT FK_CLASS_CONTAIN_MAJOR FOREIGN KEY (m_id)
      REFERENCES Major (m_id);

ALTER TABLE graduation
   ADD CONSTRAINT FK_GRADUATI_HAVE2_STU FOREIGN KEY (s_id)
      REFERENCES Stu (s_id);

ALTER TABLE graduation
   ADD CONSTRAINT FK_GRADUATI_LOOK_WORKER FOREIGN KEY (w_id)
      REFERENCES worker (w_id);

ALTER TABLE pun_pri
   ADD CONSTRAINT FK_PUN_PRI_ACQUIRE_STU FOREIGN KEY (s_id)
      REFERENCES Stu (s_id);

ALTER TABLE pun_pri
   ADD CONSTRAINT FK_PUN_PRI_RECORD_P_WORKER FOREIGN KEY (w_id)
      REFERENCES worker (w_id);

ALTER TABLE sc
   ADD CONSTRAINT FK_SC_SC_STU FOREIGN KEY (s_id)
      REFERENCES Stu (s_id);

ALTER TABLE sc
   ADD CONSTRAINT FK_SC_SC2_COURSE FOREIGN KEY (c_id)
      REFERENCES course (c_id);

ALTER TABLE stu_mod
   ADD CONSTRAINT FK_STU_MOD_APPLY_STU FOREIGN KEY (s_id)
      REFERENCES Stu (s_id);

ALTER TABLE stu_mod
   ADD CONSTRAINT FK_STU_MOD_CHECK_UP_WORKER FOREIGN KEY (w_id)
      REFERENCES worker (w_id);

ALTER TABLE worker
   ADD CONSTRAINT FK_WORKER_W_BELONG__THE_ROLE FOREIGN KEY (r_id)
      REFERENCES the_role (r_id);

/*==============================================================*/
/* 初始数据                                                      */
/*==============================================================*/

-- 角色 (3条)
INSERT INTO the_role (r_id, r_name, r_indicate) VALUES ('R001', '管理员', '系统管理员，拥有全部权限');
INSERT INTO the_role (r_id, r_name, r_indicate) VALUES ('R002', '教务人员', '教务管理人员，负责学生信息、学籍异动、奖惩管理');
INSERT INTO the_role (r_id, r_name, r_indicate) VALUES ('R003', '学生', '学生用户，查看个人信息和提交异动申请');

-- 专业 (20条)
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M001', '计算机科学与技术', '信息工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M002', '软件工程', '信息工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M003', '信息安全', '信息工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M004', '数据科学与大数据技术', '信息工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M005', '人工智能', '信息工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M006', '电子信息工程', '信息工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M007', '通信工程', '信息工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M008', '物联网工程', '信息工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M009', '机械工程', '机械工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M010', '电气工程及其自动化', '电气工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M011', '自动化', '电气工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M012', '土木工程', '土木工程学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M013', '建筑学', '建筑学院', 5);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M014', '工商管理', '商学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M015', '会计学', '商学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M016', '金融学', '商学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M017', '英语', '外国语学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M018', '法学', '法学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M019', '数学与应用数学', '理学院', 4);
INSERT INTO Major (m_id, m_name, belongs, sch_year) VALUES ('M020', '物理学', '理学院', 4);

-- 班级 (20条)
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C001', 'M001', '计科2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C002', 'M001', '计科2202班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C003', 'M002', '软件2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C004', 'M002', '软件2202班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C005', 'M003', '信安2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C006', 'M004', '大数据2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C007', 'M005', '人工智能2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C008', 'M006', '电信2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C009', 'M007', '通信2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C010', 'M008', '物联网2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C011', 'M009', '机械2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C012', 'M010', '电气2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C013', 'M011', '自动化2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C014', 'M012', '土木2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C015', 'M013', '建筑2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C016', 'M014', '工商2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C017', 'M015', '会计2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C018', 'M016', '金融2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C019', 'M017', '英语2201班', '30');
INSERT INTO class (cl_id, m_id, cl_name, cl_num) VALUES ('C020', 'M018', '法学2201班', '30');

-- 课程 (20条)
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('CS101', '计算机导论', 2.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('CS102', 'C语言程序设计', 3.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('CS201', '数据结构', 4.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('CS202', '计算机组成原理', 4.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('CS301', '操作系统', 4.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('CS302', '计算机网络', 3.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('CS401', '软件工程', 3.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('CS402', '数据库原理', 3.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('GE101', '大学英语', 4.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('GE102', '高等数学', 5.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('GE103', '线性代数', 3.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('GE104', '概率论与数理统计', 3.0, '必修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('EL101', 'Python程序设计', 2.0, '选修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('EL102', 'Java程序设计', 3.0, '选修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('EL103', 'Web前端开发', 2.0, '选修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('EL104', '人工智能导论', 2.0, '选修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('EL105', '机器学习', 3.0, '选修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('EL106', '大数据技术', 2.0, '选修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('EL107', '网络安全', 2.0, '选修');
INSERT INTO course (c_id, c_name, credit, c_type) VALUES ('GE105', '大学物理', 4.0, '必修');

-- 工作人员 (4条，密码：123456)
INSERT INTO worker (w_id, r_id, w_name, password) VALUES ('A001', 'R001', '系统管理员', 'x123456');
INSERT INTO worker (w_id, r_id, w_name, password) VALUES ('W002', 'R002', '张教务', 'x123456');
INSERT INTO worker (w_id, r_id, w_name, password) VALUES ('W003', 'R002', '王教务', 'x123456');
INSERT INTO worker (w_id, r_id, w_name, password) VALUES ('W004', 'R002', '刘教务', 'x123456');

-- 学生 (20条)
-- 2022级学生 (S001-S005，与S016-S020同级)
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S001', 'M002', 'C003', NULL, '李同学', '北京市海淀区', '13800138001', '男', '2004-01-15', '2022-09-01', '在籍', '110108200401150011', 'D001', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S002', 'M005', 'C007', NULL, '赵同学', '上海市浦东新区', '13800138002', '女', '2004-03-20', '2022-09-01', '在籍', '310115200403200022', 'D002', '群众');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S003', 'M002', 'C003', NULL, '陈同学', '广州市天河区', '13800138003', '男', '2003-05-10', '2022-09-01', '休学', '440106200305100033', 'D001', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S004', 'M002', 'C003', NULL, '杨同学', '深圳市南山区', '13800138004', '女', '2004-07-25', '2022-09-01', '休学', '440305200407250044', 'D002', '群众');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S005', 'M003', 'C005', NULL, '黄同学', '杭州市西湖区', '13800138005', '男', '2003-09-08', '2022-09-01', '在籍', '330106200309080055', 'D003', '党员');

-- 2024级学生 (S006-S010)
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S006', 'M005', 'C007', NULL, '周同学', '成都市武侯区', '13800138006', '女', '2005-11-12', '2024-09-01', '在籍', '510107200511120066', 'D004', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S007', 'M002', 'C004', NULL, '吴同学', '南京市鼓楼区', '13800138007', '男', '2005-02-28', '2024-09-01', '在籍', '320106200502280077', 'D003', '党员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S008', 'M006', 'C008', NULL, '徐同学', '武汉市江岸区', '13800138008', '女', '2004-04-05', '2024-09-01', '休学', '420102200404050088', 'D004', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S009', 'M006', 'C008', NULL, '孙同学', '西安市雁塔区', '13800138009', '男', '2005-06-18', '2024-09-01', '在籍', '610113200506180099', 'D005', '群众');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S010', 'M008', 'C010', NULL, '马同学', '重庆市渝中区', '13800138010', '女', '2004-08-22', '2024-09-01', '退学', '500103200408220100', 'D006', '党员');

-- 2023级学生 (S011-S015)
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S011', 'M009', 'C011', NULL, '朱同学', '天津市和平区', '13800138011', '男', '2004-10-30', '2023-09-01', '在籍', '120101200410300111', 'D005', '群众');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S012', 'M013', 'C015', NULL, '胡同学', '长沙市岳麓区', '13800138012', '女', '2003-12-15', '2023-09-01', '在籍', '430104200312150122', 'D006', '党员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S013', 'M011', 'C013', NULL, '林同学', '郑州市金水区', '13800138013', '男', '2004-01-08', '2023-09-01', '退学', '410105200401080133', 'D007', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S014', 'M018', 'C020', NULL, '郭同学', '济南市历下区', '13800138014', '女', '2003-03-20', '2023-09-01', '休学', '370102200303200144', 'D008', '群众');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S015', 'M013', 'C015', NULL, '何同学', '大连市中山区', '13800138015', '男', '2004-05-25', '2023-09-01', '休学', '210202200405250155', 'D007', '共青团员');

-- 2022级学生 (S016-S020)
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S016', 'M014', 'C016', NULL, '高同学', '青岛市市南区', '13800138016', '女', '2003-07-10', '2022-09-01', '毕业', '370202200307100166', 'D008', '群众');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S017', 'M015', 'C017', NULL, '杨十九', '厦门市思明区', '13800138017', '男', '2004-09-12', '2022-09-01', '毕业', '350203200409120177', 'D009', '党员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S018', 'M016', 'C018', NULL, '朱二十', '昆明市五华区', '13800138018', '女', '2003-11-28', '2022-09-01', '在籍', '530102200311280188', 'D010', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S019', 'M018', 'C020', NULL, '秦二十一', '贵阳市云岩区', '13800138019', '男', '2004-02-14', '2022-09-01', '在籍', '520103200402140199', 'D009', '党员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S020', 'M017', 'C019', NULL, '尤二十二', '兰州市城关区', '13800138020', '女', '2003-04-30', '2022-09-01', '退学', '620102200304300200', 'D010', '共青团员');

-- 新增学生 (S021-S040，覆盖各种测试场景)
-- 2022级新增 (S021-S030)：含毕业、休学、退学、在籍等状态
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S021', 'M019', 'C011', NULL, '钱同学', '北京市朝阳区', '13800138021', '男', '2003-06-15', '2022-09-01', '在籍', '110105200306150021', 'D011', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S022', 'M020', 'C012', NULL, '孙同学', '天津市河西区', '13800138022', '女', '2003-08-20', '2022-09-01', '在籍', '120103200308200022', 'D012', '群众');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S023', 'M001', 'C001', NULL, '周同学', '上海市徐汇区', '13800138023', '男', '2003-02-10', '2022-09-01', '毕业', '310104200302100023', 'D011', '党员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S024', 'M009', 'C011', NULL, '吴同学', '广州市越秀区', '13800138024', '女', '2003-11-05', '2022-09-01', '毕业', '440104200311050024', 'D012', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S025', 'M003', 'C005', NULL, '郑同学', '深圳市福田区', '13800138025', '男', '2004-01-20', '2022-09-01', '退学', '440304200401200025', 'D013', '群众');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S026', 'M005', 'C007', NULL, '王同学', '杭州市上城区', '13800138026', '女', '2003-04-18', '2022-09-01', '休学', '330102200304180026', 'D013', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S027', 'M011', 'C013', NULL, '冯同学', '南京市玄武区', '13800138027', '男', '2004-09-30', '2022-09-01', '在籍', '320102200409300027', 'D014', '党员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S028', 'M010', 'C012', NULL, '陈同学', '武汉市武昌区', '13800138028', '女', '2003-12-08', '2022-09-01', '在籍', '420106200312080028', 'D014', '群众');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S029', 'M017', 'C019', NULL, '褚同学', '成都市锦江区', '13800138029', '男', '2004-03-25', '2022-09-01', '在籍', '510104200403250029', 'D015', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S030', 'M018', 'C020', NULL, '卫同学', '西安市碑林区', '13800138030', '女', '2003-07-12', '2022-09-01', '毕业', '610103200307120030', 'D015', '党员');

-- 2023级新增 (S031-S035)：含休学、退学、在籍等状态
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S031', 'M001', 'C002', NULL, '蒋同学', '重庆市渝北区', '13800138031', '男', '2004-05-08', '2023-09-01', '休学', '500112200405080031', 'D016', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S032', 'M006', 'C008', NULL, '沈同学', '长沙市天心区', '13800138032', '女', '2004-10-15', '2023-09-01', '退学', '430103200410150032', 'D016', '群众');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S033', 'M008', 'C010', NULL, '韩同学', '郑州市中原区', '13800138033', '男', '2004-02-28', '2023-09-01', '在籍', '410102200402280033', 'D017', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S034', 'M014', 'C016', NULL, '杨同学', '济南市槐荫区', '13800138034', '女', '2004-08-10', '2023-09-01', '在籍', '370104200408100034', 'D017', '党员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S035', 'M016', 'C018', NULL, '秦同学', '昆明市盘龙区', '13800138035', '男', '2003-11-22', '2023-09-01', '在籍', '530103200311220035', 'D018', '群众');

-- 2024级新增 (S036-S040)：含退学、在籍等状态
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S036', 'M019', 'C011', NULL, '尤同学', '贵阳市南明区', '13800138036', '女', '2005-03-18', '2024-09-01', '在籍', '520102200503180036', 'D018', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S037', 'M020', 'C012', NULL, '许同学', '兰州市七里河区', '13800138037', '男', '2005-06-25', '2024-09-01', '在籍', '620103200506250037', 'D019', '党员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S038', 'M009', 'C011', NULL, '何同学', '厦门市湖里区', '13800138038', '女', '2005-09-12', '2024-09-01', '在籍', '350206200509120038', 'D019', '共青团员');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S039', 'M010', 'C012', NULL, '吕同学', '青岛市市北区', '13800138039', '男', '2005-12-01', '2024-09-01', '在籍', '370203200512010039', 'D020', '群众');
INSERT INTO Stu (s_id, m_id, cl_id, grad_id, s_name, addrress, pnum, s_sex, born_time, time, state, card_id, dorm_id, face) VALUES ('S040', 'M012', 'C014', NULL, '施同学', '大连市沙河口区', '13800138040', '女', '2006-01-20', '2024-09-01', '退学', '210204200601200040', 'D020', '共青团员');

-- 毕业信息 (含已毕业、待审核、论文未通过等不同状态)
-- 已毕业：论文已通过 + 其他审核已通过 = 毕业成功，有毕业证编号
INSERT INTO graduation (grad_id, s_id, w_id, grad_date, conclusion, diploma_no, thesis_status, check_status) VALUES ('G001', 'S016', 'W002', '2026-06-30', '毕业', 'DIP20260001000001', '已通过', '已通过');
INSERT INTO graduation (grad_id, s_id, w_id, grad_date, conclusion, diploma_no, thesis_status, check_status) VALUES ('G002', 'S017', 'W003', '2026-06-30', '毕业', 'DIP20260001000002', '已通过', '已通过');
INSERT INTO graduation (grad_id, s_id, w_id, grad_date, conclusion, diploma_no, thesis_status, check_status) VALUES ('G003', 'S023', 'W002', '2026-06-30', '毕业', 'DIP20260001000003', '已通过', '已通过');
INSERT INTO graduation (grad_id, s_id, w_id, grad_date, conclusion, diploma_no, thesis_status, check_status) VALUES ('G004', 'S024', 'W003', '2026-06-30', '毕业', 'DIP20260001000004', '已通过', '已通过');
INSERT INTO graduation (grad_id, s_id, w_id, grad_date, conclusion, diploma_no, thesis_status, check_status) VALUES ('G005', 'S030', 'W004', '2026-06-30', '毕业', 'DIP20260001000005', '已通过', '已通过');

-- 待审核毕业记录（论文未通过或审核中，无毕业证编号）
INSERT INTO graduation (grad_id, s_id, w_id, grad_date, conclusion, diploma_no, thesis_status, check_status) VALUES ('G006', 'S021', 'W002', NULL, NULL, NULL, '已通过', '待审核');
INSERT INTO graduation (grad_id, s_id, w_id, grad_date, conclusion, diploma_no, thesis_status, check_status) VALUES ('G007', 'S022', 'W003', NULL, NULL, NULL, '已通过', '已驳回');

-- S018、S019、S020 仍在审核中，暂无毕业记录
-- S025已退学、S026休学中，不进入毕业程序

-- 选课/成绩 (20条)
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S001', 'CS101', 85.5, '2022-2023', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S001', 'CS102', 90.0, '2022-2023', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S001', 'GE101', 78.0, '2022-2023', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S002', 'CS101', 92.0, '2022-2023', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S002', 'CS102', 88.5, '2022-2023', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S002', 'GE102', 76.0, '2022-2023', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S003', 'CS201', 95.0, '2023-2024', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S003', 'CS202', 82.0, '2023-2024', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S004', 'CS201', 87.5, '2023-2024', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S004', 'GE103', 91.0, '2023-2024', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S005', 'CS301', 79.0, '2024-2025', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S005', 'CS302', 84.0, '2024-2025', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S006', 'EL101', 93.0, '2024-2025', '2');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S007', 'EL102', 86.5, '2024-2025', '2');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S008', 'EL103', 88.0, '2024-2025', '2');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S009', 'EL104', 75.0, '2024-2025', '2');
-- S010原2025-2026成绩已删除（退学后不应有成绩），替换为退学前的2024-2025学年成绩
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S010', 'EL105', 80.0, '2024-2025', '2');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S011', 'EL106', 72.0, '2025-2026', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S012', 'GE104', 94.0, '2025-2026', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S013', 'GE105', 81.0, '2025-2026', '1');

-- 新增成绩记录 (含空成绩、不及格等场景)
-- S021(2022级): 有成绩，含不及格
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S021', 'GE102', 55.0, '2022-2023', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S021', 'GE103', 62.0, '2023-2024', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S021', 'GE104', 71.0, '2024-2025', '1');
-- S022(2022级): 有成绩，高分
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S022', 'GE105', 96.0, '2022-2023', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S022', 'GE102', 88.0, '2023-2024', '1');
-- S023(2022级毕业): 成绩优秀
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S023', 'CS101', 95.0, '2022-2023', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S023', 'CS201', 92.0, '2023-2024', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S023', 'CS301', 89.0, '2024-2025', '1');
-- S024(2022级毕业): 成绩一般
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S024', 'GE101', 72.0, '2022-2023', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S024', 'GE102', 68.0, '2023-2024', '1');
-- S025(2022级退学): 有部分成绩
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S025', 'CS101', 45.0, '2022-2023', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S025', 'GE102', NULL, '2022-2023', '1');
-- S026(2022级休学): 有成绩
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S026', 'EL101', 85.0, '2022-2023', '2');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S026', 'EL102', 78.0, '2023-2024', '1');
-- S027(2022级): 成绩良好
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S027', 'CS201', 82.0, '2023-2024', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S027', 'CS301', 76.0, '2024-2025', '1');
-- S031(2023级休学): 有成绩
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S031', 'CS101', 88.0, '2023-2024', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S031', 'CS102', 79.0, '2023-2024', '2');
-- S033(2023级): 有成绩
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S033', 'CS201', 91.0, '2024-2025', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S033', 'GE103', 84.0, '2024-2025', '2');
-- S036(2024级): 有成绩
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S036', 'GE102', 77.0, '2024-2025', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S036', 'GE103', 83.0, '2024-2025', '2');
-- S037(2024级): 有成绩
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S037', 'GE101', 90.0, '2024-2025', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S037', 'GE102', 85.0, '2024-2025', '2');
-- S040(2024级退学): 有部分成绩
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S040', 'GE101', 60.0, '2024-2025', '1');
INSERT INTO sc (s_id, c_id, score, year, term) VALUES ('S040', 'GE102', NULL, '2024-2025', '1');

-- 奖惩记录 (20条)
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P001', 'S001', 'W002', '优秀学生奖学金', '一等奖学金', '2023-10-15', '奖励', '校级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P002', 'S002', 'W002', '优秀学生奖学金', '二等奖学金', '2023-10-15', '奖励', '校级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P003', 'S003', 'W003', '三好学生', '荣誉证书', '2024-05-04', '奖励', '校级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P004', 'S004', 'W003', '优秀班干部', '荣誉证书', '2024-05-04', '奖励', '院级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P005', 'S005', 'W004', '学科竞赛一等奖', '奖金1000元', '2024-11-20', '奖励', '省级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P006', 'S006', 'W004', '科技创新奖', '奖金500元', '2025-03-15', '奖励', '校级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P007', 'S007', 'W002', '社会实践优秀个人', '荣誉证书', '2025-07-01', '奖励', '校级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P008', 'S008', 'W003', '优秀志愿者', '荣誉证书', '2025-12-05', '奖励', '校级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P009', 'S001', 'W002', '国家奖学金', '奖金8000元', '2024-10-15', '奖励', '国家级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P010', 'S003', 'W003', '国家励志奖学金', '奖金5000元', '2024-10-15', '奖励', '国家级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P011', 'S014', 'W004', '迟到警告', '口头警告', '2023-11-10', '惩罚', '院级', '1个月');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P012', 'S015', 'W002', '旷课警告', '书面警告', '2024-03-20', '惩罚', '院级', '3个月');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P013', 'S016', 'W003', '考试违纪', '记过处分', '2024-06-15', '惩罚', '校级', '6个月');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P014', 'S017', 'W004', '宿舍违纪', '口头警告', '2025-01-10', '惩罚', '院级', '1个月');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P015', 'S018', 'W002', '图书馆违纪', '书面警告', '2025-04-22', '惩罚', '校级', '3个月');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P016', 'S009', 'W003', '优秀论文奖', '奖金300元', '2025-06-01', '奖励', '院级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P017', 'S010', 'W004', '体育竞赛奖', '荣誉证书', '2025-09-10', '奖励', '校级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P018', 'S011', 'W002', '文艺演出奖', '荣誉证书', '2025-12-25', '奖励', '校级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P019', 'S012', 'W003', '优秀实习生', '荣誉证书', '2026-03-01', '奖励', '院级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P020', 'S019', 'W004', '早操违纪', '口头警告', '2025-05-15', '惩罚', '院级', '1个月');

-- 新增奖惩记录 (含各类场景)
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P021', 'S021', 'W002', '国家奖学金', '奖金8000元', '2024-10-15', '奖励', '国家级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P022', 'S023', 'W003', '省级竞赛一等奖', '奖金2000元', '2024-11-20', '奖励', '省级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P023', 'S024', 'W004', '旷课处分', '记过处分', '2024-05-10', '惩罚', '校级', '6个月');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P024', 'S026', 'W002', '志愿服务奖', '荣誉证书', '2025-03-05', '奖励', '校级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P025', 'S028', 'W003', '考试作弊', '留校察看', '2025-01-10', '惩罚', '校级', '1年');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P026', 'S029', 'W004', '优秀辩手', '奖金500元', '2025-06-15', '奖励', '院级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P027', 'S031', 'W002', '优秀学生奖学金', '二等奖学金', '2024-10-15', '奖励', '校级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P028', 'S033', 'W003', '科技创新奖', '奖金300元', '2025-05-20', '奖励', '校级', '无');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P029', 'S034', 'W004', '宿舍违纪', '口头警告', '2025-12-01', '惩罚', '院级', '1个月');
INSERT INTO pun_pri (p_id, s_id, w_id, p_name, `plan`, happen_day, p_type, p_grade, duration) VALUES ('P030', 'S036', 'W002', '军训优秀个人', '荣誉证书', '2024-10-01', '奖励', '校级', '无');

-- 学籍异动 (只保留休学、复学、转专业、退学四种类型，分布在不同月份)
-- 2024年数据
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG001', 'S006', 'W003', '2024-02-15', '转专业', '数据科学与大数据技术', '人工智能', '2024-02-20', '已通过', '兴趣方向调整', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG002', 'S003', 'W003', '2024-03-10', '休学', '在籍', '休学', '2024-03-15', '已通过', '因病休学一年', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG003', 'S007', 'W002', '2024-05-20', '转专业', '人工智能', '软件工程', '2024-05-25', '已通过', '成绩优秀同意转专业', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG004', 'S010', 'W003', '2025-07-01', '退学', '在籍', '退学', '2025-07-05', '已通过', '个人原因申请退学', '/uploads/proof/default.jpg');
-- CHG005已删除：S005复学记录无前置休学记录，逻辑不通
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG006', 'S009', 'W003', '2024-10-15', '转专业', '通信工程', '电子信息工程', '2024-10-20', '已通过', '跨学院转专业', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG007', 'S008', 'W003', '2024-12-01', '休学', '在籍', '休学', '2024-12-05', '已通过', '家庭原因休学', '/uploads/proof/default.jpg');

-- 2025年数据
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG008', 'S001', 'W002', '2025-01-10', '转专业', '计算机科学与技术', '软件工程', '2025-01-15', '已通过', '兴趣方向调整', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG009', 'S011', 'W004', '2025-02-20', '转专业', '机械工程', '电气工程及其自动化', '2025-02-25', '已通过', '成绩优秀同意转专业', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG010', 'S015', 'W003', '2025-03-15', '休学', '在籍', '休学', '2025-03-20', '已通过', '家庭原因休学', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG011', 'S012', 'W004', '2025-04-01', '转专业', '电气工程及其自动化', '建筑学', '2025-04-05', '已通过', '跨学院转专业', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG012', 'S013', 'W002', '2025-05-10', '退学', '在籍', '退学', '2025-05-15', '已通过', '个人原因申请退学', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG013', 'S002', 'W002', '2025-06-20', '转专业', '计算机科学与技术', '人工智能', '2025-06-25', '已通过', '兴趣方向调整', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG014', 'S004', 'W003', '2025-07-05', '休学', '在籍', '休学', '2025-07-10', '已通过', '因病休学', '/uploads/proof/default.jpg');
-- CHG015已删除：S017已毕业，复学记录无意义
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG016', 'S014', 'W002', '2025-09-01', '转专业', '土木工程', '法学', '2025-09-05', '已通过', '跨学院转专业', '/uploads/proof/default.jpg');
-- S016已毕业，无退学记录
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG018', 'S018', 'W004', '2025-11-10', '休学', '在籍', '休学', '2025-11-15', '已通过', '家庭原因休学', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG019', 'S020', 'W002', '2025-12-01', '转专业', '法学', '英语', '2025-12-05', '已通过', '兴趣方向调整', '/uploads/proof/default.jpg');

-- 2026年数据（所有异动已审核通过，为毕业程序做准备）
-- CHG020已删除：S001复学记录无前置休学记录，逻辑不通
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG021', 'S019', 'W002', '2026-02-10', '转专业', '英语', '法学', '2026-02-15', '已通过', '申请转专业', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG022', 'S014', 'W003', '2026-03-05', '休学', '在籍', '休学', '2026-03-10', '已通过', '申请休学', '/uploads/proof/default.jpg');
-- S017已毕业，无复学记录
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG024', 'S020', 'W002', '2026-05-10', '退学', '在籍', '退学', '2026-05-15', '已通过', '个人原因申请退学', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG025', 'S011', 'W004', '2026-06-01', '转专业', '电气工程及其自动化', '机械工程', '2026-06-05', '已通过', '申请转专业', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG026', 'S018', 'W004', '2026-01-10', '复学', '休学', '在籍', '2026-01-15', '已通过', '康复复学', '/uploads/proof/default.jpg');

-- 新增学籍异动记录（含未审核、已驳回等测试场景）
-- 未审核的异动申请 (check_ststus = '待审核')
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG027', 'S027', NULL, '2026-06-20', '转专业', '自动化', '计算机科学与技术', NULL, '待审核', '对计算机方向有浓厚兴趣，自学了多门编程课程', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG028', 'S029', NULL, '2026-06-22', '休学', '在籍', '休学', NULL, '待审核', '因家庭经济困难，需要休学打工赚取学费', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG029', 'S034', NULL, '2026-06-25', '转专业', '工商管理', '会计学', NULL, '待审核', '希望转学会计学，未来从事财务相关工作', '/uploads/proof/default.jpg');

-- 已驳回的异动申请 (check_ststus = '已驳回')
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG030', 'S028', 'W002', '2026-05-10', '转专业', '电气工程及其自动化', '计算机科学与技术', '2026-05-15', '已驳回', '不符合转专业条件', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG031', 'S035', 'W003', '2026-04-20', '休学', '在籍', '休学', '2026-04-25', '已驳回', '材料不充分', '/uploads/proof/default.jpg');

-- 已通过的异动（新学生）
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG032', 'S025', 'W002', '2024-06-15', '退学', '在籍', '退学', '2024-06-20', '已通过', '个人原因申请退学', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG033', 'S026', 'W003', '2025-09-01', '休学', '在籍', '休学', '2025-09-05', '已通过', '因病休学', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG034', 'S031', 'W004', '2025-10-15', '休学', '在籍', '休学', '2025-10-20', '已通过', '家庭原因休学', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG035', 'S032', 'W002', '2025-11-01', '退学', '在籍', '退学', '2025-11-05', '已通过', '个人原因申请退学', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG036', 'S033', 'W003', '2024-11-20', '转专业', '电气工程及其自动化', '物联网工程', '2024-11-25', '已通过', '兴趣方向调整', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG037', 'S038', 'W004', '2025-03-10', '转专业', '土木工程', '机械工程', '2025-03-15', '已通过', '跨学院转专业', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG038', 'S040', 'W002', '2026-04-01', '退学', '在籍', '退学', '2026-04-05', '已通过', '个人原因申请退学', '/uploads/proof/default.jpg');
INSERT INTO stu_mod (change_id, s_id, w_id, c_time, c_content, `old`, `new`, check_day, check_ststus, opinion, proof_image) VALUES ('CHG039', 'S039', NULL, '2026-06-28', '转专业', '电气工程及其自动化', '自动化', NULL, '待审核', '对自动控制方向更感兴趣，希望深入学习PLC编程', '/uploads/proof/default.jpg');
