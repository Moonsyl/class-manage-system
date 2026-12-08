<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.classmanage.model.*" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>班费管理 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  List<Fund> funds = (List<Fund>) request.getAttribute("funds");
  double income = (Double) request.getAttribute("income");
  double expense = (Double) request.getAttribute("expense");
  double balance = (Double) request.getAttribute("balance");
  String flashErr = (String) session.getAttribute("flashErr");
  String flashOk  = (String) session.getAttribute("flashOk");
  if (flashErr != null) session.removeAttribute("flashErr");
  if (flashOk  != null) session.removeAttribute("flashOk");
  // 管理员与班委可登记班费收支，学生仅可查看
  boolean canManageFund = isAdmin || (loginUser != null && loginUser.isCommittee());
%>
  <div class="topbar"><h2>💰 班费管理</h2></div>

  <% if (flashErr != null) { %><div class="err">⚠️ <%= flashErr %></div><% } %>
  <% if (flashOk  != null) { %><div class="ok">✅ <%= flashOk %></div><% } %>

  <div class="stats">
    <div class="stat"><b style="color:#16a34a">￥<%= String.format("%.2f", income) %></b><span>总收入</span></div>
    <div class="stat"><b style="color:#dc2626">￥<%= String.format("%.2f", expense) %></b><span>总支出</span></div>
    <div class="stat"><b style="color:<%= balance < 0 ? "#dc2626" : "#2563eb" %>">￥<%= String.format("%.2f", balance) %></b><span>当前余额</span></div>
  </div>

  <% if (canManageFund) { %>
  <div class="card">
    <h3>登记收支 <span class="hint" style="font-weight:400">当前可用余额 ￥<%= String.format("%.2f", balance) %>，支出金额不能超过余额</span></h3>
    <form action="${pageContext.request.contextPath}/fund" method="post" style="display:flex;flex-wrap:wrap;gap:12px;align-items:flex-end">
      <input type="hidden" name="method" value="add">
      <div class="field" style="margin:0"><label>日期</label><input type="date" name="fDate" required></div>
      <div class="field" style="margin:0"><label>类型</label>
        <select name="type" id="fundType" onchange="syncMax()" required><option>收入</option><option>支出</option></select></div>
      <div class="field" style="margin:0"><label>金额（元）</label><input type="number" name="amount" id="fundAmount" step="0.01" min="0.01" max="9999999" placeholder="0.00" required></div>
      <div class="field" style="margin:0;flex:1;min-width:180px"><label>来源 / 用途</label><input name="item" maxlength="100" placeholder="如：班费收缴、活动奖品" required></div>
      <div class="field" style="margin:0"><label>经手人（选填，仅限班级成员）</label>
        <select name="handlerNo">
          <option value="">— 不指定 —</option>
        <% for (com.classmanage.model.Person p : com.classmanage.service.PersonService.all()) { %>
          <option value="<%= p.getStudentNo() %>"><%= p.getName() %>（<%= p.getStudentNo() %>）</option>
        <% } %>
        </select></div>
      <div class="field" style="margin:0;flex:1;min-width:150px"><label>备注</label><input name="remark" maxlength="200" placeholder="选填"></div>
      <button class="btn btn-pri" type="submit">＋ 登记</button>
    </form>
  </div>
  <% } %>

  <div class="card"><h3>收支明细</h3>
    <table>
      <tr><th>日期</th><th>类型</th><th>金额</th><th>余额</th><th>来源 / 用途</th><th>经手人</th><th>备注</th><th>操作</th></tr>
      <% if (funds == null || funds.isEmpty()) { %>
        <tr><td colspan="8"><div class="empty">暂无收支记录</div></td></tr>
      <% }
      double running = 0;
      for (Fund f : funds) {
        boolean isIn = "收入".equals(f.getType());
        running += isIn ? f.getAmount() : -f.getAmount(); %>
      <tr>
        <td><%= f.getFDate() %></td>
        <td><span class="tag <%= isIn ? "green" : "red" %>"><%= f.getType() %></span></td>
        <td><b style="color:<%= isIn ? "#16a34a" : "#dc2626" %>"><%= isIn ? "+" : "-" %><%= String.format("%.2f", f.getAmount()) %></b></td>
        <td style="color:<%= running < 0 ? "#dc2626" : "#64748b" %>"><%= String.format("%.2f", running) %></td>
        <td><%= f.getItem() %></td>
        <td><%= f.getHandlerNo() != null ? com.classmanage.service.PersonService.nameOf(f.getHandlerNo()) : "—" %></td>
        <td><%= f.getRemark() != null ? f.getRemark() : "—" %></td>
        <td><% if (canManageFund) { %>
          <a class="btn btn-danger btn-sm" href="${pageContext.request.contextPath}/fund?method=delete&id=<%= f.getId() %>"
             onclick="return confirm('确定删除该记录吗？')">删除</a>
        <% } else { %>—<% } %></td>
      </tr>
      <% } %>
    </table>
  </div>

<script>
var BALANCE = <%= String.format("%.2f", balance) %>;
function syncMax() {
  var t = document.getElementById('fundType'), a = document.getElementById('fundAmount');
  if (t.value === '支出') { a.max = BALANCE > 0 ? BALANCE.toFixed(2) : '0'; }
  else { a.max = '9999999'; }
}
syncMax();
</script>
</main>
</body>
</html>
