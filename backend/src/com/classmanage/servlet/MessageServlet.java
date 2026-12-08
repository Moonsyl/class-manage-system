package com.classmanage.servlet;

import com.classmanage.dao.MessageDao;
import com.classmanage.model.Message;
import com.classmanage.model.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 班级留言簿：管理员 / 班委 / 学生 三种角色均可留言与回复 */
public class MessageServlet extends BaseServlet {

    private final MessageDao dao = new MessageDao();

    public String index(HttpServletRequest req, HttpServletResponse resp) {
        req.setAttribute("messages", dao.findAll());
        return "/message.jsp";
    }

    /** 发表留言（三种角色均可） */
    public String post(HttpServletRequest req, HttpServletResponse resp) throws java.io.IOException {
        User user = (User) req.getSession().getAttribute("loginUser");
        String content = trim(req.getParameter("content"));
        if (user == null || content.isEmpty()) {
            err(req, "留言内容不能为空");
        } else if (dao.existsDuplicate(user.getRealName(), content)) {
            err(req, "请勿重复发送相同内容的留言");
        } else if (content.length() > 200) {
            err(req, "留言最多 200 字");
        } else {
            Message m = new Message();
            m.setAuthor(user.getRealName());
            m.setContent(content);
            dao.insert(m);
            ok(req, "留言发布成功");
        }
        resp.sendRedirect("message?method=index");
        return null;
    }

    /** 回复留言：管理员 / 班委 / 学生 均可回复，每条回复独立保留记录 */
    public String reply(HttpServletRequest req, HttpServletResponse resp) throws java.io.IOException {
        User user = (User) req.getSession().getAttribute("loginUser");
        String content = trim(req.getParameter("reply"));
        int id;
        try { id = Integer.parseInt(req.getParameter("id")); } catch (Exception e) { id = 0; }
        if (user == null) {
            err(req, "请先登录后再回复");
        } else if (id <= 0) {
            err(req, "回复对象无效");
        } else if (content.isEmpty()) {
            err(req, "回复内容不能为空");
        } else if (content.length() > 200) {
            err(req, "回复最多 200 字");
        } else {
            dao.addReply(id, user.getRealName(), user.getRole(), content);
            ok(req, "回复成功");
        }
        resp.sendRedirect("message?method=index");
        return null;
    }

    /** 删除留言（仅管理员可删，连同回复记录一起删除） */
    public String delete(HttpServletRequest req, HttpServletResponse resp) throws java.io.IOException {
        User user = (User) req.getSession().getAttribute("loginUser");
        if (user != null && user.isAdmin()) {
            try { dao.delete(Integer.parseInt(req.getParameter("id"))); ok(req, "留言已删除"); }
            catch (Exception e) { err(req, "删除失败"); }
        } else {
            err(req, "只有管理员可以删除留言");
        }
        resp.sendRedirect("message?method=index");
        return null;
    }

    private void ok(HttpServletRequest req, String msg) { req.getSession().setAttribute("flashOk", msg); }
    private void err(HttpServletRequest req, String msg) { req.getSession().setAttribute("flashErr", msg); }
    private String trim(String s) { return s == null ? "" : s.trim(); }
}
