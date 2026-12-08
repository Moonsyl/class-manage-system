package com.classmanage.model;

/** 班级活动记录 */
public class Activity {
    private int id;
    private String actDate;      // yyyy-MM-dd
    private String title;
    private String type;         // 文体活动/学习活动/志愿服务/主题班会/其他
    private String location;
    private int joinCount;
    private String description;

    public Activity() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getActDate() { return actDate; }
    public void setActDate(String actDate) { this.actDate = actDate; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public int getJoinCount() { return joinCount; }
    public void setJoinCount(int joinCount) { this.joinCount = joinCount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
