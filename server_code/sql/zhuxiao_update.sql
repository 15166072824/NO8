-- 为yonghu表添加注销状态字段和注销时间字段
ALTER TABLE `yonghu` 
ADD COLUMN `zhuxiao_status` int(11) DEFAULT NULL COMMENT '注销状态 0-正常 1-注销中',
ADD COLUMN `zhuxiao_time` datetime DEFAULT NULL COMMENT '注销时间';

-- 创建验证码存储表
DROP TABLE IF EXISTS `yonghu_code`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `yonghu_code` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `code` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '验证码',
  `type` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '验证码类型(zhaohui-账号找回)',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `expiretime` datetime DEFAULT NULL COMMENT '过期时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='验证码表';
/*!40101 SET character_set_client = @saved_cs_client */;
