<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.classmanage.model.*, com.classmanage.dao.*" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>班级活动记录 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  List<Activity> activities = (List<Activity>) request.getAttribute("activities");
  String from = (String) request.getAttribute("from");
  String to = (String) request.getAttribute("to");
  String type = (String) request.getAttribute("type");
  String[] types = {"文体活动","学习活动","志愿服务","主题班会","其他"};
%>
  <div class="topbar"><h2>🎈 班级活动记录</h2></div>

  <%
    String flashErr = (String) session.getAttribute("flashErr");
    String flashOk  = (String) session.getAttribute("flashOk");
    if (flashErr != null) session.removeAttribute("flashErr");
    if (flashOk  != null) session.removeAttribute("flashOk");
  %>
  <% if (flashErr != null) { %><div class="err">⚠️ <%= flashErr %></div><% } %>
  <% if (flashOk  != null) { %><div class="ok">✅ <%= flashOk %></div><% } %>

  <div class="card">
    <div class="toolbar">
      <form method="get" action="${pageContext.request.contextPath}/activity" style="display:flex;gap:10px;align-items:center;flex-wrap:wrap">
        <input type="hidden" name="method" value="index">
        <input type="date" name="from" value="<%= from == null ? "" : from %>">
        <span style="color:var(--text-2)">至</span>
        <input type="date" name="to" value="<%= to == null ? "" : to %>">
        <select name="type">
          <option value="">全部类型</option>
          <% for (String t : types) { %>
            <option <%= t.equals(type) ? "selected" : "" %>><%= t %></option>
          <% } %>
        </select>
        <button class="btn btn-ghost btn-sm" type="submit">按时间段查询</button>
        <a class="btn btn-ghost btn-sm" href="${pageContext.request.contextPath}/activity?method=index">清除筛选</a>
      </form>
      <span style="flex:1"></span>
      <% if (isAdmin) { %>
      <button class="btn btn-pri" type="button" onclick="showModal()">＋ 记录新活动</button>
      <% } %>
    </div>
    <table>
      <thead><tr><th>日期</th><th>活动名称</th><th>类型</th><th>地点</th><th>参与人数</th><th>简介</th>
        <% if (isAdmin) { %><th style="width:130px">操作</th><% } %></tr></thead>
      <tbody>
      <% if (activities == null || activities.isEmpty()) { %>
        <tr><td colspan="7" class="empty">该时间段暂无活动记录</td></tr>
      <% } for (Activity a : activities) { %>
        <tr>
          <td><b><%= a.getActDate() %></b></td>
          <td><b><%= a.getTitle() %></b></td>
          <td><span class="tag purple"><%= a.getType() %></span></td>
          <td><%= a.getLocation() %></td>
          <td><%= a.getJoinCount() %> 人</td>
          <td style="color:var(--text-2);max-width:220px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis"><%= a.getDescription() %></td>
          <% if (isAdmin) { %>
          <td>
            <button class="btn btn-warn btn-sm" onclick='editAct(<%= a.getId() %>,"<%= a.getActDate() %>","<%= a.getTitle() %>","<%= a.getType() %>","<%= a.getLocation() %>",<%= a.getJoinCount() %>,"<%= a.getDescription() %>")'>编辑</button>
            <a class="btn btn-danger btn-sm" href="${pageContext.request.contextPath}/activity?method=delete&id=<%= a.getId() %>"
               onclick="return confirm('确定删除该活动记录吗？')">删除</a>
          </td>
          <% } %>
        </tr>
      <% } %>
      </tbody>
    </table>
  </div>
</main>

<div class="modal-mask" id="modalMask">
  <div class="modal">
    <h3 id="modalTitle">记录新活动</h3>
    <form action="${pageContext.request.contextPath}/activity" method="post" id="actForm">
      <input type="hidden" name="method" value="save">
      <input type="hidden" name="id" id="f_id">
      <div class="field"><label>活动日期</label><input type="date" name="actDate" id="f_date" required></div>
      <div class="field"><label>活动名称</label><input name="title" id="f_title" required></div>
      <div class="field"><label>类型</label>
        <select name="type" id="f_type"><% for (String t : types) { %><option><%= t %></option><% } %></select></div>
      <div class="field"><label>地点</label><input name="location" id="f_loc"></div>
      <div class="field"><label>参与人数（1~999）</label><input name="joinCount" type="number" id="f_count" value="1" min="1" max="999" required></div>
      <div class="field"><label>活动简介</label><textarea name="description" id="f_desc"></textarea></div>
      <div class="modal-foot">
        <button class="btn btn-ghost" type="button" onclick="closeModal()">取消</button>
        <button class="btn btn-pri" type="submit">保存</button>
      </div>
    </form>
  </div>
</div>
<script>
function showModal(){
  document.getElementById('modalTitle').textContent='记录新活动';
  document.getElementById('actForm').reset();
  document.getElementById('f_id').value='';
  document.getElementById('f_date').value=new Date().toISOString().slice(0,10);
  document.getElementById('modalMask').classList.add('show');
}
function editAct(id,date,title,type,loc,count,desc){
  document.getElementById('modalTitle').textContent='编辑活动记录';
  f_id.value=id; f_date.value=date; f_title.value=title; f_type.value=type;
  f_loc.value=loc; f_count.value=count; f_desc.value=desc;
  document.getElementById('modalMask').classList.add('show');
}
function closeModal(){document.getElementById('modalMask').classList.remove('show')}
</script>
</body>
</html>
