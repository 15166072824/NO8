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
import com.cl.utils.MD5Util;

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
        // 检查账号是否已注销
        if(u.getIsDeleted() != null && u.getIsDeleted() == 1) {
            // 检查是否在7天之内
            if(u.getDeleteTime() != null) {
                long deleteTime = u.getDeleteTime().getTime();
                long now = System.currentTimeMillis();
                long sevenDays = 7 * 24 * 60 * 60 * 1000;
                if(now - deleteTime > sevenDays) {
                    return R.error("该账号已注销超过7天，无法登录");
                }
            }
            return R.error("该账号已注销，请在7天内通过找回账号功能恢复");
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
        if(id == null) {
            return R.error("请先登录");
        }
        YonghuEntity user = yonghuService.selectById(id);
        if(user == null) {
            return R.error("用户不存在");
        }
        // 设置注销状态和时间
        user.setIsDeleted(1);
        user.setDeleteTime(new Date());
        yonghuService.updateById(user);
        // 清除token
        request.getSession().invalidate();
        return R.ok("账号已注销，7天内可通过手机号找回");
    }
    
    /**
     * 发送验证码（账号找回）
     */
    @IgnoreAuth
    @RequestMapping("/sendRecoverCode")
    public R sendRecoverCode(@RequestParam String shouji) {
        // 根据手机号查找已注销的用户
        YonghuEntity user = yonghuService.selectOne(
            new EntityWrapper<YonghuEntity>()
                .eq("shouji", shouji)
                .eq("is_deleted", 1)
        );
        if(user == null) {
            return R.error("未找到该手机号绑定的已注销账号");
        }
        // 检查是否在7天之内
        if(user.getDeleteTime() != null) {
            long deleteTime = user.getDeleteTime().getTime();
            long now = System.currentTimeMillis();
            long sevenDays = 7 * 24 * 60 * 60 * 1000;
            if(now - deleteTime > sevenDays) {
                return R.error("该账号已注销超过7天，无法找回");
            }
        }
        // 生成6位验证码
        String code = String.format("%06d", new Random().nextInt(999999));
        // 将验证码存入session
        // 实际项目中应该使用短信服务发送验证码，这里模拟返回
        return R.ok("验证码已发送").put("code", code).put("zhanghao", user.getZhanghao());
    }
    
    /**
     * 账号找回
     */
    @IgnoreAuth
    @RequestMapping("/recoverAccount")
    public R recoverAccount(@RequestParam String shouji, @RequestParam String code, 
                           @RequestParam String newPassword, HttpServletRequest request) {
        // 根据手机号查找已注销的用户
        YonghuEntity user = yonghuService.selectOne(
            new EntityWrapper<YonghuEntity>()
                .eq("shouji", shouji)
                .eq("is_deleted", 1)
        );
        if(user == null) {
            return R.error("未找到该手机号绑定的已注销账号");
        }
        // 检查是否在7天之内
        if(user.getDeleteTime() != null) {
            long deleteTime = user.getDeleteTime().getTime();
            long now = System.currentTimeMillis();
            long sevenDays = 7 * 24 * 60 * 60 * 1000;
            if(now - deleteTime > sevenDays) {
                return R.error("该账号已注销超过7天，无法找回");
            }
        }
        // 恢复账号
        user.setIsDeleted(0);
        user.setDeleteTime(null);
        user.setMima(newPassword);
        yonghuService.updateById(user);
        return R.ok("账号找回成功，请使用新密码登录");
    }
    
    /**
     * 管理员清理已注销超过7天的用户
     */
    @RequestMapping("/cleanDeletedUsers")
    @SysLog("清理已注销超过7天的用户")
    public R cleanDeletedUsers() {
        // 计算7天前的时间
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -7);
        Date sevenDaysAgo = cal.getTime();
        
        // 查询已注销超过7天的用户
        List<YonghuEntity> usersToDelete = yonghuService.selectList(
            new EntityWrapper<YonghuEntity>()
                .eq("is_deleted", 1)
                .lt("delete_time", sevenDaysAgo)
        );
        
        if(usersToDelete == null || usersToDelete.isEmpty()) {
            return R.ok("没有需要清理的用户");
        }
        
        // 删除这些用户
        List<Long> ids = new ArrayList<>();
        for(YonghuEntity user : usersToDelete) {
            ids.add(user.getId());
        }
        yonghuService.deleteBatchIds(ids);
        
        return R.ok("成功清理" + ids.size() + "个已注销超过7天的用户");
    }
    
    /**
     * 后台列表（排除已注销用户）
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,YonghuEntity yonghu,
                                                                                                                            HttpServletRequest request){
                                    EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();
        // 默认只查询未注销的用户
        if(yonghu.getIsDeleted() == null) {
            ew.eq("is_deleted", 0).or().isNull("is_deleted");
        }
                                                                                                                                                                                 
        
      
        PageUtils page = yonghuService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yonghu), params), params));
        return R.ok().put("data", page);
    }




}
