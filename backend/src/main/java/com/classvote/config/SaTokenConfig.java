package com.classvote.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.fun.SaParamFunction;
import cn.dev33.satoken.router.SaRouter;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 权限拦截配置
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Sa-Token 1.37.x：使用 SaParamFunction 避免 lambda 参数推断不兼容导致编译失败
        registry.addInterceptor(new SaInterceptor(new SaParamFunction<Object>() {
                    @Override
                    public void run(Object args) {
                        // 放行登录接口，其它 /api/** 需要登录
                        SaRouter.match("/api/**")
                                .notMatch("/api/auth/**")
                                .check(r -> cn.dev33.satoken.stp.StpUtil.checkLogin());
                    }
                }))
                .addPathPatterns("/**");
    }
}

