package com.classmanage.servlet;

import com.classmanage.dao.ActivityDao;
import com.classmanage.model.Activity;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 班级活动记录管理 */
public class ActivityServlet extends BaseServlet {

    private final ActivityDao dao = new ActivityDao();

    public String index(HttpServletRequest req, HttpServletResponse resp) {
        String from = req.getParameter("from");
        String to = req.getParameter("to");
        String type = req.getParameter("type");
        req.setAttribute("activities", dao.findByRange(from, to, type));
        req.setAttribute("from", from);
        req.setAttribute("to", to);
        req.setAttribute("type", type);
        return "/activity.jsp";
    }

    public String save(HttpServletRequest req, HttpServletResponse resp) {
        if (denyIfNotAdmin(req)) return "redirect:activity?method=index";

        String actDate = req.getParameter("actDate");
        String title = req.getParameter("title") == null ? "" : req.getParameter("title").trim();
        String location = req.getParameter("location") == null ? "" : req.getParameter("location").trim();
        String count = req.getParameter("joinCount");

        // 日期格式校验
        boolean dateOk = false;
        if (actDate != null && !actDate.trim().isEmpty()) {
            try { java.time.LocalDate.parse(actDate.trim()); dateOk = true; } catch (Exception ignored) {}
        }
        if (!dateOk) {
            req.getSession().setAttribute("flashErr", "请选择正确的活动日期");
            return "redirect:activity?method=index";
        }
        if (title.isEmpty()) {
            req.getSession().setAttribute("flashErr", "请填写活动名称");
            return "redirect:activity?method=index";
        }
        // 参与人数必须是 1~999 的正整数（不接受负数、0 和非数字）
        int joinCount = 0;
        boolean countOk = false;
        if (count != null) {
            try {
                joinCount = Integer.parseInt(count.trim());
                countOk = joinCount >= 1 && joinCount <= 999;
            } catch (NumberFormatException ignored) {}
        }
        if (!countOk) {
            req.getSession().setAttribute("flashErr", "参与人数必须是 1~999 的正整数，不能为负数或 0");
            return "redirect:activity?method=index";
        }

        Activity a = new Activity();
        a.setActDate(actDate.trim());
        a.setTitle(title);
        a.setType(req.getParameter("type"));
        a.setLocation(location);
        a.setJoinCount(joinCount);
        a.setDescription(req.getParameter("description"));
        String id = req.getParameter("id");
        if (id != null && !id.isEmpty()) {
            a.setId(Integer.parseInt(id));
            dao.update(a);
        } else {
            dao.insert(a);
        }
        req.getSession().setAttribute("flashOk", "活动记录已保存");
        return "redirect:activity?method=index";
    }

    public String delete(HttpServletRequest req, HttpServletResponse resp) {
        if (denyIfNotAdmin(req)) return "redirect:activity?method=index";
        dao.delete(Integer.parseInt(req.getParameter("id")));
        return "redirect:activity?method=index";
    }
}
