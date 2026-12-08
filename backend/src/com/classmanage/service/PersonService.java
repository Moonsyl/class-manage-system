package com.classmanage.service;

import com.classmanage.dao.PersonDao;
import com.classmanage.model.Person;
import com.classmanage.util.ReflectUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【考核要点2：Map/HashMap 功能实现】
 * 用 HashMap 维护 <学号, 人员对象> 的映射（类似考核方案中 <用户号,卡号> 的示例）。
 *
 * 设计思路：
 * 1. 系统启动或人员数据变化时，调用 refreshCache() 把全部人员放入 HashMap；
 * 2. 班委会、值日安排、留言簿等模块需要"按学号找人"时，直接 O(1) 哈希查找，
 *    避免每次都查询数据库，体现了 HashMap 键值映射的典型用途；
 * 3. 汇报时可演示：输入学号 → 从 HashMap 取出姓名（对应数据库中的人员）。
 */
public class PersonService {

    private static final PersonDao DAO = new PersonDao();

    /** <学号, 人员对象> 核心映射 */
    private static final Map<String, Person> PERSON_MAP = new HashMap<>();

    /** 刷新缓存：把数据库中全部人员加载进 HashMap */
    public static void refreshCache() {
        PERSON_MAP.clear();
        for (Person p : DAO.findAll()) {
            PERSON_MAP.put(p.getStudentNo(), p);
        }
    }

    /** 按学号从 HashMap 中查找人员（O(1)，缓存未命中时回查数据库并刷新缓存） */
    public static Person findByNo(String studentNo) {
        if (PERSON_MAP.isEmpty()) refreshCache();
        Person p = PERSON_MAP.get(studentNo);
        if (p == null && DAO.findByNo(studentNo) != null) {
            refreshCache(); // 缓存与数据库不一致（如数据库被外部修改），重新加载
            p = PERSON_MAP.get(studentNo);
        }
        return p;
    }

    /** 按学号取姓名（供值日/班委/留言展示使用） */
    public static String nameOf(String studentNo) {
        Person p = findByNo(studentNo);
        return p == null ? "(未知)" : p.getName();
    }

    /** 学号是否存在（登录普通用户时校验） */
    public static boolean exists(String studentNo) {
        return findByNo(studentNo) != null;
    }

    public static List<Person> search(String keyword, String gender, String status) {
        return DAO.search(keyword, gender, status);
    }

    public static List<Person> all() {
        return DAO.findAll();
    }

    public static void add(Person p) {
        DAO.insert(p);
        refreshCache(); // 数据变化后同步刷新 HashMap
    }

    public static void update(Person p) {
        DAO.update(p);
        refreshCache();
    }

    public static void remove(String studentNo) {
        DAO.deleteByNo(studentNo);
        PERSON_MAP.remove(studentNo); // 同步移除映射
    }

    /**
     * 【反射应用示例】通过字符串方法名调用本类的功能。
     * 例如前端/测试页传入 method = "count" 即可调用 count()：
     *   Object r = ReflectUtil.invoke("com.classmanage.service.PersonService", methodName);
     */
    public int count() {
        return DAO.findAll().size();
    }

    public String greet(String name) {
        return "你好, " + name + "! 本条字符串由反射机制调用";
    }
}
