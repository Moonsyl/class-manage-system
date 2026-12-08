package com.classmanage.servlet;

import com.classmanage.model.Person;
import com.classmanage.service.PersonService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 班级人员管理（方法均由 BaseServlet 反射分发） */
public class PersonServlet extends BaseServlet {

    private final PersonService service = new PersonService();

    public String index(HttpServletRequest req, HttpServletResponse resp) {
        req.setAttribute("persons", service.all());
        return "/persons.jsp";
    }

    public String search(HttpServletRequest req, HttpServletResponse resp) {
        req.setAttribute("persons", service.search(
                req.getParameter("keyword"), req.getParameter("gender"), req.getParameter("status")));
        return "/persons.jsp";
    }

    public String add(HttpServletRequest req, HttpServletResponse resp) {
        if (denyIfNotAdmin(req)) return "redirect:person?method=index";
        Person p = formToPerson(req);
        if (p.getStudentNo() != null && !p.getStudentNo().isEmpty()) {
            service.add(p);
        }
        return "redirect:person?method=index";
    }

    public String update(HttpServletRequest req, HttpServletResponse resp) {
        if (denyIfNotAdmin(req)) return "redirect:person?method=index";
        service.update(formToPerson(req));
        return "redirect:person?method=index";
    }

    public String delete(HttpServletRequest req, HttpServletResponse resp) {
        if (denyIfNotAdmin(req)) return "redirect:person?method=index";
        service.remove(req.getParameter("no"));
        return "redirect:person?method=index";
    }

    private Person formToPerson(HttpServletRequest req) {
        Person p = new Person();
        p.setStudentNo(req.getParameter("studentNo"));
        p.setName(req.getParameter("name"));
        p.setGender(req.getParameter("gender"));
        p.setDorm(req.getParameter("dorm"));
        p.setPhone(req.getParameter("phone"));
        p.setStatus(req.getParameter("status") == null ? "在读" : req.getParameter("status"));
        return p;
    }
}
