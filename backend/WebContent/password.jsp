<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.classmanage.model.User" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>修改密码 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  String flashErr = (String) session.getAttribute("flashErr");
  String flashOk  = (String) session.getAttribute("flashOk");
  if (flashErr != null) session.removeAttribute("flashErr");
  if (flashOk  != null) session.removeAttribute("flashOk");
%>
  <div class="topbar"><h2>🔑 修改密码</h2></div>

  <% if (flashErr != null) { %><div class="err">⚠️ <%= flashErr %></div><% } %>
  <% if (flashOk  != null) { %><div class="ok">✅ <%= flashOk %></div><% } %>

  <div class="card" style="max-width:520px">
    <h3><%= loginUser.getRealName() %>（<%= loginUser.getUsername() %> · <%= loginUser.getRoleName() %>）
      <span class="hint" style="font-weight:400">每个账号只能修改自己的登录密码</span></h3>
    <form action="${pageContext.request.contextPath}/password" method="post">
      <input type="hidden" name="method" value="change">
      <div class="field"><label>当前密码</label>
        <input name="oldPassword" type="password" placeholder="请输入当前登录密码" required></div>
      <div class="field"><label>新密码（6~20 位）</label>
        <input name="newPassword" type="password" minlength="6" maxlength="20" placeholder="请输入新密码" required></div>
      <div class="field"><label>确认新密码</label>
        <input name="confirmPassword" type="password" minlength="6" maxlength="20" placeholder="请再次输入新密码" required></div>
      <button class="btn-login" type="submit">保存修改</button>
    </form>
    <% if (!isAdmin) { %>
    <div class="hint">提示：初始密码为 123456，首次登录后建议尽快修改。</div>
    <% } %>
  </div>
</main>
</body>
</html>
