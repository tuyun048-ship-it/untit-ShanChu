package org.example.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.Filter;

import java.io.IOException;
import java.util.Set;


/**
 * 登录拦截过滤器
 * -------------------------------------------------------------------
 * 拦截所有请求，规则：
 *   1) 白名单直接放行（/login、/login.jsp、静态资源等）
 *   2) 其它请求必须有 session 且 session 中有 loginUser，否则 302 到 /login
 * -------------------------------------------------------------------
 * 注意：/WEB-INF/** 本来就不能被外部直接访问，无需白名单；
 *       这里主要防的是用户直接输入 Servlet URL 绕过登录。
 */


@WebFilter("/*")
public class LoginFilter implements Filter {

    /** 白名单（精确路径）：登录入口、登录页、favicon */
    private static final Set<String> WHITE_LIST = Set.of(
            "/login", "/login.jsp", "/favicon.ico"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) resp;

        // 去掉 contextPath，拿到相对路径
        String path = request.getRequestURI().substring(request.getContextPath().length());

        // 1) 静态资源放行
        if (path.startsWith("/css/") || path.startsWith("/js/")
                || path.startsWith("/images/")) {
            chain.doFilter(req, resp);
            return;
        }

        // 2) 白名单放行
        if (WHITE_LIST.contains(path)) {
            chain.doFilter(req, resp);
            return;
        }

        // 3) 校验登录态
        HttpSession session = request.getSession(false);
        boolean loggedIn = (session != null && session.getAttribute("loginUser") != null);

        if (loggedIn) {
            chain.doFilter(req, resp);
        } else {
            // 未登录 → 回到登录页
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }
}
