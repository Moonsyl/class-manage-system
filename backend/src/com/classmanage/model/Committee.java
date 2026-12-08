package com.classmanage.model;

/** 班委成员 */
public class Committee {
    private int id;
    private String position;   // 职务：班长、团支书、学习委员...
    private String holderNo;   // 担任人学号
    private String term;       // 任期

    public Committee() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getHolderNo() { return holderNo; }
    public void setHolderNo(String holderNo) { this.holderNo = holderNo; }
    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
}
