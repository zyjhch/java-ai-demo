-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS mysql DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE mysql;

-- 创建export表
CREATE TABLE IF NOT EXISTS export (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    order_id VARCHAR(64) NOT NULL COMMENT '订单编号',
    amount_paid DECIMAL(10, 2) DEFAULT 0 COMMENT '买家实付金额',
    remark VARCHAR(255) DEFAULT '' COMMENT '商家备注',
    completion_time DATETIME DEFAULT NULL COMMENT '确认收货时间',
    INDEX idx_order_id (order_id),
    INDEX idx_remark (remark),
    INDEX idx_completion_time (completion_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单导出表';
