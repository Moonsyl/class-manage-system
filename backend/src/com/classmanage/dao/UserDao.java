package com.classmanage.dao;

import com.classmanage.model.User;
import com.classmanage.util.DBUtil;
import java.util.List;

/** 用户 DAO */
public class UserDao {

    /** 学生/班委的初始登录密码（t_login_pwd 无记录时视为该值） */
    public static final String DEFAULT_PWD = "123456";

    public User findByUsername(String username) {
        List<User> list = DBUtil.query("SELECT * FROM t_user WHERE username=?", rs -> {
            User u = new User();
            u.setId(rs.getInt("id"));
            u.setUsername(rs.getString("username"));
            u.setPassword(rs.getString("password"));
            u.setRealName(rs.getString("real_name"));
            u.setRole(rs.getString("role"));
            return u;
        }, username);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 查询某学号的登录密码（t_login_pwd），无记录返回 null（表示还是初始密码） */
    public String findLoginPwd(String username) {
        List<String> list = DBUtil.query("SELECT password FROM t_login_pwd WHERE username=?",
                rs -> rs.getString("password"), username);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 保存（新增或覆盖）学生/班委的登录密码。
     * INSERT ... ON DUPLICATE KEY UPDATE：同一学号只保留一条密码记录
     */
    public void saveLoginPwd(String username, String password) {
        DBUtil.update("INSERT INTO t_login_pwd(username, password) VALUES(?, ?) " +
                "ON DUPLICATE KEY UPDATE password=VALUES(password)", username, password);
    }

    /** 修改管理员密码（t_user） */
    public void updateUserPwd(String username, String password) {
        DBUtil.update("UPDATE t_user SET password=? WHERE username=?", password, username);
    }
}
