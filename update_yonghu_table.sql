-- 更新yonghu表结构，添加注销状态和注销时间字段
ALTER TABLE `yonghu` ADD COLUMN `status` int(11) NULL DEFAULT 0 COMMENT '注销状态：0-正常，1-已注销';
ALTER TABLE `yonghu` ADD COLUMN `delete_time` timestamp(0) NULL COMMENT '注销时间';