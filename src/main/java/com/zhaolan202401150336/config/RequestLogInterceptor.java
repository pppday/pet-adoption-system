package com.zhaolan202401150336.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Spring MVC 请求日志拦截器：记录接口请求方法、路径与执行耗时
 *
 * @author 赵岚 (202401150336)
 */
public class RequestLogInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RequestLogInterceptor.class);
    private static final String START_TIME_ATTR = "_requestStartTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Object startObj = request.getAttribute(START_TIME_ATTR);
        long cost = (startObj instanceof Long) ? (System.currentTimeMillis() - (Long) startObj) : 0L;
        String query = request.getQueryString();
        String uri = request.getRequestURI() + (query != null ? "?" + query : "");
        log.info("[SSM-API] {} {} -> HTTP {} ({} ms)", request.getMethod(), uri, response.getStatus(), cost);
    }
}
