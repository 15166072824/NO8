package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.entity.YonghuCodeEntity;
import java.util.List;
import java.util.Map;

public interface YonghuCodeService extends IService<YonghuCodeEntity> {
    
    YonghuCodeEntity findValidCode(String shouji, String code, Integer type);
    
    void saveCode(String shouji, String code, Integer type);
    
    void deleteExpiredCodes();
}
