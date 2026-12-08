package com.classmanage.model;

import java.util.ArrayList;
import java.util.List;

/** 班级留言 */
public class Message {
    private int id;
    private String author;
    private String content;
    private String reply;       // 兼容旧数据（单条回复字段，已迁移至 replies）
    private String createTime;
    private List<MessageReply> replies = new ArrayList<>();

    public Message() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
    public List<MessageReply> getReplies() { return replies; }
    public void setReplies(List<MessageReply> replies) { this.replies = replies; }
}
