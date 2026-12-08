package com.classmanage.model;

/** 登录用户：role = admin(系统管理员) / committee(班委) / student(学生) */
public class User {
    private int id;
    private String username;
    private String password;
    private String realName;
    private String role;
    private String position;   // 班委职务（仅班委角色有值）

    public User() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public boolean isAdmin() { return "admin".equals(role); }
    public boolean isCommittee() { return "committee".equals(role); }
    public boolean isStudent() { return "student".equals(role); }

    /** 角色中文名 */
    public String getRoleName() {
        if (isAdmin()) return "系统管理员";
        if (isCommittee()) return "班委" + (position == null || position.isEmpty() ? "" : " · " + position);
        return "学生";
    }
}
