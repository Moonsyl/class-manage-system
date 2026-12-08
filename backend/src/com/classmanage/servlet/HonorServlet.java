package com.classmanage.servlet;

import com.classmanage.dao.HonorDao;
import com.classmanage.model.Honor;
import com.classmanage.model.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 荣誉记录：登记班级及个人荣誉 */
public class HonorServlet extends BaseServlet {

    private final HonorDao dao = new HonorDao();

    public String index(HttpServletRequest req, HttpServletResponse resp) {
        req.setAttribute("honors", dao.findAll());
        return "/honor.jsp";
    }

    /** 登记荣誉（仅管理员，含必填与日期校验） */
    public String add(HttpServletRequest req, HttpServletResponse resp) throws java.io.IOException {
        User user = (User) req.getSession().getAttribute("loginUser");
        if (user == null || !user.isAdmin()) {
            return "redirect:honor?method=index";
        }

        String no    = trim(req.getParameter("studentNo"));
        String type  = trim(req.getParameter("type"));
        String title = trim(req.getParameter("title"));
        String level = trim(req.getParameter("level"));
        String hDate = trim(req.getParameter("hDate"));
        String err = null;

        if (no == null || !com.classmanage.service.PersonService.exists(no)) {
            err = "请选择正确的获得者";
        } else if (title == null || title.isEmpty()) {
            err = "请填写荣誉名称";
        } else if (hDate == null || !hDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            err = "请选择正确的获得日期";
        }

        if (err != null) {
            req.getSession().setAttribute("flashErr", err);
            return "redirect:honor?method=index";
        }

        Honor h = new Honor();
        h.setStudentNo(no);
        h.setType(type);
        h.setTitle(title);
        h.setLevel(level);
        h.setHDate(hDate);
        String desc = trim(req.getParameter("description"));
        h.setDescription(desc == null || desc.isEmpty() ? null : desc);
        dao.insert(h);
        req.getSession().setAttribute("flashOk", "荣誉已登记");
        return "redirect:honor?method=index";
    }

    /** 删除记录（仅管理员） */
    public String delete(HttpServletRequest req, HttpServletResponse resp) throws java.io.IOException {
        User user = (User) req.getSession().getAttribute("loginUser");
        if (user != null && user.isAdmin()) {
            dao.delete(Integer.parseInt(req.getParameter("id")));
            req.getSession().setAttribute("flashOk", "已删除该条荣誉");
        }
        return "redirect:honor?method=index";
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
