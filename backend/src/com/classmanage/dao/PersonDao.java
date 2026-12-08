package com.classmanage.dao;

import com.classmanage.model.Person;
import com.classmanage.util.DBUtil;
import java.util.List;

/** 班级人员 DAO */
public class PersonDao {

    public List<Person> findAll() {
        String sql = "SELECT * FROM t_person ORDER BY student_no";
        return DBUtil.query(sql, rs -> new Person(
                rs.getString("student_no"), rs.getString("name"), rs.getString("gender"),
                rs.getString("dorm"), rs.getString("phone"), rs.getString("status")));
    }

    public Person findByNo(String studentNo) {
        String sql = "SELECT * FROM t_person WHERE student_no = ?";
        List<Person> list = DBUtil.query(sql, rs -> new Person(
                rs.getString("student_no"), rs.getString("name"), rs.getString("gender"),
                rs.getString("dorm"), rs.getString("phone"), rs.getString("status")), studentNo);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Person> search(String keyword, String gender, String status) {
        String sql = "SELECT * FROM t_person WHERE 1=1";
        if (keyword != null && !keyword.isEmpty()) sql += " AND (name LIKE ? OR student_no LIKE ?)";
        if (gender != null && !gender.isEmpty()) sql += " AND gender = ?";
        if (status != null && !status.isEmpty()) sql += " AND status = ?";
        sql += " ORDER BY student_no";
        List<Object> params = new java.util.ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) { params.add("%" + keyword + "%"); params.add("%" + keyword + "%"); }
        if (gender != null && !gender.isEmpty()) params.add(gender);
        if (status != null && !status.isEmpty()) params.add(status);
        return DBUtil.query(sql, rs -> new Person(
                rs.getString("student_no"), rs.getString("name"), rs.getString("gender"),
                rs.getString("dorm"), rs.getString("phone"), rs.getString("status")), params.toArray());
    }

    public int insert(Person p) {
        String sql = "INSERT INTO t_person(student_no,name,gender,dorm,phone,status) VALUES(?,?,?,?,?,?)";
        return DBUtil.update(sql, p.getStudentNo(), p.getName(), p.getGender(), p.getDorm(), p.getPhone(), p.getStatus());
    }

    public int update(Person p) {
        String sql = "UPDATE t_person SET name=?,gender=?,dorm=?,phone=?,status=? WHERE student_no=?";
        return DBUtil.update(sql, p.getName(), p.getGender(), p.getDorm(), p.getPhone(), p.getStatus(), p.getStudentNo());
    }

    public int deleteByNo(String studentNo) {
        return DBUtil.update("DELETE FROM t_person WHERE student_no=?", studentNo);
    }
}
