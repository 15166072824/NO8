-- 用户表添加注销相关字段
-- delete_status: 0-正常, 1-已注销(待删除)
-- delete_time: 注销时间
-- verification_code: 验证码
-- code_expire_time: 验证码过期时间

ALTER TABLE `yonghu` ADD COLUMN `delete_status` INT(11) DEFAULT 0 COMMENT '注销状态(0-正常,1-已注销)';
ALTER TABLE `yonghu` ADD COLUMN `delete_time` DATETIME NULL COMMENT '注销时间';
ALTER TABLE `yonghu` ADD COLUMN `verification_code` VARCHAR(10) NULL COMMENT '验证码';
ALTER TABLE `yonghu` ADD COLUMN `code_expire_time` DATETIME NULL COMMENT '验证码过期时间';
