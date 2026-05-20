package com.aspect;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.ShangjiaEntity;
import com.entity.UserEntity;
import com.entity.UserLoginHistoryEntity;
import com.entity.YonghuEntity;
import com.service.ShangjiaService;
import com.service.UserLoginHistoryService;
import com.service.UserService;
import com.service.YonghuService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * 登录历史采集切面 - 记录所有用户类型的登录信息
 */
@Aspect
@Component
public class LoginHistoryAspect {

    @Autowired
    private UserLoginHistoryService userLoginHistoryService;

    @Autowired
    private YonghuService yonghuService;

    @Autowired
    private ShangjiaService shangjiaService;

    @Autowired
    private UserService userService;

    @AfterReturning(
            pointcut = "execution(* com.controller.*Controller.login(..))",
            returning = "result"
    )
    public void logLogin(JoinPoint joinPoint, Object result) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }

        HttpServletRequest request = attributes.getRequest();
        String requestUrl = request.getRequestURL().toString();
        String ipAddress = request.getRemoteAddr();
        String username = request.getParameter("username");

        if (username == null || username.isEmpty()) {
            return;
        }

        // 根据URL路径确定用户类型
        String userType;
        Long userId = null;

        if (requestUrl.contains("/yonghu/login")) {
            userType = "yonghu";
            YonghuEntity user = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", username));
            if (user != null) {
                userId = user.getId();
            }
        } else if (requestUrl.contains("/shangjia/login")) {
            userType = "shangjia";
            ShangjiaEntity user = shangjiaService.selectOne(new EntityWrapper<ShangjiaEntity>().eq("zhanghao", username));
            if (user != null) {
                userId = user.getId();
            }
        } else if (requestUrl.contains("/users/login")) {
            userType = "users";
            UserEntity user = userService.selectOne(new EntityWrapper<UserEntity>().eq("username", username));
            if (user != null) {
                userId = user.getId();
            }
        } else {
            return;
        }

        // 写入登录历史
        UserLoginHistoryEntity history = new UserLoginHistoryEntity();
        history.setUserId(userId);
        history.setUserType(userType);
        history.setUsername(username);
        history.setIpAddress(ipAddress);
        history.setLoginTime(new Date());

        userLoginHistoryService.insert(history);
    }
}
