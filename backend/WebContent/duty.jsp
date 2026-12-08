<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.classmanage.model.*, com.classmanage.dao.*" %>
<%@ page import="java.util.*, java.text.SimpleDateFormat" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>值日安排管理 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  List<Duty> duties = (List<Duty>) request.getAttribute("duties");
  String from = (String) request.getAttribute("from");
  String to = (String) request.getAttribute("to");
%>
  <div class="topbar"><h2>🧹 值日安排管理</h2></div>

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
      <form method="get" action="${pageContext.request.contextPath}/duty" style="display:flex;gap:10px;align-items:center;flex-wrap:wrap">
        <input type="hidden" name="method" value="index">
        <input type="date" name="from" value="<%= from == null ? "" : from %>">
        <span style="color:var(--text-2)">至</span>
        <input type="date" name="to" value="<%= to == null ? "" : to %>">
        <button class="btn btn-ghost btn-sm" type="submit">按时间段查询</button>
        <a class="btn btn-ghost btn-sm" href="${pageContext.request.contextPath}/duty?method=index">清除筛选</a>
      </form>
      <span style="flex:1"></span>
      <% if (isAdmin) { %>
      <button class="btn btn-pri" type="button" onclick="showModal()">＋ 新增值日安排</button>
      <% } %>
    </div>
    <table>
      <thead><tr><th>日期</th><th>星期</th><th>值日人员</th><th>任务内容</th>
        <% if (isAdmin) { %><th style="width:130px">操作</th><% } %></tr></thead>
      <tbody>
      <% if (duties == null || duties.isEmpty()) { %>
        <tr><td colspan="5" class="empty">该时间段暂无值日安排</td></tr>
      <% } for (Duty d : duties) { %>
        <tr>
          <td><b><%= d.getDutyDate() %></b></td>
          <td>周<%= "日一二三四五六".charAt(java.time.LocalDate.parse(d.getDutyDate()).getDayOfWeek().getValue() % 7) %></td>
          <td><% for (String p : d.getPersons().split("[、,，]")) { %>
              <span class="tag blue" style="margin-right:5px"><%= p.trim() %></span>
            <% } %></td>
          <td style="color:var(--text-2)"><%= d.getTask() %></td>
          <% if (isAdmin) { %>
          <td>
            <button class="btn btn-warn btn-sm" onclick='editDuty(<%= d.getId() %>,"<%= d.getDutyDate() %>","<%= d.getPersons() %>","<%= d.getTask() %>")'>编辑</button>
            <a class="btn btn-danger btn-sm" href="${pageContext.request.contextPath}/duty?method=delete&id=<%= d.getId() %>"
               onclick="return confirm('确定删除该值日安排吗？')">删除</a>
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
    <h3 id="modalTitle">新增值日安排</h3>
    <form action="${pageContext.request.contextPath}/duty" method="post" id="dutyForm" onsubmit="return checkStu()">
      <input type="hidden" name="method" value="save">
      <input type="hidden" name="id" id="f_id">
      <div class="field"><label>日期</label><input type="date" name="dutyDate" id="f_date" required></div>
      <div class="field"><label>值日人员（从班级成员中勾选，可多选）</label>
        <div style="display:flex;flex-wrap:wrap;gap:6px 18px;max-height:150px;overflow:auto;border:1px solid var(--line,#e2e8f0);border-radius:8px;padding:10px">
        <% for (com.classmanage.model.Person p : com.classmanage.service.PersonService.all()) { %>
          <label style="display:flex;align-items:center;gap:5px;cursor:pointer">
            <input type="checkbox" name="stuNo" value="<%= p.getStudentNo() %>">
            <%= p.getName() %> <span style="color:var(--text-2);font-size:12px"><%= p.getStudentNo() %></span>
          </label>
        <% } %>
        </div>
      </div>
      <div class="field"><label>任务内容</label>
        <textarea name="task" id="f_task">教室清扫、垃圾清理、黑板擦拭</textarea></div>
      <div class="modal-foot">
        <button class="btn btn-ghost" type="button" onclick="closeModal()">取消</button>
        <button class="btn btn-pri" type="submit">保存</button>
      </div>
    </form>
  </div>
</div>
<script>
<%-- 姓名 → 学号 映射，编辑时把已存的姓名还原为勾选状态 --%>
var nameToNo = {
<% for (com.classmanage.model.Person p : com.classmanage.service.PersonService.all()) { %>
  "<%= p.getName() %>": "<%= p.getStudentNo() %>",
<% } %>
};
function setStuChecks(persons){
  var boxes = document.getElementsByName('stuNo');
  for (var i = 0; i < boxes.length; i++) boxes[i].checked = false;
  if (!persons) return;
  persons.split(/[、,，]/).forEach(function(n){
    n = n.trim();
    var no = nameToNo[n];
    if (no) {
      for (var i = 0; i < boxes.length; i++) if (boxes[i].value === no) { boxes[i].checked = true; break; }
    }
  });
}
function checkStu(){
  var boxes = document.getElementsByName('stuNo');
  var any = false;
  for (var i = 0; i < boxes.length; i++) if (boxes[i].checked) { any = true; break; }
  if (!any) { alert('请至少勾选一名值日人员（只能从班级成员中选择）'); return false; }
  return true;
}
function showModal(){
  document.getElementById('modalTitle').textContent='新增值日安排';
  document.getElementById('dutyForm').reset();
  document.getElementById('f_id').value='';
  document.getElementById('f_date').value=new Date().toISOString().slice(0,10);
  document.getElementById('modalMask').classList.add('show');
}
function editDuty(id,date,persons,task){
  document.getElementById('modalTitle').textContent='编辑值日安排';
  f_id.value=id; f_date.value=date; setStuChecks(persons); f_task.value=task;
  document.getElementById('modalMask').classList.add('show');
}
function closeModal(){document.getElementById('modalMask').classList.remove('show')}
</script>
</body>
</html>
