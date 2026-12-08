package com.classmanage.dao;

import com.classmanage.model.Activity;
import com.classmanage.util.DBUtil;
import java.util.List;
import java.util.ArrayList;

/** 班级活动 DAO */
public class ActivityDao {

    public List<Activity> findAll() {
        return DBUtil.query("SELECT * FROM t_activity ORDER BY act_date DESC", ActivityDao::map);
    }

    /** 按时间段 + 类型查询 */
    public List<Activity> findByRange(String from, String to, String type) {
        StringBuilder sql = new StringBuilder("SELECT * FROM t_activity WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (from != null && !from.isEmpty()) { sql.append(" AND act_date >= ?"); params.add(from); }
        if (to != null && !to.isEmpty())     { sql.append(" AND act_date <= ?"); params.add(to); }
        if (type != null && !type.isEmpty()) { sql.append(" AND type = ?"); params.add(type); }
        sql.append(" ORDER BY act_date DESC");
        return DBUtil.query(sql.toString(), ActivityDao::map, params.toArray());
    }

    public int insert(Activity a) {
        return DBUtil.update("INSERT INTO t_activity(act_date,title,type,location,join_count,description) VALUES(?,?,?,?,?,?)",
                a.getActDate(), a.getTitle(), a.getType(), a.getLocation(), a.getJoinCount(), a.getDescription());
    }

    public int update(Activity a) {
        return DBUtil.update("UPDATE t_activity SET act_date=?,title=?,type=?,location=?,join_count=?,description=? WHERE id=?",
                a.getActDate(), a.getTitle(), a.getType(), a.getLocation(), a.getJoinCount(), a.getDescription(), a.getId());
    }

    public int delete(int id) {
        return DBUtil.update("DELETE FROM t_activity WHERE id=?", id);
    }

    private static Activity map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Activity a = new Activity();
        a.setId(rs.getInt("id"));
        a.setActDate(rs.getDate("act_date").toString());
        a.setTitle(rs.getString("title"));
        a.setType(rs.getString("type"));
        a.setLocation(rs.getString("location"));
        a.setJoinCount(rs.getInt("join_count"));
        a.setDescription(rs.getString("description"));
        return a;
    }
}
