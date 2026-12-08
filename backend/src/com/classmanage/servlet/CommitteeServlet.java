package com.classmanage.servlet;

import com.classmanage.dao.CommitteeDao;
import com.classmanage.model.Committee;
import com.classmanage.service.PersonService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 班委会管理 */
public class CommitteeServlet extends BaseServlet {

    private final CommitteeDao dao = new CommitteeDao();

    public String index(HttpServletRequest req, HttpServletResponse resp) {
        req.setAttribute("committeeList", dao.findAll());
        return "/committee.jsp";
    }

    /** 任命班委（仅管理员） */
    public String appoint(HttpServletRequest req, HttpServletResponse resp) {
        if (denyIfNotAdmin(req)) return "redirect:committee?method=index";

        String position = trim(req.getParameter("position"));
        String holderNo = trim(req.getParameter("holderNo"));
        String term = trim(req.getParameter("term"));

        if (position.isEmpty() || holderNo.isEmpty()) {
            err(req, "职务和被任命成员不能为空");
        } else if (!PersonService.exists(holderNo)) {
            err(req, "被任命成员不存在，请重新选择");
        } else if (term.isEmpty()) {
            err(req, "任期不能为空");
        } else {
            Committee held = dao.findByHolder(holderNo);
            if (held != null && !held.getPosition().equals(position)) {
                err(req, "该成员已担任「" + held.getPosition() + "」职务，一人只能担任一个职务");
            } else {
                Committee c = new Committee();
                c.setPosition(position);
                c.setHolderNo(holderNo);
                c.setTerm(term);
                dao.deleteByPosition(position); // 同一职务先免旧任，防止重复任命
                dao.insert(c);
                ok(req, "已任命 " + PersonService.nameOf(holderNo) + " 为 " + position);
            }
        }
        return "redirect:committee?method=index";
    }

    /** 免职（仅管理员） */
    public String dismiss(HttpServletRequest req, HttpServletResponse resp) {
        if (denyIfNotAdmin(req)) return "redirect:committee?method=index";

        String position = trim(req.getParameter("position"));
        if (position.isEmpty() || dao.deleteByPosition(position) == 0) {
            err(req, "免职失败：该职务不存在");
        } else {
            ok(req, "已免除「" + position + "」职务");
        }
        return "redirect:committee?method=index";
    }

    private void ok(HttpServletRequest req, String msg) { req.getSession().setAttribute("flashOk", msg); }
    private void err(HttpServletRequest req, String msg) { req.getSession().setAttribute("flashErr", msg); }
    private String trim(String s) { return s == null ? "" : s.trim(); }
}
