<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.classmanage.model.*, com.classmanage.dao.*" %>
<%@ page import="java.util.*, java.text.SimpleDateFormat" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>班级人员管理 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  List<Person> persons = (List<Person>) request.getAttribute("persons");
  CommitteeDao committeeDao = new CommitteeDao();
  Map<String, String> posMap = new HashMap<>();
  for (Committee c : committeeDao.findAll()) {
    posMap.put(c.getHolderNo(), posMap.getOrDefault(c.getHolderNo(), "") +
            (posMap.containsKey(c.getHolderNo()) ? "、" : "") + c.getPosition());
  }
  String keyword = request.getParameter("keyword");
%>
  <div class="topbar"><h2>👥 班级人员管理</h2>
    <span class="date"><%= new SimpleDateFormat("yyyy年M月d日").format(new java.util.Date()) %></span>
  </div>

  <div class="card">
    <form class="toolbar" method="get" action="${pageContext.request.contextPath}/person">
      <input type="hidden" name="method" value="search">
      <input name="keyword" value="<%= keyword == null ? "" : keyword %>" placeholder="🔍 搜索姓名 / 学号" style="width:200px">
      <select name="gender">
        <option value="">全部性别</option>
        <option value="男">男</option><option value="女">女</option>
      </select>
      <select name="status">
        <option value="">全部状态</option>
        <option value="在读">在读</option><option value="休学">休学</option>
      </select>
      <button class="btn btn-ghost" type="submit">搜索</button>
      <span style="flex:1"></span>
      <% if (isAdmin) { %>
      <button class="btn btn-pri" type="button" onclick="showModal()">＋ 添加成员</button>
      <% } %>
    </form>

    <table>
      <thead><tr><th>学号</th><th>姓名</th><th>性别</th><th>职务</th><th>宿舍</th><th>电话</th><th>状态</th>
        <% if (isAdmin) { %><th style="width:130px">操作</th><% } %></tr></thead>
      <tbody>
      <% if (persons == null || persons.isEmpty()) { %>
        <tr><td colspan="8" class="empty">没有匹配的成员</td></tr>
      <% } for (Person p : persons) { %>
        <tr>
          <td><b><%= p.getStudentNo() %></b></td>
          <td><%= p.getName() %></td>
          <td><%= p.getGender() %></td>
          <td><%= posMap.containsKey(p.getStudentNo())
                  ? "<span class='tag orange'>" + posMap.get(p.getStudentNo()) + "</span>"
                  : "<span style='color:#c0c6d4'>—</span>" %></td>
          <td><%= p.getDorm() %></td>
          <td><%= p.getPhone() %></td>
          <td><span class="tag <%= "在读".equals(p.getStatus()) ? "green" : "red" %>"><%= p.getStatus() %></span></td>
          <% if (isAdmin) { %>
          <td>
            <button class="btn btn-warn btn-sm" onclick='editPerson("<%= p.getStudentNo() %>","<%= p.getName() %>","<%= p.getGender() %>","<%= p.getDorm() %>","<%= p.getPhone() %>","<%= p.getStatus() %>")'>编辑</button>
            <a class="btn btn-danger btn-sm" href="${pageContext.request.contextPath}/person?method=delete&no=<%= p.getStudentNo() %>"
               onclick="return confirm('确定删除该成员吗？')">删除</a>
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
    <h3 id="modalTitle">添加成员</h3>
    <form action="${pageContext.request.contextPath}/person" method="post" id="personForm">
      <input type="hidden" name="method" value="add" id="formMethod">
      <div class="field"><label>学号</label><input name="studentNo" id="f_no" required></div>
      <div class="field"><label>姓名</label><input name="name" id="f_name" required></div>
      <div class="field"><label>性别</label>
        <select name="gender" id="f_gender"><option>男</option><option>女</option></select></div>
      <div class="field"><label>宿舍</label><input name="dorm" id="f_dorm"></div>
      <div class="field"><label>电话</label><input name="phone" id="f_phone"></div>
      <div class="field"><label>状态</label>
        <select name="status" id="f_status"><option>在读</option><option>休学</option></select></div>
      <div class="modal-foot">
        <button class="btn btn-ghost" type="button" onclick="closeModal()">取消</button>
        <button class="btn btn-pri" type="submit">保存</button>
      </div>
    </form>
  </div>
</div>

<script>
function showModal(){
  document.getElementById('modalTitle').textContent='添加成员';
  document.getElementById('formMethod').value='add';
  document.getElementById('personForm').reset();
  document.getElementById('f_no').readOnly=false;
  document.getElementById('modalMask').classList.add('show');
}
function editPerson(no,name,gender,dorm,phone,status){
  document.getElementById('modalTitle').textContent='编辑成员';
  document.getElementById('formMethod').value='update';
  f_no.value=no; f_no.readOnly=true;
  f_name.value=name; f_gender.value=gender; f_dorm.value=dorm; f_phone.value=phone; f_status.value=status;
  document.getElementById('modalMask').classList.add('show');
}
function closeModal(){document.getElementById('modalMask').classList.remove('show')}
</script>
</body>
</html>
