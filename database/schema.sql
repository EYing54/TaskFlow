-- =====================================================
-- TaskFlow 个人任务与时间管理系统 建库建表脚本
-- 部署初始化：仅创建缺失的数据库及数据表，不预置用户或任务
-- =====================================================
CREATE DATABASE IF NOT EXISTS taskflow DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE taskflow;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`    VARCHAR(50)  NOT NULL COMMENT '登录名（唯一）',
  `password`    VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
  `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 任务表
CREATE TABLE IF NOT EXISTS `task` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `user_id`     BIGINT       NOT NULL COMMENT '所属用户ID',
  `title`       VARCHAR(100) NOT NULL COMMENT '任务标题',
  `description` TEXT         COMMENT '任务描述',
  `priority`    TINYINT      NOT NULL DEFAULT 2 COMMENT '优先级 1高/2中/3低',
  `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态 0待办/1进行中/2已完成',
  `category`    VARCHAR(30)  DEFAULT '学习' COMMENT '分类标签',
  `due_date`    DATE         DEFAULT NULL COMMENT '截止日期',
  `source`      TINYINT      NOT NULL DEFAULT 1 COMMENT '来源 1手动/2AI拆解',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_status` (`user_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';
