<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.classmanage.model.*" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>请假管理 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  List<Leave> leaves = (List<Leave>) request.getAttribute("leaves");
  // 管理员与班委均可审批请假，仅管理员可删除记录
  boolean canApprove = isAdmin || (loginUser != null && loginUser.isCommittee());
  List<Person> persons = com.classmanage.service.PersonService.all();
  Map<String,String> nameMap = new HashMap<>();
  for (Person p : persons) nameMap.put(p.getStudentNo(), p.getName());
  String flashErr = (String) session.getAttribute("flashErr");
  String flashOk  = (String) session.getAttribute("flashOk");
  if (flashErr != null) session.removeAttribute("flashErr");
  if (flashOk  != null) session.removeAttribute("flashOk");
%>
  <div class="topbar"><h2>📝 请假管理</h2></div>

  <% if (flashErr != null) { %><div class="err">⚠️ <%= flashErr %></div><% } %>
  <% if (flashOk  != null) { %><div class="ok">✅ <%= flashOk %></div><% } %>

  <div class="card">
    <h3>提交请假申请</h3>
    <form action="${pageContext.request.contextPath}/leave" method="post" style="display:flex;flex-wrap:wrap;gap:12px;align-items:flex-end">
      <input type="hidden" name="method" value="apply">
      <div class="field" style="margin:0"><label>请假人</label>
        <select name="studentNo" required>
          <% for (Person p : persons) { %>
            <option value="<%= p.getStudentNo() %>"><%= p.getStudentNo() %> <%= p.getName() %></option>
          <% } %>
        </select></div>
      <div class="field" style="margin:0"><label>开始日期</label><input type="date" name="startDate" required></div>
      <div class="field" style="margin:0"><label>结束日期</label><input type="date" name="endDate" required></div>
      <div class="field" style="margin:0;flex:1;min-width:220px"><label>请假事由</label><input name="reason" maxlength="200" placeholder="简要说明事由" required></div>
      <button class="btn btn-pri" type="submit">＋ 提交申请</button>
    </form>
  </div>

  <div class="card"><h3>申请记录</h3>
    <table>
      <tr><th>请假人</th><th>开始</th><th>结束</th><th>事由</th><th>状态</th><th>审批意见</th><th>提交时间</th><th>操作</th></tr>
      <% if (leaves == null || leaves.isEmpty()) { %>
        <tr><td colspan="8"><div class="empty">暂无请假记录</div></td></tr>
      <% } for (Leave l : leaves) {
        String st = l.getStatus();
        String tagColor = "待审批".equals(st) ? "orange" : ("已批准".equals(st) ? "green" : "red"); %>
      <tr>
        <td><%= nameMap.getOrDefault(l.getStudentNo(), l.getStudentNo()) %></td>
        <td><%= l.getStartDate() %></td>
        <td><%= l.getEndDate() %></td>
        <td><%= l.getReason() %></td>
        <td><span class="tag <%= tagColor %>"><%= st %></span></td>
        <td><%= l.getReply() != null ? l.getReply() : "—" %></td>
        <td><%= l.getCreateTime() %></td>
        <td>
          <% if (canApprove && "待审批".equals(st)) { %>
            <a class="btn btn-ghost btn-sm" href="javascript:void(0)"
               onclick="doApproval(<%= l.getId() %>, 'approve')">批准</a>
            <a class="btn btn-danger btn-sm" href="javascript:void(0)"
               onclick="doApproval(<%= l.getId() %>, 'reject')">驳回</a>
          <% } else if (isAdmin) { %>
            <a class="btn btn-danger btn-sm" href="${pageContext.request.contextPath}/leave?method=delete&id=<%= l.getId() %>"
               onclick="return confirm('确定删除该记录吗？')">删除</a>
          <% } else { %>—<% } %>
        </td>
      </tr>
      <% } %>
    </table>
  </div>

<script>
function doApproval(id, op) {
  var msg = op === 'approve' ? '批准该请假申请？' : '驳回该请假申请？';
  var reply = prompt(msg + '\n（可填写审批意见）', '');
  if (reply === null) return;
  var f = document.createElement('form');
  f.method = 'post';
  f.action = '${pageContext.request.contextPath}/leave';
  f.innerHTML = '<input type="hidden" name="method" value="approve">' +
    '<input type="hidden" name="id" value="' + id + '">' +
    '<input type="hidden" name="op" value="' + op + '">' +
    '<input type="hidden" name="reply" value="' + (reply || '') + '">';
  document.body.appendChild(f);
  f.submit();
}
</script>
</main>
</body>
</html>
