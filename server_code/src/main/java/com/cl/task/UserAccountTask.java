package com.cl.task;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.YonghuEntity;
import com.cl.service.YonghuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 用户账号定时任务
 * 用于自动清理超过7天的已注销账号
 */
@Component
public class UserAccountTask {

    @Autowired
    private YonghuService yonghuService;

    /**
     * 每天凌晨2点执行一次，清理超过7天的已注销账号
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredAccounts() {
        System.out.println("========== 开始执行账号清理任务 ==========");
        
        // 计算7天前的日期
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -7);
        Date sevenDaysAgo = cal.getTime();
        
        // 查询超过7天的已注销账号
        EntityWrapper<YonghuEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("isdeleted", 1);
        wrapper.lt("deletedtime", sevenDaysAgo);
        
        List<YonghuEntity> expiredUsers = yonghuService.selectList(wrapper);
        
        if(expiredUsers != null && !expiredUsers.isEmpty()) {
            List<Long> ids = new ArrayList<>();
            for(YonghuEntity user : expiredUsers) {
                ids.add(user.getId());
                System.out.println("准备删除过期账号：" + user.getZhanghao() + "，注销时间：" + user.getDeletedtime());
            }
            yonghuService.deleteBatchIds(ids);
            System.out.println("========== 账号清理完成，共删除 " + ids.size() + " 个过期账号 ==========");
        } else {
            System.out.println("========== 没有需要清理的过期账号 ==========");
        }
    }
}
