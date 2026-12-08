package com.classmanage.servlet;

import com.classmanage.dao.LeaveDao;
import com.classmanage.model.Leave;
import com.classmanage.model.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 请假管理：提交申请、审批 */
public class LeaveServlet extends BaseServlet {

    private final LeaveDao dao = new LeaveDao();

    public String index(HttpServletRequest req, HttpServletResponse resp) {
        req.setAttribute("leaves", dao.findAll());
        return "/leave.jsp";
    }

    /** 提交请假申请（所有登录用户均可，含日期与必填校验） */
    public String apply(HttpServletRequest req, HttpServletResponse resp) throws java.io.IOException {
        User user = (User) req.getSession().getAttribute("loginUser");
        if (user == null) return "redirect:login";

        String no    = trim(req.getParameter("studentNo"));
        String start = trim(req.getParameter("startDate"));
        String end   = trim(req.getParameter("endDate"));
        String reason = trim(req.getParameter("reason"));
        String err = null;

        if (no == null || !com.classmanage.service.PersonService.exists(no)) {
            err = "请选择正确的请假人";
        } else if (start == null || !start.matches("\\d{4}-\\d{2}-\\d{2}")
                || end == null || !end.matches("\\d{4}-\\d{2}-\\d{2}")) {
            err = "请选择正确的起止日期";
        } else if (end.compareTo(start) < 0) {
            err = "结束日期不能早于开始日期";
        } else if (reason == null || reason.isEmpty()) {
            err = "请填写请假事由";
        }

        if (err != null) {
            req.getSession().setAttribute("flashErr", err);
            return "redirect:leave?method=index";
        }

        Leave l = new Leave();
        l.setStudentNo(no);
        l.setStartDate(start);
        l.setEndDate(end);
        l.setReason(reason);
        dao.insert(l);
        req.getSession().setAttribute("flashOk", "请假申请已提交，等待班委审批");
        return "redirect:leave?method=index";
    }

    /** 审批（管理员与班委均可）：op = approve(批准) / reject(驳回) */
    public String approve(HttpServletRequest req, HttpServletResponse resp) throws java.io.IOException {
        User user = (User) req.getSession().getAttribute("loginUser");
        if (user != null && (user.isAdmin() || user.isCommittee())) {
            String status = "approve".equals(req.getParameter("op")) ? "已批准" : "已驳回";
            String reply = req.getParameter("reply");
            dao.approve(Integer.parseInt(req.getParameter("id")), status,
                    reply != null && !reply.trim().isEmpty() ? reply.trim() : null);
            req.getSession().setAttribute("flashOk", "已" + ("已批准".equals(status) ? "批准" : "驳回") + "该申请");
        }
        return "redirect:leave?method=index";
    }

    /** 删除记录（仅管理员） */
    public String delete(HttpServletRequest req, HttpServletResponse resp) throws java.io.IOException {
        User user = (User) req.getSession().getAttribute("loginUser");
        if (user != null && user.isAdmin()) {
            dao.delete(Integer.parseInt(req.getParameter("id")));
            req.getSession().setAttribute("flashOk", "已删除该条申请");
        }
        return "redirect:leave?method=index";
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
