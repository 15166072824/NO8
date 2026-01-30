package com.cl.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

import com.cl.utils.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.annotation.SysLog;

import com.cl.entity.YonghuEntity;
import com.cl.entity.view.YonghuView;

import com.cl.service.YonghuService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;
import com.cl.service.YonghuService;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 用户
 * 后端接口
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
@RestController
@RequestMapping("/yonghu")
public class YonghuController {
    @Autowired
    private YonghuService yonghuService;



	@Autowired
	private TokenService tokenService;
	
	/**
	 * 登录
	 */
	@IgnoreAuth
	@RequestMapping(value = "/login")
	public R login(String username, String password, String captcha, HttpServletRequest request) {
		YonghuEntity u = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", username));
        if(u==null || !u.getMima().equals(password)) {
            return R.error("账号或密码不正确");
        }
		String token = tokenService.generateToken(u.getId(), username,"yonghu",  "用户" );
		return R.ok().put("token", token);
	}


	
	/**
     * 注册
     */
	@IgnoreAuth
    @RequestMapping("/register")
    public R register(@RequestBody YonghuEntity yonghu){
    	//ValidatorUtils.validateEntity(yonghu);
                            YonghuEntity u = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", yonghu.getZhanghao()));
                                                                        		if(u!=null) {
			return R.error("注册用户已存在");
		}
		Long uId = new Date().getTime();
		yonghu.setId(uId);
        yonghuService.insert(yonghu);
        return R.ok();
    }

	
	/**
	 * 退出
	 */
	@RequestMapping("/logout")
	public R logout(HttpServletRequest request) {
		request.getSession().invalidate();
		return R.ok("退出成功");
	}
	
	/**
     * 获取用户的session用户信息
     */
    @RequestMapping("/session")
    public R getCurrUser(HttpServletRequest request){
    	Long id = (Long)request.getSession().getAttribute("userId");
        return R.ok().put("data", yonghuService.selectView(new EntityWrapper<YonghuEntity>().eq("id", id)));
    }
    
