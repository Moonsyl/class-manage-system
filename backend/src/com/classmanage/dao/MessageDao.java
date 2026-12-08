package com.classmanage.dao;

import com.classmanage.model.Message;
import com.classmanage.model.MessageReply;
import com.classmanage.util.DBUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 留言簿 DAO */
public class MessageDao {

    public List<Message> findAll() {
        List<Message> list = DBUtil.query("SELECT * FROM t_message ORDER BY create_time DESC, id DESC", rs -> {
            Message m = new Message();
            m.setId(rs.getInt("id"));
            m.setAuthor(rs.getString("author"));
            m.setContent(rs.getString("content"));
            m.setReply(rs.getString("reply"));
            m.setCreateTime(rs.getTimestamp("create_time").toString().substring(0, 16));
            return m;
        });
        fillReplies(list);
        return list;
    }

    /** 一次性查出全部回复，按留言 id 分组填充 */
    private void fillReplies(List<Message> messages) {
        if (messages.isEmpty()) return;
        List<MessageReply> replies = DBUtil.query(
                "SELECT * FROM t_message_reply ORDER BY create_time ASC, id ASC", rs -> {
                    MessageReply r = new MessageReply();
                    r.setId(rs.getInt("id"));
                    r.setMessageId(rs.getInt("message_id"));
                    r.setAuthor(rs.getString("author"));
                    r.setRole(rs.getString("role"));
                    r.setContent(rs.getString("content"));
                    r.setCreateTime(rs.getTimestamp("create_time").toString().substring(0, 16));
                    return r;
                });
        Map<Integer, Message> map = new HashMap<>();
        for (Message m : messages) map.put(m.getId(), m);
        for (MessageReply r : replies) {
            Message m = map.get(r.getMessageId());
            if (m != null) m.getReplies().add(r);
        }
    }

    /** 兼容旧接口：单条回复字段 */
    public int insert(Message m) {
        return DBUtil.update("INSERT INTO t_message(author,content) VALUES(?,?)", m.getAuthor(), m.getContent());
    }

    /** 新增一条回复记录（所有角色均可） */
    public int addReply(int messageId, String author, String role, String content) {
        return DBUtil.update("INSERT INTO t_message_reply(message_id,author,role,content) VALUES(?,?,?,?)",
                messageId, author, role, content);
    }

    public int delete(int id) {
        DBUtil.update("DELETE FROM t_message_reply WHERE message_id=?", id);
        return DBUtil.update("DELETE FROM t_message WHERE id=?", id);
    }

    public boolean existsDuplicate(String author, String content) {
        List<Integer> r = DBUtil.query("SELECT COUNT(*) AS c FROM t_message WHERE author=? AND content=?",
                rs -> rs.getInt("c"), author, content);
        return !r.isEmpty() && r.get(0) > 0;
    }
}
