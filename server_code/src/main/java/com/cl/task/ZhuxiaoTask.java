package com.cl.service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.YonghuEntity;
import com.cl.service.YonghuService;
import com.cl.service.YonghuCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component
public class ZhuxiaoTask {

    @Autowired
    private YonghuService yonghuService;

    @Autowired
    private YonghuCodeService yonghuCodeService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanZhuxiaoUsers() {
        System.out.println("开始执行注销账号清理任务...");
        
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -7);
        Date sevenDaysAgo = calendar.getTime();
        
        EntityWrapper<YonghuEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("zhuxiao_status", 1);
        wrapper.lt("zhuxiao_time", sevenDaysAgo);
        
        List<YonghuEntity> zhuxiaoUsers = yonghuService.selectList(wrapper);
        
        if (zhuxiaoUsers != null && !zhuxiaoUsers.isEmpty()) {
            for (YonghuEntity user : zhuxiaoUsers) {
                yonghuService.deleteById(user.getId());
                System.out.println("已删除注销超过7天的用户: " + user.getYonghuming());
            }
            System.out.println("本次共清理 " + zhuxiaoUsers.size() + " 个注销账号");
        } else {
            System.out.println("没有需要清理的注销账号");
        }
    }

    @Scheduled(cron = "0 */30 * * * ?")
    public void cleanExpiredCodes() {
        yonghuCodeService.deleteExpiredCodes();
        System.out.println("已清理过期验证码");
    }
}