    /**
     * 密码重置
     */
    @IgnoreAuth
	@RequestMapping(value = "/resetPass")
    public R resetPass(String username, HttpServletRequest request){
    	YonghuEntity u = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", username));
    	if(u==null) {
    		return R.error("账号不存在");
    	}
        u.setMima("123456");
        yonghuService.updateById(u);
        return R.ok("密码已重置为：123456");
    }






    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,YonghuEntity yonghu,
                                                                                                                            HttpServletRequest request){
                                    EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();
                                                                                                                                                                                        
        
        
        PageUtils page = yonghuService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yonghu), params), params));
        return R.ok().put("data", page);
    }







    /**
     * 前端列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,YonghuEntity yonghu,
		HttpServletRequest request){
        EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();

		PageUtils page = yonghuService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yonghu), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( YonghuEntity yonghu){
       	EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();
      	ew.allEq(MPUtil.allEQMapPre( yonghu, "yonghu")); 
        return R.ok().put("data", yonghuService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(YonghuEntity yonghu){
        EntityWrapper< YonghuEntity> ew = new EntityWrapper< YonghuEntity>();
 		ew.allEq(MPUtil.allEQMapPre( yonghu, "yonghu")); 
		YonghuView yonghuView =  yonghuService.selectView(ew);
		return R.ok("查询用户成功").put("data", yonghuView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        YonghuEntity yonghu = yonghuService.selectById(id);
		yonghu = yonghuService.selectView(new EntityWrapper<YonghuEntity>().eq("id", id));
        return R.ok().put("data", yonghu);
    }

    /**
     * 前端详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        YonghuEntity yonghu = yonghuService.selectById(id);
		yonghu = yonghuService.selectView(new EntityWrapper<YonghuEntity>().eq("id", id));
        return R.ok().put("data", yonghu);
    }
    



    /**
     * 后端保存
     */
    @RequestMapping("/save")
    @SysLog("新增用户")
    public R save(@RequestBody YonghuEntity yonghu, HttpServletRequest request){
        if(yonghuService.selectCount(new EntityWrapper<YonghuEntity>().eq("zhanghao", yonghu.getZhanghao()))>0) {
            return R.error("账号已存在");
        }
    	yonghu.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(yonghu);
        YonghuEntity u = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", yonghu.getZhanghao()));
		if(u!=null) {
			return R.error("用户已存在");
		}
		yonghu.setId(new Date().getTime());
        yonghuService.insert(yonghu);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @SysLog("新增用户")
    @RequestMapping("/add")
    public R add(@RequestBody YonghuEntity yonghu, HttpServletRequest request){
        if(yonghuService.selectCount(new EntityWrapper<YonghuEntity>().eq("zhanghao", yonghu.getZhanghao()))>0) {
            return R.error("账号已存在");
        }
    	yonghu.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(yonghu);
        YonghuEntity u = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", yonghu.getZhanghao()));
		if(u!=null) {
			return R.error("用户已存在");
		}
		yonghu.setId(new Date().getTime());
        yonghuService.insert(yonghu);
        return R.ok();
    }



    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改用户")
    public R update(@RequestBody YonghuEntity yonghu, HttpServletRequest request){
        //ValidatorUtils.validateEntity(yonghu);
        yonghuService.updateById(yonghu);//全部更新
        return R.ok();
    }



    

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除用户")
    public R delete(@RequestBody Long[] ids){
        yonghuService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    private static ConcurrentHashMap<String, String> verifyCodeMap = new ConcurrentHashMap<>();
    private static ConcurrentHashMap<String, Long> verifyCodeTimeMap = new ConcurrentHashMap<>();
    private static final long VERIFY_CODE_EXPIRE_TIME = 5 * 60 * 1000;
    
    /**
     * 用户注销账号
     */
    @RequestMapping("/cancel")
    @SysLog("用户注销账号")
    public R cancelAccount(HttpServletRequest request){
        Long id = (Long)request.getSession().getAttribute("userId");
        if(id == null) {
            return R.error("请先登录");
        }
        YonghuEntity yonghu = yonghuService.selectById(id);
        if(yonghu == null) {
            return R.error("用户不存在");
        }
        if(yonghu.getZhuxiaostatus() != null && yonghu.getZhuxiaostatus() == 1) {
            return R.error("账号已注销");
        }
        yonghu.setZhuxiaostatus(1);
        yonghu.setZhuxiaotime(new Date());
        yonghuService.updateById(yonghu);
        return R.ok("账号已注销，7天内可通过手机号找回");
    }
    
    /**
     * 发送验证码
     */
    @IgnoreAuth
    @RequestMapping("/sendVerifyCode")
    public R sendVerifyCode(String shouji){
        if(StringUtils.isBlank(shouji)) {
            return R.error("手机号不能为空");
        }
        EntityWrapper<YonghuEntity> ew = new EntityWrapper<>();
        ew.eq("shouji", shouji);
        ew.eq("zhuxiaostatus", 1);
        YonghuEntity yonghu = yonghuService.selectOne(ew);
        if(yonghu == null) {
            return R.error("该手机号未绑定已注销的账号");
        }
        
        String code = String.valueOf((int)((Math.random() * 9 + 1) * 100000));
        verifyCodeMap.put(shouji, code);
        verifyCodeTimeMap.put(shouji, System.currentTimeMillis());
        
        System.out.println("验证码发送成功，手机号：" + shouji + "，验证码：" + code);
        return R.ok("验证码已发送，请查收");
    }
    
    /**
     * 找回账号
     */
    @IgnoreAuth
    @RequestMapping("/recover")
    public R recoverAccount(String shouji, String code){
        if(StringUtils.isBlank(shouji)) {
            return R.error("手机号不能为空");
        }
        if(StringUtils.isBlank(code)) {
            return R.error("验证码不能为空");
        }
        
        String storedCode = verifyCodeMap.get(shouji);
        Long storedTime = verifyCodeTimeMap.get(shouji);
        
        if(storedCode == null || storedTime == null) {
            return R.error("请先获取验证码");
        }
        
        if(System.currentTimeMillis() - storedTime > VERIFY_CODE_EXPIRE_TIME) {
            verifyCodeMap.remove(shouji);
            verifyCodeTimeMap.remove(shouji);
            return R.error("验证码已过期，请重新获取");
        }
        
        if(!storedCode.equals(code)) {
            return R.error("验证码错误");
        }
        
        EntityWrapper<YonghuEntity> ew = new EntityWrapper<>();
        ew.eq("shouji", shouji);
        ew.eq("zhuxiaostatus", 1);
        YonghuEntity yonghu = yonghuService.selectOne(ew);
        
        if(yonghu == null) {
            return R.error("账号不存在或未注销");
        }
        
        long daysBetween = (System.currentTimeMillis() - yonghu.getZhuxiaotime().getTime()) / (1000 * 60 * 60 * 24);
        if(daysBetween > 7) {
            return R.error("账号注销已超过7天，无法找回");
        }
        
        yonghu.setZhuxiaostatus(0);
        yonghu.setZhuxiaotime(null);
        yonghuService.updateById(yonghu);
        
        verifyCodeMap.remove(shouji);
        verifyCodeTimeMap.remove(shouji);
        
        return R.ok("账号找回成功，您可以正常登录了");
    }
	







}
