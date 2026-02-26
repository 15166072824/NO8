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

import com.cl.service.CommonService;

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

	@Autowired
	private CommonService commonService;

	// 存储验证码的临时缓存
	private static Map<String, Map<String, Object>> verifyCodeCache = new HashMap<>();
	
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
        // 检查账号是否已注销
        if(u.getIsdeleted() != null && u.getIsdeleted() == 1) {
            return R.error("账号已注销，请在7天内通过找回账号功能恢复");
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
        // 默认只查询未注销的用户
        ew.eq("isdeleted", 0);
                                                                                                                                                                                        
        
      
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
    
    /**
     * 用户注销账号
     */
    @RequestMapping("/cancelAccount")
    @SysLog("用户注销账号")
    public R cancelAccount(HttpServletRequest request){
        Long id = (Long)request.getSession().getAttribute("userId");
        YonghuEntity yonghu = yonghuService.selectById(id);
        if(yonghu == null) {
            return R.error("用户不存在");
        }
        // 设置注销状态和注销时间
        yonghu.setIsdeleted(1);
        yonghu.setDeletedtime(new Date());
        yonghuService.updateById(yonghu);
        return R.ok("账号已注销，7天内可通过手机号找回");
    }
    
    /**
     * 发送找回账号验证码
     */
    @IgnoreAuth
    @RequestMapping("/sendRecoverCode")
    public R sendRecoverCode(@RequestParam String shouji) {
        // 查询手机号对应的用户
        YonghuEntity u = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("shouji", shouji));
        if(u == null) {
            return R.error("该手机号未绑定任何账号");
        }
        // 检查是否已注销
        if(u.getIsdeleted() == null || u.getIsdeleted() != 1) {
            return R.error("该账号未注销，请直接登录");
        }
        // 检查注销时间是否超过7天
        if(u.getDeletedtime() != null) {
            long diff = new Date().getTime() - u.getDeletedtime().getTime();
            long days = diff / (1000 * 60 * 60 * 24);
            if(days > 7) {
                return R.error("账号已过期，无法找回");
            }
        }
        
        // 生成6位验证码
        String code = String.format("%06d", new Random().nextInt(999999));
        
        // 存储验证码（5分钟有效）
        Map<String, Object> codeInfo = new HashMap<>();
        codeInfo.put("code", code);
        codeInfo.put("time", new Date().getTime());
        codeInfo.put("userId", u.getId());
        verifyCodeCache.put(shouji, codeInfo);
        
        // 这里应该调用短信接口发送验证码，现在模拟返回
        System.out.println("手机号：" + shouji + " 的验证码是：" + code);
        
        return R.ok("验证码已发送").put("code", code); // 实际项目中不应返回验证码
    }
    
    /**
     * 验证验证码并找回账号
     */
    @IgnoreAuth
    @RequestMapping("/recoverAccount")
    public R recoverAccount(@RequestParam String shouji, @RequestParam String code) {
        // 检查验证码
        Map<String, Object> codeInfo = verifyCodeCache.get(shouji);
        if(codeInfo == null) {
            return R.error("验证码不存在，请重新获取");
        }
        
        long time = (Long)codeInfo.get("time");
        if(new Date().getTime() - time > 5 * 60 * 1000) {
            verifyCodeCache.remove(shouji);
            return R.error("验证码已过期，请重新获取");
        }
        
        if(!code.equals(codeInfo.get("code"))) {
            return R.error("验证码错误");
        }
        
        Long userId = (Long)codeInfo.get("userId");
        YonghuEntity u = yonghuService.selectById(userId);
        
        if(u == null) {
            return R.error("用户不存在");
        }
        
        // 检查注销时间是否超过7天
        if(u.getDeletedtime() != null) {
            long diff = new Date().getTime() - u.getDeletedtime().getTime();
            long days = diff / (1000 * 60 * 60 * 24);
            if(days > 7) {
                return R.error("账号已过期，无法找回");
            }
        }
        
        // 恢复账号
        u.setIsdeleted(0);
        u.setDeletedtime(null);
        yonghuService.updateById(u);
        
        // 清除验证码
        verifyCodeCache.remove(shouji);
        
        return R.ok("账号找回成功，请登录").put("zhanghao", u.getZhanghao());
    }
    
    /**
     * 清理超过7天的已注销账号（定时任务调用）
     */
    @IgnoreAuth
    @RequestMapping("/cleanExpiredAccounts")
    public R cleanExpiredAccounts() {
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
            }
            yonghuService.deleteBatchIds(ids);
            return R.ok("清理完成，共删除" + ids.size() + "个过期账号");
        }
        
        return R.ok("没有需要清理的过期账号");
    }
    
    /**
     * 获取已注销但可找回的账号列表（管理员用）
     */
    @RequestMapping("/deletedList")
    public R deletedList(@RequestParam Map<String, Object> params, HttpServletRequest request){
        EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();
        ew.eq("isdeleted", 1);
        
        PageUtils page = yonghuService.queryPage(params, MPUtil.sort(MPUtil.between(ew, params), params));
        return R.ok().put("data", page);
    }

}
