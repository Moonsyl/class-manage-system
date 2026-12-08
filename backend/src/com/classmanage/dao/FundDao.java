package com.classmanage.dao;

import com.classmanage.model.Fund;
import com.classmanage.util.DBUtil;
import java.util.List;

/** 班费收支 DAO */
public class FundDao {

    public List<Fund> findAll() {
        return DBUtil.query("SELECT * FROM t_fund ORDER BY f_date, id", rs -> new Fund(
                rs.getInt("id"),
                rs.getDate("f_date").toString(),
                rs.getString("type"),
                rs.getDouble("amount"),
                rs.getString("item"),
                rs.getString("handler_no"),
                rs.getString("remark")));
    }

    public int insert(Fund f) {
        return DBUtil.update("INSERT INTO t_fund(f_date,type,amount,item,handler_no,remark) VALUES(?,?,?,?,?,?)",
                f.getFDate(), f.getType(), f.getAmount(), f.getItem(), f.getHandlerNo(), f.getRemark());
    }

    /** 当前余额 = 总收入 - 总支出 */
    public double balance() {
        List<Double> r = DBUtil.query(
                "SELECT IFNULL(SUM(CASE WHEN type='收入' THEN amount ELSE -amount END),0) AS bal FROM t_fund",
                rs -> rs.getDouble("bal"));
        return r.isEmpty() ? 0 : r.get(0);
    }

    public int delete(int id) {
        return DBUtil.update("DELETE FROM t_fund WHERE id=?", id);
    }
}
