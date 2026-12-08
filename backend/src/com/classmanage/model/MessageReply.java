package com.classmanage.model;

/** 留言回复（保留每一条回复记录：回复人、角色、内容、时间） */
public class MessageReply {
    private int id;
    private int messageId;
    private String author;      // 回复人姓名
    private String role;        // 回复人角色：admin / committee / student
    private String content;
    private String createTime;

    public MessageReply() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getMessageId() { return messageId; }
    public void setMessageId(int messageId) { this.messageId = messageId; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    public String getRoleName() {
        if ("admin".equals(role)) return "管理员";
        if ("committee".equals(role)) return "班委";
        return "学生";
    }
}
