package com.classmanage.model;

/** 班级人员 */
public class Person {
    private int id;
    private String studentNo;   // 学号
    private String name;
    private String gender;
    private String dorm;
    private String phone;
    private String status;      // 在读 / 休学

    public Person() {}
    public Person(String studentNo, String name, String gender, String dorm, String phone, String status) {
        this.studentNo = studentNo; this.name = name; this.gender = gender;
        this.dorm = dorm; this.phone = phone; this.status = status;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getDorm() { return dorm; }
    public void setDorm(String dorm) { this.dorm = dorm; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
