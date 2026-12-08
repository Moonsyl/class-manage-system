<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.classmanage.model.*" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>荣誉记录 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  List<Honor> honors = (List<Honor>) request.getAttribute("honors");
  List<Person> persons = com.classmanage.service.PersonService.all();
  Map<String,String> nameMap = new HashMap<>();
  for (Person p : persons) nameMap.put(p.getStudentNo(), p.getName());
  String flashErr = (String) session.getAttribute("flashErr");
  String flashOk  = (String) session.getAttribute("flashOk");
  if (flashErr != null) session.removeAttribute("flashErr");
  if (flashOk  != null) session.removeAttribute("flashOk");
%>
  <div class="topbar"><h2>🏆 荣誉记录</h2></div>

  <% if (flashErr != null) { %><div class="err">⚠️ <%= flashErr %></div><% } %>
  <% if (flashOk  != null) { %><div class="ok">✅ <%= flashOk %></div><% } %>

  <% if (isAdmin) { %>
  <div class="card">
    <h3>登记荣誉</h3>
    <form action="${pageContext.request.contextPath}/honor" method="post" style="display:flex;flex-wrap:wrap;gap:12px;align-items:flex-end">
      <input type="hidden" name="method" value="add">
      <div class="field" style="margin:0"><label>获得者</label>
        <select name="studentNo" required>
          <% for (Person p : persons) { %>
            <option value="<%= p.getStudentNo() %>"><%= p.getStudentNo() %> <%= p.getName() %></option>
          <% } %>
        </select></div>
      <div class="field" style="margin:0"><label>类型</label>
        <select name="type" required>
          <option>奖学金</option><option>竞赛获奖</option><option>荣誉称号</option><option>通报表扬</option>
        </select></div>
      <div class="field" style="margin:0;flex:1;min-width:180px"><label>荣誉名称</label><input name="title" maxlength="100" placeholder="如：蓝桥杯省赛二等奖" required></div>
      <div class="field" style="margin:0"><label>级别</label>
        <select name="level" required>
          <option>班级</option><option>院级</option><option selected>校级</option><option>省级</option><option>国家级</option>
        </select></div>
      <div class="field" style="margin:0"><label>获得日期</label><input type="date" name="hDate" required></div>
      <div class="field" style="margin:0;flex:1;min-width:150px"><label>说明</label><input name="description" maxlength="200" placeholder="选填"></div>
      <button class="btn btn-pri" type="submit">＋ 登记</button>
    </form>
  </div>
  <% } %>

  <div class="card"><h3>荣誉墙</h3>
    <table>
      <tr><th>获得者</th><th>类型</th><th>荣誉名称</th><th>级别</th><th>日期</th><th>说明</th><th>操作</th></tr>
      <% if (honors == null || honors.isEmpty()) { %>
        <tr><td colspan="7"><div class="empty">暂无荣誉记录，为班级争光的机会来了！</div></td></tr>
      <% } for (Honor h : honors) {
        String lvColor = "国家级".equals(h.getLevel()) ? "red" : ("省级".equals(h.getLevel()) ? "orange" : ("校级".equals(h.getLevel()) ? "blue" : "purple")); %>
      <tr>
        <td><b><%= nameMap.getOrDefault(h.getStudentNo(), h.getStudentNo()) %></b></td>
        <td><span class="tag blue"><%= h.getType() %></span></td>
        <td><%= h.getTitle() %></td>
        <td><span class="tag <%= lvColor %>"><%= h.getLevel() %></span></td>
        <td><%= h.getHDate() %></td>
        <td><%= h.getDescription() != null ? h.getDescription() : "—" %></td>
        <td><% if (isAdmin) { %>
          <a class="btn btn-danger btn-sm" href="${pageContext.request.contextPath}/honor?method=delete&id=<%= h.getId() %>"
             onclick="return confirm('确定删除该荣誉记录吗？')">删除</a>
        <% } else { %>—<% } %></td>
      </tr>
      <% } %>
    </table>
  </div>
</main>
</body>
</html>
