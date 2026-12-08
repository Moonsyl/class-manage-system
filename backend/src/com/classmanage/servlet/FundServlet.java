package com.classmanage.servlet;

import com.classmanage.dao.FundDao;
import com.classmanage.model.Fund;
import com.classmanage.model.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/** 班费管理：收支登记、余额统计（含金额与余额校验） */
public class FundServlet extends BaseServlet {

    private final FundDao dao = new FundDao();

    public String index(HttpServletRequest req, HttpServletResponse resp) {
        List<Fund> funds = dao.findAll();

        // 统计总收入 / 总支出 / 当前余额
        double income = 0, expense = 0;
        for (Fund f : funds) {
            if ("收入".equals(f.getType())) income += f.getAmount();
            else expense += f.getAmount();
        }
        req.setAttribute("funds", funds);
        req.setAttribute("income", income);
        req.setAttribute("expense", expense);
        req.setAttribute("balance", income - expense);
        return "/fund.jsp";
    }

    /** 登记一笔收支（仅管理员，含合法性校验） */
    public String add(HttpServletRequest req, HttpServletResponse resp) throws java.io.IOException {
        User user = (User) req.getSession().getAttribute("loginUser");
        // 管理员与班委均可登记班费收支（生活委员负责班费管理），学生仅可查看
        if (user == null || !(user.isAdmin() || user.isCommittee())) {
            return "redirect:fund?method=index";
        }

        String fDate = trim(req.getParameter("fDate"));
        String type  = trim(req.getParameter("type"));
        String item  = trim(req.getParameter("item"));
        String amtStr = trim(req.getParameter("amount"));
        String err = null;
        double amount = 0;

        // 1. 校验日期
        if (fDate == null || !fDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            err = "请选择正确的收支日期";
        }
        // 2. 校验类型
        if (err == null && !"收入".equals(type) && !"支出".equals(type)) {
            err = "类型只能是「收入」或「支出」";
        }
        // 3. 校验金额（必须为正数）
        if (err == null) {
            try {
                amount = Double.parseDouble(amtStr);
                if (amount <= 0) err = "金额必须大于 0";
                else if (amount > 9999999) err = "金额过大，请核对后重新填写";
            } catch (Exception e) {
                err = "金额格式不正确，请填写数字";
            }
        }
        // 4. 校验用途
        if (err == null && (item == null || item.isEmpty())) {
            err = "请填写来源 / 用途";
        }
        // 5. 校验经手人：可以不填，但填了必须是已存在的班级成员（后端二次校验，防伪造提交）
        String handlerNo = trim(req.getParameter("handlerNo"));
        if (err == null && handlerNo != null && !handlerNo.isEmpty()
                && !com.classmanage.service.PersonService.exists(handlerNo)) {
            err = "经手人必须是已存在的班级成员：学号 " + handlerNo + " 不存在";
        }
        // 6. 校验余额：支出金额不能超过当前余额，避免出现负余额
        if (err == null && "支出".equals(type)) {
            double bal = dao.balance();
            if (amount > bal + 0.0001) {
                err = "余额不足：当前余额 ￥" + String.format("%.2f", bal)
                        + "，本次支出 ￥" + String.format("%.2f", amount);
            }
        }

        if (err != null) {
            req.getSession().setAttribute("flashErr", err);
            return "redirect:fund?method=index";
        }

        Fund f = new Fund();
        f.setFDate(fDate);
        f.setType(type);
        f.setAmount(amount);
        f.setItem(item);
        f.setHandlerNo(handlerNo == null || handlerNo.isEmpty() ? null : handlerNo);
        String remark = trim(req.getParameter("remark"));
        f.setRemark(remark == null || remark.isEmpty() ? null : remark);
        dao.insert(f);
        req.getSession().setAttribute("flashOk", "登记成功");
        return "redirect:fund?method=index";
    }

    /** 删除记录（管理员与班委均可） */
    public String delete(HttpServletRequest req, HttpServletResponse resp) throws java.io.IOException {
        User user = (User) req.getSession().getAttribute("loginUser");
        if (user != null && (user.isAdmin() || user.isCommittee())) {
            dao.delete(Integer.parseInt(req.getParameter("id")));
            req.getSession().setAttribute("flashOk", "已删除该条记录");
        }
        return "redirect:fund?method=index";
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
