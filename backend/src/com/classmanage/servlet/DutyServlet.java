package com.classmanage.servlet;

import com.classmanage.dao.DutyDao;
import com.classmanage.model.Duty;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/** 值日安排管理 */
public class DutyServlet extends BaseServlet {

    private final DutyDao dao = new DutyDao();

    public String index(HttpServletRequest req, HttpServletResponse resp) {
        String from = req.getParameter("from");
        String to = req.getParameter("to");
        List<Duty> list = (isEmpty(from) && isEmpty(to)) ? dao.findAll() : dao.findByRange(nz(from, "1970-01-01"), nz(to, "2999-12-31"));
        req.setAttribute("duties", list);
        req.setAttribute("from", from);
        req.setAttribute("to", to);
        return "/duty.jsp";
    }

    public String save(HttpServletRequest req, HttpServletResponse resp) {
        if (denyIfNotAdmin(req)) return "redirect:duty?method=index";

        String dutyDate = req.getParameter("dutyDate");
        String task = req.getParameter("task") == null ? "" : req.getParameter("task").trim();
        String[] stuNos = req.getParameterValues("stuNo");   // 勾选的值日学生学号

        // 1. 日期格式校验（非法日期会导致列表页解析星期失败）
        boolean dateOk = false;
        if (dutyDate != null && !dutyDate.trim().isEmpty()) {
            try { java.time.LocalDate.parse(dutyDate.trim()); dateOk = true; } catch (Exception ignored) {}
        }
        if (!dateOk) {
            req.getSession().setAttribute("flashErr", "请选择正确的值日日期");
            return "redirect:duty?method=index";
        }
        // 2. 值日人员必须从班级成员中勾选（后端二次校验学号真实存在）
        if (stuNos == null || stuNos.length == 0) {
            req.getSession().setAttribute("flashErr", "请至少勾选一名值日人员（只能从班级成员中选择）");
            return "redirect:duty?method=index";
        }
        StringBuilder persons = new StringBuilder();
        for (String no : stuNos) {
            if (!com.classmanage.service.PersonService.exists(no)) {
                req.getSession().setAttribute("flashErr", "值日人员必须是已存在的班级成员：学号 " + no + " 不存在");
                return "redirect:duty?method=index";
            }
            if (persons.length() > 0) persons.append("、");
            persons.append(com.classmanage.service.PersonService.nameOf(no));
        }
        // 3. 任务内容必填
        if (task.isEmpty()) {
            req.getSession().setAttribute("flashErr", "请填写任务内容");
            return "redirect:duty?method=index";
        }

        Duty d = new Duty();
        d.setDutyDate(dutyDate.trim());
        d.setPersons(persons.toString());
        d.setTask(task);
        String id = req.getParameter("id");
        if (id != null && !id.isEmpty()) {
            d.setId(Integer.parseInt(id));
            dao.update(d);
        } else {
            dao.insert(d);
        }
        req.getSession().setAttribute("flashOk", "值日安排已保存");
        return "redirect:duty?method=index";
    }

    public String delete(HttpServletRequest req, HttpServletResponse resp) {
        if (denyIfNotAdmin(req)) return "redirect:duty?method=index";
        dao.delete(Integer.parseInt(req.getParameter("id")));
        return "redirect:duty?method=index";
    }

    private boolean isEmpty(String s) { return s == null || s.trim().isEmpty(); }
    private String nz(String s, String def) { return isEmpty(s) ? def : s; }
}
