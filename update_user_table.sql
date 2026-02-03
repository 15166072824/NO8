-- 用户表添加注销相关字段
ALTER TABLE `yonghu` 
ADD COLUMN `is_deleted` int(11) NULL DEFAULT 0 COMMENT '注销状态（0-正常，1-已注销）' AFTER `shouji`,
ADD COLUMN `delete_time` datetime NULL DEFAULT NULL COMMENT '注销时间' AFTER `is_deleted`;

-- 创建索引以提高查询性能
CREATE INDEX `idx_is_deleted` ON `yonghu` (`is_deleted`);
CREATE INDEX `idx_delete_time` ON `yonghu` (`delete_time`);
