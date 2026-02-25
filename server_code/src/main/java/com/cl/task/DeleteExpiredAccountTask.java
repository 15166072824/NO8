package com.cl.task;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.YonghuEntity;
import com.cl.service.YonghuService;

@Component
public class DeleteExpiredAccountTask {

    @Autowired
    private YonghuService yonghuService;

    @Scheduled(cron = "0 0 0 * * ?")
    public void deleteExpiredAccounts() {
        System.out.println("========== 开始执行定时任务：删除过期注销账号 ==========");
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -7);
        Date sevenDaysAgo = cal.getTime();
        
        EntityWrapper<YonghuEntity> wrapper = new EntityWrapper<YonghuEntity>();
        wrapper.eq("delete_status", 1);
        wrapper.lt("delete_time", sevenDaysAgo);
        
        List<YonghuEntity> expiredAccounts = yonghuService.selectList(wrapper);
        
        if(expiredAccounts != null && !expiredAccounts.isEmpty()) {
            for(YonghuEntity user : expiredAccounts) {
                yonghuService.deleteById(user.getId());
                System.out.println("已删除过期注销账号: " + user.getZhanghao() + ", 注销时间: " + user.getDeleteTime());
            }
            System.out.println("本次共删除 " + expiredAccounts.size() + " 个过期注销账号");
        } else {
            System.out.println("没有需要删除的过期注销账号");
        }
        System.out.println("========== 定时任务执行完成 ==========");
    }
}
