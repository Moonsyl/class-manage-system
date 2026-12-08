package com.classmanage.model;

/** 班费收支记录 */
public class Fund {
    private int id;
    private String fDate;
    private String type;      // 收入 / 支出
    private double amount;
    private String item;      // 来源或用途
    private String handlerNo; // 经手人学号
    private String remark;

    public Fund() {}
    public Fund(int id, String fDate, String type, double amount,
                String item, String handlerNo, String remark) {
        this.id = id; this.fDate = fDate; this.type = type; this.amount = amount;
        this.item = item; this.handlerNo = handlerNo; this.remark = remark;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFDate() { return fDate; }
    public void setFDate(String fDate) { this.fDate = fDate; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getItem() { return item; }
    public void setItem(String item) { this.item = item; }
    public String getHandlerNo() { return handlerNo; }
    public void setHandlerNo(String handlerNo) { this.handlerNo = handlerNo; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
