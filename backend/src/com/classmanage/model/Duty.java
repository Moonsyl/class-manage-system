package com.classmanage.model;

/** 值日安排 */
public class Duty {
    private int id;
    private String dutyDate;   // yyyy-MM-dd
    private String persons;    // 值日人员（顿号分隔）
    private String task;

    public Duty() {}
    public Duty(int id, String dutyDate, String persons, String task) {
        this.id = id; this.dutyDate = dutyDate; this.persons = persons; this.task = task;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDutyDate() { return dutyDate; }
    public void setDutyDate(String dutyDate) { this.dutyDate = dutyDate; }
    public String getPersons() { return persons; }
    public void setPersons(String persons) { this.persons = persons; }
    public String getTask() { return task; }
    public void setTask(String task) { this.task = task; }
}
