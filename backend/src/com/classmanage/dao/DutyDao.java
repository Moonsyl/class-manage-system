package com.classmanage.dao;

import com.classmanage.model.Duty;
import com.classmanage.util.DBUtil;
import java.util.List;

/** 值日安排 DAO */
public class DutyDao {

    public List<Duty> findAll() {
        return DBUtil.query("SELECT * FROM t_duty ORDER BY duty_date",
                rs -> new Duty(rs.getInt("id"),
                        rs.getDate("duty_date").toString(),
                        rs.getString("persons"), rs.getString("task")));
    }

    /** 按时间段查询 */
    public List<Duty> findByRange(String from, String to) {
        String sql = "SELECT * FROM t_duty WHERE duty_date >= ? AND duty_date <= ? ORDER BY duty_date";
        return DBUtil.query(sql, rs -> new Duty(rs.getInt("id"),
                rs.getDate("duty_date").toString(),
                rs.getString("persons"), rs.getString("task")), from, to);
    }

    public int insert(Duty d) {
        return DBUtil.update("INSERT INTO t_duty(duty_date,persons,task) VALUES(?,?,?)",
                d.getDutyDate(), d.getPersons(), d.getTask());
    }

    public int update(Duty d) {
        return DBUtil.update("UPDATE t_duty SET duty_date=?,persons=?,task=? WHERE id=?",
                d.getDutyDate(), d.getPersons(), d.getTask(), d.getId());
    }

    public int delete(int id) {
        return DBUtil.update("DELETE FROM t_duty WHERE id=?", id);
    }
}
