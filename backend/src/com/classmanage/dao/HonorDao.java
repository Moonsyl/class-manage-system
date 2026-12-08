package com.classmanage.dao;

import com.classmanage.model.Honor;
import com.classmanage.util.DBUtil;
import java.util.List;

/** 荣誉记录 DAO */
public class HonorDao {

    public List<Honor> findAll() {
        return DBUtil.query("SELECT * FROM t_honor ORDER BY h_date DESC", rs -> {
            Honor h = new Honor();
            h.setId(rs.getInt("id"));
            h.setStudentNo(rs.getString("student_no"));
            h.setType(rs.getString("type"));
            h.setTitle(rs.getString("title"));
            h.setLevel(rs.getString("level"));
            h.setHDate(rs.getDate("h_date").toString());
            h.setDescription(rs.getString("description"));
            return h;
        });
    }

    public int insert(Honor h) {
        return DBUtil.update("INSERT INTO t_honor(student_no,type,title,level,h_date,description) VALUES(?,?,?,?,?,?)",
                h.getStudentNo(), h.getType(), h.getTitle(), h.getLevel(), h.getHDate(), h.getDescription());
    }

    public int delete(int id) {
        return DBUtil.update("DELETE FROM t_honor WHERE id=?", id);
    }
}
