-- 用户表添加注销相关字段
ALTER TABLE `yonghu` 
ADD COLUMN `isdeleted` int(11) NULL DEFAULT 0 COMMENT '注销状态（0-正常，1-已注销）' AFTER `shouji`,
ADD COLUMN `deletedtime` timestamp NULL DEFAULT NULL COMMENT '注销时间' AFTER `isdeleted`;

-- 创建索引提高查询效率
CREATE INDEX idx_isdeleted ON yonghu(isdeleted);
CREATE INDEX idx_deletedtime ON yonghu(deletedtime);
