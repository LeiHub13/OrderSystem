-- ============================================================
-- 门店点餐系统 数据库表结构
-- 说明:需先手动创建数据库
--   CREATE DATABASE order_system DEFAULT CHARACTER SET utf8mb4;
--   本脚本仅建表(CREATE TABLE IF NOT EXISTS,可重复执行)
-- ============================================================

-- 菜品分类
CREATE TABLE IF NOT EXISTS category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    name        VARCHAR(50)  NOT NULL COMMENT '分类名称',
    sort        INT          NOT NULL DEFAULT 0  COMMENT '排序,越小越靠前',
    status      TINYINT      NOT NULL DEFAULT 1  COMMENT '1=启用 0=禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_status_sort (status, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类';

-- 菜品
CREATE TABLE IF NOT EXISTS dish (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT       NOT NULL COMMENT '所属分类',
    name        VARCHAR(100) NOT NULL COMMENT '菜品名',
    price       DECIMAL(10,2) NOT NULL COMMENT '价格',
    image       VARCHAR(255)          COMMENT '图片URL',
    description VARCHAR(500)          COMMENT '描述',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1=上架 0=下架',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_category_status (category_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品';

-- 桌台
CREATE TABLE IF NOT EXISTS dining_table (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL COMMENT '桌号,如"大堂1号"',
    seats       INT          NOT NULL DEFAULT 4 COMMENT '座位数',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1=空闲 2=使用中 3=待清理',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='桌台';

-- 订单主表(表名 orders 避开 SQL 保留字 order)
CREATE TABLE IF NOT EXISTS orders (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no     VARCHAR(32)  NOT NULL UNIQUE COMMENT '业务订单号',
    table_id     BIGINT       NOT NULL COMMENT '桌台ID',
    table_name   VARCHAR(50)           COMMENT '桌号快照',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1待接单 2制作中 3已上菜 4已完成 5已取消',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    remark       VARCHAR(500)          COMMENT '备注',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- 订单明细(冗余菜品名+价格,保证历史订单不受改价影响)
CREATE TABLE IF NOT EXISTS order_item (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id    BIGINT        NOT NULL COMMENT '所属订单',
    dish_id     BIGINT        NOT NULL COMMENT '菜品ID',
    dish_name   VARCHAR(100)           COMMENT '菜品名快照',
    price       DECIMAL(10,2)          COMMENT '单价快照',
    quantity    INT           NOT NULL COMMENT '数量',
    subtotal    DECIMAL(10,2)          COMMENT '小计',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细';
