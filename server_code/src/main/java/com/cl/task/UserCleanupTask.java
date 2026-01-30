package com.cl.task;

import com.cl.service.YonghuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;

@Component
public class UserCleanupTask {

    @Autowired
    private YonghuService yonghuService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupExpiredUsers() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -7);
        Date sevenDaysAgo = calendar.getTime();
        yonghuService.deleteExpiredUsers(sevenDaysAgo);
        System.out.println("定时任务执行：清理注销超过7天的用户账号");
    }
}