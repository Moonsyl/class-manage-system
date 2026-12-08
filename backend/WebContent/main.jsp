<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.classmanage.service.PersonService" %>
<%@ page import="com.classmanage.dao.*, com.classmanage.model.*" %>
<%@ page import="java.util.*, java.text.SimpleDateFormat" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>仪表盘 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  PersonDao personDao = new PersonDao();
  CommitteeDao committeeDao = new CommitteeDao();
  DutyDao dutyDao = new DutyDao();
  ActivityDao activityDao = new ActivityDao();
  MessageDao messageDao = new MessageDao();

  int personCount = personDao.findAll().size();
  int committeeCount = committeeDao.findAll().size();
  String month = new SimpleDateFormat("yyyy-MM").format(new java.util.Date());
  java.util.Calendar _cal = java.util.Calendar.getInstance();
  int _lastDay = _cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
  int monthDuty = dutyDao.findByRange(month + "-01", month + "-" + _lastDay).size();
  int actCount = activityDao.findAll().size();
  List<Activity> recentActs = activityDao.findAll();
  Collections.reverse(recentActs);
  List<Duty> weekDuties = dutyDao.findByRange(
        new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()),
        new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(System.currentTimeMillis() + 7L * 86400000)));
  List<Message> recentMsgs = messageDao.findAll();
%>
  <div class="topbar">
    <h2>📊 仪表盘</h2>
    <span class="date"><%= new SimpleDateFormat("yyyy年M月d日 EEEE").format(new java.util.Date()) %></span>
  </div>

  <div class="stats">
    <div class="stat"><div class="ic" style="background:#eef1fe">👥</div><div><b><%= personCount %></b><span>班级成员</span></div></div>
    <div class="stat"><div class="ic" style="background:#fef3c7">🏅</div><div><b><%= committeeCount %></b><span>班委成员</span></div></div>
    <div class="stat"><div class="ic" style="background:#d1fae5">🧹</div><div><b><%= monthDuty %></b><span>本月值日次数</span></div></div>
    <div class="stat"><div class="ic" style="background:#ede9fe">🎈</div><div><b><%= actCount %></b><span>累计班级活动</span></div></div>
  </div>

  <div class="grid2">
    <div class="card"><h3>近期班级活动</h3>
      <% if (recentActs.isEmpty()) { %><div class="empty">暂无活动记录</div><% } %>
      <% int shown = 0; for (Activity a : recentActs) { if (shown++ >= 4) break; %>
        <div style="display:flex;gap:12px;padding:10px 0;border-bottom:1px solid #f0f2f7">
          <div style="width:52px;text-align:center;background:var(--primary-light);border-radius:10px;padding:6px 0">
            <b style="display:block;font-size:16px;color:var(--primary)"><%= a.getActDate().substring(8) %></b>
            <span style="font-size:11px;color:var(--text-2)"><%= a.getActDate().substring(5,7) %>月</span>
          </div>
          <div><b style="font-size:13.5px"><%= a.getTitle() %></b>
            <div style="font-size:12px;color:var(--text-2);margin-top:3px"><%= a.getLocation() %> · <%= a.getJoinCount() %>人参与
              <span class="tag purple" style="margin-left:6px"><%= a.getType() %></span></div></div>
        </div>
      <% } %>
    </div>
    <div class="card"><h3>本周值日安排</h3>
      <% if (weekDuties.isEmpty()) { %><div class="empty">本周暂无安排</div><% } %>
      <% for (Duty d : weekDuties) { %>
        <div style="display:flex;justify-content:space-between;align-items:center;padding:9px 0;border-bottom:1px solid #f0f2f7">
          <span style="font-size:13px"><%= d.getDutyDate() %></span>
          <span class="tag blue"><%= d.getPersons() %></span>
        </div>
      <% } %>
    </div>
  </div>

  <div class="card"><h3>最新留言</h3>
    <% if (recentMsgs.isEmpty()) { %><div class="empty">还没有留言</div><% } %>
    <% int ms = 0; for (Message m : recentMsgs) { if (ms++ >= 3) break; %>
      <div class="msg-item">
        <div class="avatar"><%= m.getAuthor().substring(0, 1) %></div>
        <div class="msg-body">
          <div class="msg-head"><b><%= m.getAuthor() %></b><time><%= m.getCreateTime() %></time></div>
          <div class="msg-content"><%= m.getContent() %></div>
          <% if (m.getReplies() != null && !m.getReplies().isEmpty()) {
               MessageReply lr = m.getReplies().get(m.getReplies().size() - 1); %>
            <div class="msg-reply"><b>📣 <%= lr.getAuthor() %>（<%= lr.getRoleName() %>）：</b><%= lr.getContent() %></div>
          <% } else if (m.getReply() != null && !m.getReply().isEmpty()) { %>
            <div class="msg-reply"><b>📣 回复：</b><%= m.getReply() %></div>
          <% } %>
        </div>
      </div>
    <% } %>
  </div>
</main>
</body>
</html>
