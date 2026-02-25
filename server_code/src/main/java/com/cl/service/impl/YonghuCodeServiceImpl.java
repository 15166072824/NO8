package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.Calendar;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.dao.YonghuCodeDao;
import com.cl.entity.YonghuCodeEntity;
import com.cl.service.YonghuCodeService;
import com.cl.utils.CommonUtil;

@Service("yonghuCodeService")
public class YonghuCodeServiceImpl extends ServiceImpl<YonghuCodeDao, YonghuCodeEntity> implements YonghuCodeService {

    @Override
    public YonghuCodeEntity findValidCode(String shouji, String code, Integer type) {
        EntityWrapper<YonghuCodeEntity> ew = new EntityWrapper<>();
        ew.eq("shouji", shouji)
          .eq("code", code)
          .eq("type", type)
          .gt("expiretime", new Date());
        return this.selectOne(ew);
    }

    @Override
    public void saveCode(String shouji, String code, Integer type) {
        EntityWrapper<YonghuCodeEntity> ew = new EntityWrapper<>();
        ew.eq("shouji", shouji).eq("type", type);
        this.delete(ew);
        
        YonghuCodeEntity entity = new YonghuCodeEntity();
        entity.setShouji(shouji);
        entity.setCode(code);
        entity.setType(type);
        entity.setAddtime(new Date());
        
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, 5);
        entity.setExpiretime(calendar.getTime());
        
        this.insert(entity);
    }

    @Override
    public void deleteExpiredCodes() {
        EntityWrapper<YonghuCodeEntity> ew = new EntityWrapper<>();
        ew.lt("expiretime", new Date());
        this.delete(ew);
    }
}
