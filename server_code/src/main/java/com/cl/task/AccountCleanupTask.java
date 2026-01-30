package com.cl.task;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.YonghuEntity;
import com.cl.service.YonghuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 定时任务 - 清理过期注销账号
 */
@Component
public class AccountCleanupTask {

    @Autowired
    private YonghuService yonghuService;

    /**
     * 每天凌晨1点执行一次，清理超过7天的注销账号
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void cleanupExpiredAccounts() {
        // 查找所有已注销超过7天的用户
        EntityWrapper<YonghuEntity> ew = new EntityWrapper<>();
        ew.eq("status", 1); // 已注销状态
        ew.lt("delete_time", new Date(System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000)); // 注销时间超过7天
        
        List<YonghuEntity> expiredUsers = yonghuService.selectList(ew);
        
        if (expiredUsers != null && !expiredUsers.isEmpty()) {
            // 批量删除这些用户
            for (YonghuEntity user : expiredUsers) {
                yonghuService.deleteById(user.getId());
            }
            
            System.out.println("已清理 " + expiredUsers.size() + " 个超过7天的注销账号");
        }
    }
}