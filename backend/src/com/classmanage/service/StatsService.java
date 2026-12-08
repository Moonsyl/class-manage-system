package com.classmanage.service;

import com.classmanage.dao.ActivityDao;
import com.classmanage.dao.DutyDao;
import com.classmanage.dao.MessageDao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 【HashMap 第二处应用：查询统计】
 * 用 HashMap 对"时间段内"的数据做分组聚合：
 *   - Map<活动类型, 场次>       统计各类型活动数量
 *   - Map<姓名, 值日次数>       统计值日次数排行
 *   - Map<月份, 场次>           统计月度活动趋势
 *   - Map<留言人, 条数>         统计留言活跃度
 */
public class StatsService {

    private final ActivityDao activityDao = new ActivityDao();
    private final DutyDao dutyDao = new DutyDao();
    private final MessageDao messageDao = new MessageDao();

    /** Map<活动类型, 场次> */
    public Map<String, Integer> countActivityByType(String from, String to) {
        Map<String, Integer> map = new HashMap<>();
        activityDao.findByRange(from, to, null)
                   .forEach(a -> map.merge(a.getType(), 1, Integer::sum));
        return map;
    }

    /** Map<姓名, 值日次数>（TreeMap 按次数降序输出前 8 名） */
    public Map<String, Integer> countDutyByPerson(String from, String to) {
        Map<String, Integer> map = new HashMap<>();
        List<com.classmanage.model.Duty> duties = (from == null || from.isEmpty())
                ? dutyDao.findAll() : dutyDao.findByRange(from, to);
        for (com.classmanage.model.Duty d : duties) {
            for (String name : d.getPersons().split("[、,，]")) {
                name = name.trim();
                if (!name.isEmpty()) map.merge(name, 1, Integer::sum);
            }
        }
        return map;
    }

    /** Map<月份yyyy-MM, 场次> */
    public Map<String, Integer> countActivityByMonth(String from, String to) {
        Map<String, Integer> map = new TreeMap<>();
        activityDao.findByRange(from, to, null)
                   .forEach(a -> map.merge(a.getActDate().substring(0, 7), 1, Integer::sum));
        return map;
    }

    /** Map<留言人, 条数> */
    public Map<String, Integer> countMessageByAuthor(String from, String to) {
        Map<String, Integer> map = new HashMap<>();
        messageDao.findAll().stream()
                .filter(m -> matchRange(m.getCreateTime().substring(0, 10), from, to))
                .forEach(m -> map.merge(m.getAuthor(), 1, Integer::sum));
        return map;
    }

    private boolean matchRange(String date, String from, String to) {
        if (from != null && !from.isEmpty() && date.compareTo(from) < 0) return false;
        if (to != null && !to.isEmpty() && date.compareTo(to) > 0) return false;
        return true;
    }
}
