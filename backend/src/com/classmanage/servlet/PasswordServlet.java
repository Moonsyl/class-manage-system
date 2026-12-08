package com.classmanage.servlet;

import com.classmanage.dao.UserDao;
import com.classmanage.model.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 修改密码（每个登录用户都可以修改自己的密码）
 *
 * 规则：
 *   - 管理员 admin 的密码保存在 t_user 表
 *   - 学生 / 班委的密码保存在 t_login_pwd 表（学号 → 密码），
 *     没有记录时视为初始密码 123456
 *   - 修改时须先验证"当前密码"，新密码 6~20 位且两次输入一致
 */
public class PasswordServlet extends BaseServlet {

    private final UserDao userDao = new UserDao();

    /** GET /password → 修改密码页 */
    public String index(HttpServletRequest req, HttpServletResponse resp) {
        return "/password.jsp";
    }

    /** POST /password?method=change 提交修改 */
    public String change(HttpServletRequest req, HttpServletResponse resp) {
        User u = currentUser(req);
        if (u == null) {
            return "redirect:login";
        }

        String oldPwd    = req.getParameter("oldPassword");
        String newPwd    = req.getParameter("newPassword");
        String confirmPwd = req.getParameter("confirmPassword");

        // 1. 查出该用户在数据库中的当前密码：管理员查 t_user，其他人查 t_login_pwd（无记录=初始密码）
        String dbPwd;
        if (u.isAdmin()) {
            User dbUser = userDao.findByUsername(u.getUsername());
            dbPwd = dbUser == null ? null : dbUser.getPassword();
        } else {
            dbPwd = userDao.findLoginPwd(u.getUsername());
            if (dbPwd == null) dbPwd = UserDao.DEFAULT_PWD;
        }

        // 2. 校验
        String err = null;
        if (oldPwd == null || !oldPwd.equals(dbPwd)) {
            err = "当前密码不正确";
        } else if (newPwd == null || newPwd.length() < 6 || newPwd.length() > 20) {
            err = "新密码长度须为 6~20 位";
        } else if (!newPwd.equals(confirmPwd)) {
            err = "两次输入的新密码不一致";
        } else if (newPwd.equals(dbPwd)) {
            err = "新密码不能与当前密码相同";
        }
        if (err != null) {
            req.getSession().setAttribute("flashErr", err);
            return "redirect:password?method=index";
        }

        // 3. 入库：管理员改 t_user，学生/班委写入（或覆盖）t_login_pwd
        if (u.isAdmin()) {
            userDao.updateUserPwd(u.getUsername(), newPwd);
        } else {
            userDao.saveLoginPwd(u.getUsername(), newPwd);
        }

        // 4. 同步 session 中的用户对象，避免退出前再用旧密码校验
        u.setPassword(newPwd);
        req.getSession().setAttribute("flashOk", "密码修改成功，下次登录请使用新密码");
        return "redirect:password?method=index";
    }
}
