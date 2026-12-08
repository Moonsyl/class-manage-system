<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>登录 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<div id="loginPage">
  <div class="login-card">
    <div class="logo">🎓</div>
    <h1>高校班级管理系统</h1>
    <p class="sub">Class Management System · 2026 课程设计</p>
    <%-- 登录失败提示 --%>
    <%
      Object err = request.getAttribute("error");
      if (err != null) {
        out.println("<div class='err'>❌ " + err + "</div>");
      }
    %>
    <form action="${pageContext.request.contextPath}/login" method="post">
      <input type="hidden" name="method" value="doLogin">
      <div class="field"><label>账号（管理员账号或学号）</label>
        <input name="username" placeholder="admin / 20250201" required></div>
      <div class="field"><label>密码</label>
        <input name="password" type="password" placeholder="请输入密码" required></div>
      <button class="btn-login" type="submit">登 录</button>
    </form>
    <div class="hint">
      管理员：admin / 123456<br>
      班委 / 学生：班级学号 / 123456（如 20250201，初始密码登录后可在左下角 🔑 修改）
    </div>
  </div>
</div>
</body>
</html>
