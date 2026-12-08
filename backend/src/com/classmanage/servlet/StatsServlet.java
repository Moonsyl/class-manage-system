package com.classmanage.servlet;

import com.classmanage.service.StatsService;
import com.classmanage.util.ReflectUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 查询统计 Servlet，同时提供【反射机制测试页】。
 */
public class StatsServlet extends BaseServlet {

    private final StatsService service = new StatsService();

    /** 统计页 */
    public String index(HttpServletRequest req, HttpServletResponse resp) {
        String from = req.getParameter("from");
        String to = req.getParameter("to");

        // 把统计结果放入 request（Map<字符串,次数> 由 HashMap 统计得到）
        req.setAttribute("byType", sortDesc(service.countActivityByType(from, to)));
        req.setAttribute("byDuty", sortDesc(service.countDutyByPerson(from, to)));
        req.setAttribute("byMonth", service.countActivityByMonth(from, to));
        req.setAttribute("byMsg", sortDesc(service.countMessageByAuthor(from, to)));
        req.setAttribute("from", from);
        req.setAttribute("to", to);
        return "/stats.jsp";
    }

    /**
     * 【反射测试页】reflect?class=xxx&method=xxx&arg=xxx
     * 演示"将字符串作为函数名调用"：
     *   示例1: class=com.classmanage.service.PersonService&method=greet&arg=张明
     *   示例2: class=com.classmanage.service.PersonService&method=count
     */
    public String reflect(HttpServletRequest req, HttpServletResponse resp) {
        String className = req.getParameter("class");
        String methodName = req.getParameter("fn");
        String arg = req.getParameter("arg");

        req.setAttribute("className", className);
        req.setAttribute("methodName", methodName);
        req.setAttribute("arg", arg);
        try {
            Object result;
            if (className == null || className.isEmpty()) {
                req.setAttribute("methods", "请输入类全名，如 com.classmanage.service.PersonService");
            } else {
                req.setAttribute("methods", ReflectUtil.listMethods(className));
                if (methodName != null && !methodName.isEmpty()) {
                    result = (arg != null && !arg.isEmpty())
                            ? ReflectUtil.invoke(className, methodName, arg)
                            : ReflectUtil.invoke(className, methodName);
                    req.setAttribute("result", String.valueOf(result));
                }
            }
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            req.setAttribute("result", "调用失败: " + cause.getMessage());
        }
        return "/reflect.jsp";
    }

    /** HashMap 统计结果按次数降序排序，取前 8 */
    private Map<String, Integer> sortDesc(Map<String, Integer> map) {
        return map.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(8)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }
}
