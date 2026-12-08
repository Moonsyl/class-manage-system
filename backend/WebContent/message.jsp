<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.classmanage.model.*" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><title>班级留言簿 - 高校班级管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<%@ include file="/WEB-INF/nav.jspf" %>
<main>
<%
  List<Message> messages = (List<Message>) request.getAttribute("messages");
  // 管理员 / 班委 / 学生 三种角色均可留言与回复
  boolean canReply = loginUser != null;
%>
  <div class="topbar"><h2>💬 班级留言簿</h2></div>

  <% Object fe = session.getAttribute("flashErr"); if (fe != null) { session.removeAttribute("flashErr"); %>
    <div class="err">❌ <%= fe %></div>
  <% } %>
  <% Object fo = session.getAttribute("flashOk"); if (fo != null) { session.removeAttribute("flashOk"); %>
    <div class="ok">✅ <%= fo %></div>
  <% } %>

  <div class="card">
    <h3>发表留言</h3>
    <form action="${pageContext.request.contextPath}/message" method="post">
      <input type="hidden" name="method" value="post">
      <div class="field">
        <textarea name="content" placeholder="说点什么吧…（最多 200 字）" maxlength="200" required></textarea>
      </div>
      <div style="display:flex;justify-content:flex-end">
        <button class="btn btn-pri" type="submit">✉️ 发布留言</button>
      </div>
    </form>
  </div>

  <div class="card"><h3>全部留言</h3>
    <% if (messages == null || messages.isEmpty()) { %>
      <div class="empty">还没有留言，快来抢沙发～</div>
    <% } for (Message m : messages) { %>
      <div class="msg-item">
        <div class="avatar"><%= m.getAuthor().substring(0, 1) %></div>
        <div class="msg-body">
          <div class="msg-head">
            <b><%= m.getAuthor() %></b><time><%= m.getCreateTime() %></time>
            <span style="flex:1"></span>
            <% if (isAdmin) { %>
              <a class="btn btn-danger btn-sm" href="${pageContext.request.contextPath}/message?method=delete&id=<%= m.getId() %>"
                 onclick="return confirm('确定删除该留言吗？将同时删除其全部回复记录')">删除</a>
            <% } %>
          </div>
          <div class="msg-content"><%= m.getContent() %></div>

          <%-- 回复记录列表：管理员 / 班委 / 学生 的回复均按时间保留 --%>
          <% if (m.getReplies() != null && !m.getReplies().isEmpty()) { %>
            <div class="msg-replies">
              <% for (MessageReply r : m.getReplies()) { %>
                <div class="msg-reply">
                  <b>📣 <%= r.getAuthor() %></b>
                  <span class="tag <%= "admin".equals(r.getRole()) ? "red" : ("committee".equals(r.getRole()) ? "orange" : "blue") %>"
                        style="font-size:11px;padding:2px 8px"><%= r.getRoleName() %></span>
                  <time><%= r.getCreateTime() %></time>
                  <div><%= r.getContent() %></div>
                </div>
              <% } %>
            </div>
          <% } %>

          <%-- 兼容旧数据：迁移前的单条回复字段 --%>
          <% if (m.getReply() != null && !m.getReply().isEmpty()) { %>
            <div class="msg-reply"><b>📣 回复：</b><%= m.getReply() %></div>
          <% } %>

          <% if (canReply) { %>
            <form style="display:flex;gap:8px;margin-top:9px" action="${pageContext.request.contextPath}/message" method="post">
              <input type="hidden" name="method" value="reply">
              <input type="hidden" name="id" value="<%= m.getId() %>">
              <input name="reply" placeholder="写下你的回复…（管理员 / 班委 / 同学均可回复）" maxlength="200" style="flex:1;padding:8px 12px;border:1.5px solid var(--border);border-radius:8px;font-size:13px">
              <button class="btn btn-ghost btn-sm" type="submit">回复</button>
            </form>
          <% } %>
        </div>
      </div>
    <% } %>
  </div>
</main>
</body>
</html>
