package com.classmanage.model;

/** 荣誉记录 */
public class Honor {
    private int id;
    private String studentNo;
    private String type;      // 奖学金 / 竞赛获奖 / 荣誉称号 / 通报表扬
    private String title;
    private String level;     // 国家级 / 省级 / 校级 / 院级 / 班级
    private String hDate;
    private String description;

    public Honor() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getHDate() { return hDate; }
    public void setHDate(String hDate) { this.hDate = hDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
