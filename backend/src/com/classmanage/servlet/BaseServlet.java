package com.classmanage.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Method;

/**
 * 【考核要点1：反射机制的核心应用】
 *
 * 所有业务 Servlet 继承本类。前端请求带 method=方法名 参数，
 * BaseServlet 用"字符串作为函数名"通过反射找到对应方法并调用：
 *
 *     Method m = this.getClass().getDeclaredMethod(methodName, HttpServletRequest.class, HttpServletResponse.class);
 *     String view = (String) m.invoke(this, request, response);
 *
 * 这样每个模块只需一个 Servlet（如 PersonServlet），内部的 list/add/edit/update/delete
 * 等方法全部由反射按名称分发，避免了大量 if-else 判断。
 */
public abstract class BaseServlet extends HttpServlet {

    /** 当前登录用户 */
    protected com.classmanage.model.User currentUser(HttpServletRequest req) {
        return (com.classmanage.model.User) req.getSession().getAttribute("loginUser");
    }

    /** 是否管理员 */
    protected boolean isAdmin(HttpServletRequest req) {
        com.classmanage.model.User u = currentUser(req);
        return u != null && u.isAdmin();
    }

    /** 是否管理员或班委 */
    protected boolean isManager(HttpServletRequest req) {
        com.classmanage.model.User u = currentUser(req);
        return u != null && (u.isAdmin() || u.isCommittee());
    }

    /** 管理操作守卫：非管理员返回 true（调用方直接重定向返回即可） */
    protected boolean denyIfNotAdmin(HttpServletRequest req) {
        return !isAdmin(req);
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        // 1. 从请求中取出"方法名字符串"，缺省为 index
        String methodName = request.getParameter("method");
        if (methodName == null || methodName.trim().isEmpty()) {
            methodName = "index";
        }

        try {
            // 2. 反射：根据方法名字符串 + 固定参数类型，在子类中查找方法
            Method method = this.getClass()
                                .getDeclaredMethod(methodName,
                                        HttpServletRequest.class,
                                        HttpServletResponse.class);
            // 3. 反射调用（字符串作为函数名调用的实现）
            Object result = method.invoke(this, request, response);

            // 4. 若返回视图路径字符串，则转发到对应 JSP
            if (result != null && !(result instanceof Void)) {
                String view = String.valueOf(result);
                if (view.startsWith("redirect:")) {
                    response.sendRedirect(view.substring("redirect:".length()));
                } else {
                    request.getRequestDispatcher(view).forward(request, response);
                }
            }
        } catch (NoSuchMethodException e) {
            response.sendError(404, "方法不存在: " + methodName);
        } catch (Exception e) {
            // 反射调用会把业务异常包装进 InvocationTargetException，这里统一处理
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            throw new ServletException(cause);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        service(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        service(req, resp);
    }
}
