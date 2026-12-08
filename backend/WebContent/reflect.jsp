<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>反射机制测试页 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  String className = (String) request.getAttribute("className");
  String methodName = (String) request.getAttribute("methodName");
  String arg = (String) request.getAttribute("arg");
  String methods = (String) request.getAttribute("methods");
  String result = (String) request.getAttribute("result");
%>
  <div class="topbar"><h2>🧪 反射机制测试页</h2></div>

  <div class="card">
    <h3>设计思路说明</h3>
    <p style="font-size:13.5px;line-height:2;color:#374151">
      本系统通过 <b>Java 反射机制</b> 实现"将字符串作为函数名调用"：<br>
      1️⃣ <b>Servlet 方法分发</b> — 所有请求携带 <code class="inline">method=方法名</code> 参数，
      <code class="inline">BaseServlet.service()</code> 中使用
      <code class="inline">this.getClass().getDeclaredMethod(方法名字符串, 参数类型)</code> 找到方法，
      再 <code class="inline">method.invoke(this, request, response)</code> 执行。
      例如访问 <code class="inline">/person?method=delete</code> 就是按字符串调用 PersonServlet 的 delete 方法。<br>
      2️⃣ <b>通用反射工具类</b> — <code class="inline">ReflectUtil.invoke(类名字符串, 方法名字符串, 参数)</code>
      可动态加载任意类并调用其方法，下面即可在线测试。
    </p>
  </div>

  <div class="card">
    <h3>在线测试</h3>
    <form method="get" action="${pageContext.request.contextPath}/reflect" class="toolbar">
      <input type="hidden" name="method" value="reflect">
      <input name="class" value="<%= className == null ? "com.classmanage.service.PersonService" : className %>"
             placeholder="类全名" style="width:320px">
      <input name="fn" placeholder="方法名字符串，如 count / greet" value="<%= methodName == null ? "" : methodName %>" style="width:220px">
      <input name="arg" placeholder="方法参数（可选），如 张明" value="<%= arg == null ? "" : arg %>" style="width:220px">
      <button class="btn btn-pri" type="submit">▶ 反射调用</button>
    </form>
    <% if (methods != null) { %>
      <p style="font-size:12.5px;color:var(--text-2);margin-top:4px">该类的 public 方法（反射获取）：
        <code class="inline"><%= methods.replace("\n", "  ") %></code></p>
    <% } %>
    <% if (result != null) { %>
      <div class="result-box"><b>调用结果：</b>
<%= result %></div>
    <% } %>
    <p style="font-size:12.5px;color:var(--text-2);margin-top:14px">
      测试示例：类名 <code class="inline">com.classmanage.service.PersonService</code>，
      方法 <code class="inline">greet</code>，参数 <code class="inline">张明</code> → 返回反射调用结果；
      方法 <code class="inline">count</code>（无参）→ 返回班级人数。
    </p>
  </div>
</main>
</body>
</html>
