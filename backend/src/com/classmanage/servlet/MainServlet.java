package com.classmanage.servlet;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 主页分发：跳转到 main.jsp（侧边栏框架页） */
public class MainServlet extends BaseServlet {

    public String index(HttpServletRequest req, HttpServletResponse resp) {
        req.setAttribute("tab", req.getParameter("tab") == null ? "dashboard" : req.getParameter("tab"));
        return "/main.jsp";
    }
}
