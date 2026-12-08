package com.classmanage.servlet;

import com.classmanage.dao.CommitteeDao;
import com.classmanage.dao.UserDao;
import com.classmanage.model.Committee;
import com.classmanage.model.User;
import com.classmanage.service.PersonService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 登录 / 退出
 * 登录后区分三种角色：
 *   admin     —— 系统管理员（t_user 中 role=admin 的账号）
 *   committee —— 班委（学号在 t_committee 中有任职记录，并带出职务）
 *   student   —— 学生（班级普通成员，用学号 + 密码登录）
 */
public class LoginServlet extends BaseServlet {

    private final UserDao userDao = new UserDao();
    private final CommitteeDao committeeDao = new CommitteeDao();

    /** GET /login → 登录页 */
    public String index(HttpServletRequest req, HttpServletResponse resp) {
        return "/login.jsp";
    }

    /** POST /login?method=doLogin 登录验证 */
    public String doLogin(HttpServletRequest req, HttpServletResponse resp) {
        String username = trim(req.getParameter("username"));
        String password = req.getParameter("password");

        // 用户与该用户对应的真实密码
        User user = null;
        String dbPwd = null;

        User dbUser = userDao.findByUsername(username);
        if (dbUser != null) {
            // 管理员账号：密码在 t_user 表
            user = dbUser;
            dbPwd = dbUser.getPassword();
        } else if (PersonService.exists(username)) {
            // 班级成员（学生 / 班委）：密码在 t_login_pwd 表，
            // 尚未修改过密码（无记录）时视为初始密码 123456
            dbPwd = userDao.findLoginPwd(username);
            if (dbPwd == null) dbPwd = UserDao.DEFAULT_PWD;

            user = new User();
            user.setUsername(username);
            user.setPassword(dbPwd);
            user.setRealName(PersonService.nameOf(username));
            // 判断该学号是否担任班委职务：有 → 班委角色并带出职务，无 → 学生角色
            Committee c = committeeDao.findByHolder(username);
            if (c != null) {
                user.setRole("committee");
                user.setPosition(c.getPosition());
            } else {
                user.setRole("student");
            }
        }

        if (user == null || dbPwd == null || !password.equals(dbPwd)) {
            req.setAttribute("error", "账号或密码错误");
            return "/login.jsp";
        }
        HttpSession session = req.getSession();
        session.setAttribute("loginUser", user);
        return "redirect:main?method=index";
    }

    /** /login?method=logout 退出 */
    public String logout(HttpServletRequest req, HttpServletResponse resp) {
        req.getSession().invalidate();
        return "redirect:login";
    }

    private String trim(String s) { return s == null ? "" : s.trim(); }
}
