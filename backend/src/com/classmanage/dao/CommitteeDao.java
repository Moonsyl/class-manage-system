package com.classmanage.dao;

import com.classmanage.model.Committee;
import com.classmanage.util.DBUtil;
import java.util.List;

/** 班委会 DAO */
public class CommitteeDao {

    public List<Committee> findAll() {
        String sql = "SELECT * FROM t_committee ORDER BY id";
        return DBUtil.query(sql, rs -> {
            Committee c = new Committee();
            c.setId(rs.getInt("id"));
            c.setPosition(rs.getString("position"));
            c.setHolderNo(rs.getString("holder_no"));
            c.setTerm(rs.getString("term"));
            return c;
        });
    }

    public Committee findByPosition(String position) {
        List<Committee> list = DBUtil.query("SELECT * FROM t_committee WHERE position=?",
                rs -> { Committee c = new Committee();
                        c.setId(rs.getInt("id")); c.setPosition(rs.getString("position"));
                        c.setHolderNo(rs.getString("holder_no")); c.setTerm(rs.getString("term"));
                        return c; }, position);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 按学号查找任职记录（用于登录时判定班委角色） */
    public Committee findByHolder(String holderNo) {
        List<Committee> list = DBUtil.query("SELECT * FROM t_committee WHERE holder_no=? ORDER BY id LIMIT 1",
                rs -> { Committee c = new Committee();
                        c.setId(rs.getInt("id")); c.setPosition(rs.getString("position"));
                        c.setHolderNo(rs.getString("holder_no")); c.setTerm(rs.getString("term"));
                        return c; }, holderNo);
        return list.isEmpty() ? null : list.get(0);
    }

    public int insert(Committee c) {
        return DBUtil.update("INSERT INTO t_committee(position,holder_no,term) VALUES(?,?,?)",
                c.getPosition(), c.getHolderNo(), c.getTerm());
    }

    public int deleteByPosition(String position) {
        return DBUtil.update("DELETE FROM t_committee WHERE position=?", position);
    }
}
