<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.classmanage.model.*, com.classmanage.dao.*, com.classmanage.service.PersonService" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>班委会管理 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  List<Committee> list = (List<Committee>) request.getAttribute("committeeList");
  String[] positions = {"班长","团支书","学习委员","生活委员","体育委员","文艺委员","宣传委员","组织委员"};
  List<String> free = new ArrayList<>();
  Set<String> used = new HashSet<>();
  for (Committee c : list) used.add(c.getPosition());
  for (String p : positions) if (!used.contains(p)) free.add(p);
%>
  <div class="topbar"><h2>🏅 班委会管理</h2></div>

  <% Object fe = session.getAttribute("flashErr"); if (fe != null) { session.removeAttribute("flashErr"); %>
    <div class="err">❌ <%= fe %></div>
  <% } %>
  <% Object fo = session.getAttribute("flashOk"); if (fo != null) { session.removeAttribute("flashOk"); %>
    <div class="ok">✅ <%= fo %></div>
  <% } %>

  <div class="card">
    <div class="toolbar">
      <span style="color:var(--text-2);font-size:13px">为班级成员分配班委职务，一个职务同一任期只能由一人担任</span>
      <span style="flex:1"></span>
      <% if (isAdmin && !free.isEmpty()) { %>
      <button class="btn btn-pri" type="button" onclick="showModal()">＋ 任命班委</button>
      <% } %>
    </div>
    <table>
      <thead><tr><th>职务</th><th>姓名</th><th>学号</th><th>任期</th><th>职责说明</th>
        <% if (isAdmin) { %><th style="width:110px">操作</th><% } %></tr></thead>
      <tbody>
      <% if (list.isEmpty()) { %><tr><td colspan="6" class="empty">暂无班委，点击右上角任命</td></tr><% } %>
      <% for (Committee c : list) { %>
        <tr>
          <td><span class="tag orange"><%= c.getPosition() %></span></td>
          <td><b><%= PersonService.nameOf(c.getHolderNo()) %></b></td>
          <td><%= c.getHolderNo() %></td>
          <td><%= c.getTerm() %></td>
          <td style="color:var(--text-2);font-size:12.5px"><%= POS(c.getPosition()) %></td>
          <% if (isAdmin) { %>
          <td><a class="btn btn-danger btn-sm" href="${pageContext.request.contextPath}/committee?method=dismiss&position=<%= java.net.URLEncoder.encode(c.getPosition(), "UTF-8") %>"
                 onclick="return confirm('确定免除「<%= c.getPosition() %>」职务吗？')">免职</a></td>
          <% } %>
        </tr>
      <% } %>
      </tbody>
    </table>
  </div>
</main>

<%!
  private static final Map<String, String> DESC = new HashMap<String, String>() {{
    put("班长", "全面负责班级事务，统筹协调各班委工作");
    put("团支书", "负责团支部建设与主题团日活动");
    put("学习委员", "负责学习事务、收发作业与学风建设");
    put("生活委员", "负责班费管理与生活事务");
    put("体育委员", "负责体育课组织与运动会报名");
    put("文艺委员", "负责文艺晚会与班级文化活动");
    put("宣传委员", "负责班级宣传、板报与公众号");
    put("组织委员", "协助组织班级各项集体活动");
  }};
  private String POS(String pos) { return DESC.getOrDefault(pos, "—"); }
%>

<div class="modal-mask" id="modalMask">
  <div class="modal">
    <h3>任命班委</h3>
    <form action="${pageContext.request.contextPath}/committee" method="post">
      <input type="hidden" name="method" value="appoint">
      <div class="field"><label>职务</label>
        <select name="position"><% for (String p : free) { %><option><%= p %></option><% } %></select></div>
      <div class="field"><label>任命成员</label>
        <select name="holderNo">
          <% for (Person p : PersonService.all()) { %>
            <option value="<%= p.getStudentNo() %>"><%= p.getStudentNo() %> <%= p.getName() %></option>
          <% } %>
        </select></div>
      <div class="field"><label>任期</label><input name="term" value="2025-2026"></div>
      <div class="modal-foot">
        <button class="btn btn-ghost" type="button" onclick="closeModal()">取消</button>
        <button class="btn btn-pri" type="submit">确定任命</button>
      </div>
    </form>
  </div>
</div>
<script>
function showModal(){document.getElementById('modalMask').classList.add('show')}
function closeModal(){document.getElementById('modalMask').classList.remove('show')}
</script>
</body>
</html>
