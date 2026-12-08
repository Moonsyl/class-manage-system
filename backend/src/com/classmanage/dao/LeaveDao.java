package com.classmanage.dao;

import com.classmanage.model.Leave;
import com.classmanage.util.DBUtil;
import java.util.List;

/** 请假申请 DAO */
public class LeaveDao {

    public List<Leave> findAll() {
        return DBUtil.query("SELECT * FROM t_leave ORDER BY create_time DESC", rs -> {
            Leave l = new Leave();
            l.setId(rs.getInt("id"));
            l.setStudentNo(rs.getString("student_no"));
            l.setStartDate(rs.getDate("start_date").toString());
            l.setEndDate(rs.getDate("end_date").toString());
            l.setReason(rs.getString("reason"));
            l.setStatus(rs.getString("status"));
            l.setReply(rs.getString("reply"));
            l.setCreateTime(rs.getTimestamp("create_time").toString().substring(0, 16));
            return l;
        });
    }

    public int insert(Leave l) {
        return DBUtil.update("INSERT INTO t_leave(student_no,start_date,end_date,reason) VALUES(?,?,?,?)",
                l.getStudentNo(), l.getStartDate(), l.getEndDate(), l.getReason());
    }

    /** 审批：修改状态并写审批意见 */
    public int approve(int id, String status, String reply) {
        return DBUtil.update("UPDATE t_leave SET status=?, reply=? WHERE id=?", status, reply, id);
    }

    public int delete(int id) {
        return DBUtil.update("DELETE FROM t_leave WHERE id=?", id);
    }
}
