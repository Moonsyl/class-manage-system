package com.classmanage.model;

/** 请假申请 */
public class Leave {
    private int id;
    private String studentNo;
    private String startDate;
    private String endDate;
    private String reason;
    private String status;    // 待审批 / 已批准 / 已驳回
    private String reply;
    private String createTime;

    public Leave() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
