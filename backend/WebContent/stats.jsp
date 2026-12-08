<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>查询与统计 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  Map<String, Integer> byType = (Map<String, Integer>) request.getAttribute("byType");
  Map<String, Integer> byDuty = (Map<String, Integer>) request.getAttribute("byDuty");
  Map<String, Integer> byMonth = (Map<String, Integer>) request.getAttribute("byMonth");
  Map<String, Integer> byMsg = (Map<String, Integer>) request.getAttribute("byMsg");
  String from = (String) request.getAttribute("from");
  String to = (String) request.getAttribute("to");
%>
  <div class="topbar"><h2>📈 查询与统计</h2></div>

  <div class="card">
    <h3>按时间段查询统计</h3>
    <div class="toolbar">
      <form method="get" action="${pageContext.request.contextPath}/stats" style="display:flex;gap:10px;align-items:center;flex-wrap:wrap">
        <input type="hidden" name="method" value="index">
        <input type="date" name="from" value="<%= from == null ? "" : from %>">
        <span style="color:var(--text-2)">至</span>
        <input type="date" name="to" value="<%= to == null ? "" : to %>">
        <button class="btn btn-pri btn-sm" type="submit">查询统计</button>
        <a class="btn btn-ghost btn-sm" href="${pageContext.request.contextPath}/stats?method=index">全部</a>
      </form>
    </div>

    <div class="grid2">
      <div class="card" style="box-shadow:none;border:1px solid var(--border);margin-bottom:0">
        <h3>各类型活动数量（HashMap&lt;类型,场次&gt;）</h3>
        <% if (byType == null || byType.isEmpty()) { %><div class="empty">暂无数据</div><% } %>
        <% int max = 1; for (Map.Entry<String,Integer> e : byType.entrySet()) max = Math.max(max, e.getValue()); %>
        <% for (Map.Entry<String,Integer> e : byType.entrySet()) { %>
          <div class="bar-row"><span class="lbl"><%= e.getKey() %></span>
            <div class="bar-track"><div class="bar-fill" style="width:<%= e.getValue() * 100 / max %>%"></div></div>
            <span class="num"><%= e.getValue() %>场</span></div>
        <% } %>
      </div>
      <div class="card" style="box-shadow:none;border:1px solid var(--border);margin-bottom:0">
        <h3>值日次数排行 TOP 8（HashMap&lt;姓名,次数&gt;）</h3>
        <% if (byDuty == null || byDuty.isEmpty()) { %><div class="empty">暂无数据</div><% } %>
        <% int max2 = 1; for (Map.Entry<String,Integer> e : byDuty.entrySet()) max2 = Math.max(max2, e.getValue()); %>
        <% for (Map.Entry<String,Integer> e : byDuty.entrySet()) { %>
          <div class="bar-row"><span class="lbl"><%= e.getKey() %></span>
            <div class="bar-track"><div class="bar-fill" style="width:<%= e.getValue() * 100 / max2 %>%"></div></div>
            <span class="num"><%= e.getValue() %>次</span></div>
        <% } %>
      </div>
    </div>
    <div class="grid2" style="margin-top:20px">
      <div class="card" style="box-shadow:none;border:1px solid var(--border);margin-bottom:0">
        <h3>月度活动趋势（TreeMap&lt;月份,场次&gt;）</h3>
        <% if (byMonth == null || byMonth.isEmpty()) { %><div class="empty">暂无数据</div><% } %>
        <% int max3 = 1; for (Map.Entry<String,Integer> e : byMonth.entrySet()) max3 = Math.max(max3, e.getValue()); %>
        <% for (Map.Entry<String,Integer> e : byMonth.entrySet()) { %>
          <div class="bar-row"><span class="lbl"><%= e.getKey() %></span>
            <div class="bar-track"><div class="bar-fill" style="width:<%= e.getValue() * 100 / max3 %>%"></div></div>
            <span class="num"><%= e.getValue() %>场</span></div>
        <% } %>
      </div>
      <div class="card" style="box-shadow:none;border:1px solid var(--border);margin-bottom:0">
        <h3>留言活跃榜 TOP 8（HashMap&lt;留言人,条数&gt;）</h3>
        <% if (byMsg == null || byMsg.isEmpty()) { %><div class="empty">暂无数据</div><% } %>
        <% int max4 = 1; for (Map.Entry<String,Integer> e : byMsg.entrySet()) max4 = Math.max(max4, e.getValue()); %>
        <% for (Map.Entry<String,Integer> e : byMsg.entrySet()) { %>
          <div class="bar-row"><span class="lbl"><%= e.getKey() %></span>
            <div class="bar-track"><div class="bar-fill" style="width:<%= e.getValue() * 100 / max4 %>%"></div></div>
            <span class="num"><%= e.getValue() %>条</span></div>
        <% } %>
      </div>
    </div>
  </div>
</main>
</body>
</html>
