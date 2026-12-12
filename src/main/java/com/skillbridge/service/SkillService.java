package com.skillbridge.service;

import com.skillbridge.db.Database;
import java.sql.*;
import java.util.*;

public class SkillService {
    public record Skill(int id, int ownerId, String owner, String title, String category, String level, String type, String description) {}
    public record SkillDetail(int id, int ownerId, String owner, String ownerDepartment, String title, String category, String level, String type, String description, Timestamp created) {}
    public record Exchange(int id, String skill, String requester, String owner, String message, String status, Timestamp created) {}
    public record ExchangeDetail(int id, int skillId, int requesterId, int ownerId, String skillTitle, String category, String level, String requesterName, String requesterDepartment, String ownerName, String ownerDepartment, String message, String status, Timestamp created) {}
    public record Student(int id, String name, String email, String department, String bio) {}
    public record StudentAdmin(int id, String name, String email, String department, String role, Timestamp created) {}
    public record NotificationItem(int id, String body, boolean read, Timestamp created) {}
    public record DashboardStats(int totalSkillsAvailable, int activeExchanges, int completedExchanges, int pendingRequests, int mySkillsCount, int totalStudents, int unreadNotifications, int unreadMessages) {}
    public record MessageItem(int id, int senderId, int receiverId, String body, boolean read, Timestamp created) {}
    public record ConversationSummary(int peerId, String peerName, String peerDepartment, String peerBio, String lastMessage, Timestamp lastTime, int unreadCount) {}

    public List<Skill> skills(String search, int currentUser) throws Exception {
        List<Skill> out = new ArrayList<>();
        String sql = "SELECT s.*,u.name owner FROM skills s JOIN users u ON u.id=s.user_id WHERE s.user_id<>? AND (LOWER(s.title) LIKE ? OR LOWER(s.category) LIKE ? OR LOWER(u.name) LIKE ?) ORDER BY s.created_at DESC";
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, currentUser);
            String q = "%" + (search == null ? "" : search.toLowerCase()) + "%";
            p.setString(2, q);
            p.setString(3, q);
            p.setString(4, q);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new Skill(r.getInt("id"), r.getInt("user_id"), r.getString("owner"),
                            r.getString("title"), r.getString("category"), r.getString("level"),
                            r.getString("skill_type"), r.getString("description")));
                }
            }
        }
        return out;
    }

    public List<SkillDetail> exploreSkills(String search, String category, String level, String type, int currentUser) throws Exception {
        List<SkillDetail> out = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT s.*, u.name owner, u.department owner_dept
            FROM skills s
            JOIN users u ON u.id = s.user_id
            WHERE s.user_id <> ?
              AND (LOWER(s.title) LIKE ? OR LOWER(s.category) LIKE ? OR LOWER(s.description) LIKE ? OR LOWER(u.name) LIKE ?)
            """);
        List<Object> params = new ArrayList<>();
        params.add(currentUser);
        String q = "%" + (search == null ? "" : search.trim().toLowerCase()) + "%";
        params.add(q);
        params.add(q);
        params.add(q);
        params.add(q);

        if (category != null && !category.isBlank() && !category.equalsIgnoreCase("All")) {
            sql.append(" AND LOWER(s.category) = ?");
            params.add(category.trim().toLowerCase());
        }
        if (level != null && !level.isBlank() && !level.equalsIgnoreCase("All")) {
            sql.append(" AND LOWER(s.level) = ?");
            params.add(level.trim().toLowerCase());
        }
        if (type != null && !type.isBlank() && !type.equalsIgnoreCase("All")) {
            sql.append(" AND UPPER(s.skill_type) = ?");
            params.add(type.trim().toUpperCase());
        }
        sql.append(" ORDER BY s.created_at DESC, s.id DESC");

        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                p.setObject(i + 1, params.get(i));
            }
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(mapSkillDetail(r));
                }
            }
        }
        return out;
    }

    public List<SkillDetail> recentSkills(int currentUser, int limit) throws Exception {
        List<SkillDetail> out = new ArrayList<>();
        String sql = """
            SELECT s.*, u.name owner, u.department owner_dept
            FROM skills s
            JOIN users u ON u.id = s.user_id
            WHERE s.user_id <> ?
            ORDER BY s.created_at DESC, s.id DESC
            LIMIT ?
            """;
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, currentUser);
            p.setInt(2, limit);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(mapSkillDetail(r));
                }
            }
        }
        return out;
    }

    public List<SkillDetail> recommendedSkills(int currentUser, String userDepartment, int limit) throws Exception {
        List<SkillDetail> out = new ArrayList<>();
        String sql = """
            SELECT s.*, u.name owner, u.department owner_dept,
              CASE
                WHEN EXISTS (
                  SELECT 1 FROM skills ms
                  WHERE ms.user_id = ? AND ms.skill_type = 'LEARN'
                    AND (LOWER(ms.category) = LOWER(s.category) OR LOWER(s.title) LIKE CONCAT('%', LOWER(ms.title), '%'))
                ) THEN 2
                WHEN LOWER(u.department) = LOWER(?) THEN 1
                ELSE 0
              END AS match_score
            FROM skills s
            JOIN users u ON u.id = s.user_id
            WHERE s.user_id <> ? AND s.skill_type = 'TEACH'
            ORDER BY match_score DESC, s.created_at DESC, s.id DESC
            LIMIT ?
            """;
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, currentUser);
            p.setString(2, userDepartment == null ? "" : userDepartment);
            p.setInt(3, currentUser);
            p.setInt(4, limit);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(mapSkillDetail(r));
                }
            }
        }
        return out;
    }

    public List<String> categories() throws Exception {
        Set<String> cats = new LinkedHashSet<>(List.of("All", "Programming", "Design", "Data Science", "Web Dev", "Languages", "Business", "Math", "Other"));
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement("SELECT DISTINCT category FROM skills WHERE category IS NOT NULL AND category <> '' ORDER BY category")) {
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    cats.add(r.getString(1));
                }
            }
        }
        return new ArrayList<>(cats);
    }

    public List<Skill> mySkills(int user) throws Exception {
        List<Skill> out = new ArrayList<>();
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement("SELECT s.*,u.name owner FROM skills s JOIN users u ON u.id=s.user_id WHERE user_id=? ORDER BY id DESC")) {
            p.setInt(1, user);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new Skill(r.getInt("id"), user, r.getString("owner"),
                            r.getString("title"), r.getString("category"), r.getString("level"),
                            r.getString("skill_type"), r.getString("description")));
                }
            }
        }
        return out;
    }

    public void addSkill(int user, String title, String category, String level, String type, String desc) throws Exception {
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement("INSERT INTO skills(user_id,title,category,level,skill_type,description) VALUES(?,?,?,?,?,?)")) {
            p.setInt(1, user);
            p.setString(2, title.trim());
            p.setString(3, category.trim().isEmpty() ? "Other" : category.trim());
            p.setString(4, level);
            p.setString(5, type);
            p.setString(6, desc.trim());
            p.executeUpdate();
        }
    }

    public void updateSkill(int id, int user, String title, String category, String level, String type, String desc) throws Exception {
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(
                "UPDATE skills SET title=?, category=?, level=?, skill_type=?, description=? WHERE id=? AND user_id=?")) {
            p.setString(1, title.trim());
            p.setString(2, category.trim().isEmpty() ? "Other" : category.trim());
            p.setString(3, level);
            p.setString(4, type);
            p.setString(5, desc.trim());
            p.setInt(6, id);
            p.setInt(7, user);
            if (p.executeUpdate() == 0) throw new IllegalStateException("Skill could not be updated.");
        }
    }

    public void deleteSkill(int id, int user) throws Exception {
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement("DELETE FROM skills WHERE id=? AND user_id=?")) {
            p.setInt(1, id);
            p.setInt(2, user);
            p.executeUpdate();
        }
    }

    public void request(int skill, int requester, int owner, String message) throws Exception {
        try (Connection c = Database.get()) {
            try (PreparedStatement check = c.prepareStatement("SELECT COUNT(*) FROM exchange_requests WHERE skill_id=? AND requester_id=? AND status IN('PENDING','ACCEPTED')")) {
                check.setInt(1, skill);
                check.setInt(2, requester);
                try (ResultSet r = check.executeQuery()) {
                    r.next();
                    if (r.getInt(1) > 0) throw new IllegalStateException("You already have an active request for this skill.");
                }
            }
            try (PreparedStatement p = c.prepareStatement("INSERT INTO exchange_requests(skill_id,requester_id,owner_id,message) VALUES(?,?,?,?)")) {
                p.setInt(1, skill);
                p.setInt(2, requester);
                p.setInt(3, owner);
                p.setString(4, message == null ? "" : message.trim());
                p.executeUpdate();
            }
            notify(c, owner, "You received a new skill exchange request.");
        }
    }

    public List<Exchange> exchanges(int user) throws Exception {
        List<Exchange> out = new ArrayList<>();
        String q = "SELECT e.*,s.title,ru.name requester,ou.name owner FROM exchange_requests e JOIN skills s ON s.id=e.skill_id JOIN users ru ON ru.id=e.requester_id JOIN users ou ON ou.id=e.owner_id WHERE e.requester_id=? OR e.owner_id=? ORDER BY e.created_at DESC";
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, user);
            p.setInt(2, user);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new Exchange(r.getInt("id"), r.getString("title"), r.getString("requester"),
                            r.getString("owner"), r.getString("message"), r.getString("status"), r.getTimestamp("created_at")));
                }
            }
        }
        return out;
    }

    public List<ExchangeDetail> exchangeDetails(int user) throws Exception {
        List<ExchangeDetail> out = new ArrayList<>();
        String q = """
            SELECT e.*, s.title, s.category, s.level,
                   ru.name requester_name, ru.department requester_dept,
                   ou.name owner_name, ou.department owner_dept
            FROM exchange_requests e
            JOIN skills s ON s.id = e.skill_id
            JOIN users ru ON ru.id = e.requester_id
            JOIN users ou ON ou.id = e.owner_id
            WHERE e.requester_id = ? OR e.owner_id = ?
            ORDER BY e.created_at DESC, e.id DESC
            """;
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, user);
            p.setInt(2, user);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new ExchangeDetail(
                            r.getInt("id"),
                            r.getInt("skill_id"),
                            r.getInt("requester_id"),
                            r.getInt("owner_id"),
                            r.getString("title"),
                            r.getString("category"),
                            r.getString("level"),
                            r.getString("requester_name"),
                            r.getString("requester_dept"),
                            r.getString("owner_name"),
                            r.getString("owner_dept"),
                            r.getString("message"),
                            r.getString("status"),
                            r.getTimestamp("created_at")
                    ));
                }
            }
        }
        return out;
    }

    public void updateRequest(int id, int user, String status) throws Exception {
        try (Connection c = Database.get()) {
            int requesterId = -1;
            String skillTitle = "skill";
            try (PreparedStatement info = c.prepareStatement(
                    "SELECT e.requester_id, s.title FROM exchange_requests e JOIN skills s ON s.id=e.skill_id WHERE e.id=? AND e.owner_id=?")) {
                info.setInt(1, id);
                info.setInt(2, user);
                try (ResultSet r = info.executeQuery()) {
                    if (r.next()) {
                        requesterId = r.getInt(1);
                        skillTitle = r.getString(2);
                    }
                }
            }
            try (PreparedStatement p = c.prepareStatement("UPDATE exchange_requests SET status=? WHERE id=? AND owner_id=? AND status='PENDING'")) {
                p.setString(1, status);
                p.setInt(2, id);
                p.setInt(3, user);
                if (p.executeUpdate() == 0) throw new IllegalStateException("Request could not be updated.");
            }
            if (requesterId > 0) {
                notify(c, requesterId, "Your exchange request for \"" + skillTitle + "\" was " + status.toLowerCase() + ".");
            }
        }
    }

    public void completeExchange(int id, int user) throws Exception {
        try (Connection c = Database.get()) {
            int requesterId = -1;
            int ownerId = -1;
            String skillTitle = "skill";
            try (PreparedStatement info = c.prepareStatement(
                    "SELECT e.requester_id, e.owner_id, s.title FROM exchange_requests e JOIN skills s ON s.id=e.skill_id WHERE e.id=? AND (e.owner_id=? OR e.requester_id=?)")) {
                info.setInt(1, id);
                info.setInt(2, user);
                info.setInt(3, user);
                try (ResultSet r = info.executeQuery()) {
                    if (r.next()) {
                        requesterId = r.getInt(1);
                        ownerId = r.getInt(2);
                        skillTitle = r.getString(3);
                    }
                }
            }
            try (PreparedStatement p = c.prepareStatement(
                    "UPDATE exchange_requests SET status='COMPLETED' WHERE id=? AND (owner_id=? OR requester_id=?) AND status='ACCEPTED'")) {
                p.setInt(1, id);
                p.setInt(2, user);
                p.setInt(3, user);
                if (p.executeUpdate() == 0) throw new IllegalStateException("Only accepted exchanges can be marked completed.");
            }
            int otherId = (user == requesterId) ? ownerId : requesterId;
            if (otherId > 0) {
                notify(c, otherId, "Exchange for \"" + skillTitle + "\" was marked as completed.");
            }
        }
    }

    public void cancelRequest(int id, int user) throws Exception {
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(
                "DELETE FROM exchange_requests WHERE id=? AND requester_id=? AND status='PENDING'")) {
            p.setInt(1, id);
            p.setInt(2, user);
            if (p.executeUpdate() == 0) throw new IllegalStateException("Only your pending outgoing requests can be cancelled.");
        }
    }

    public List<Student> students(int me) throws Exception {
        List<Student> out = new ArrayList<>();
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement("SELECT id,name,email,department,bio FROM users WHERE id<>? ORDER BY name")) {
            p.setInt(1, me);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new Student(r.getInt(1), r.getString(2), r.getString(3), r.getString(4), r.getString(5)));
                }
            }
        }
        return out;
    }

    public List<StudentAdmin> allUsersForAdmin() throws Exception {
        List<StudentAdmin> out = new ArrayList<>();
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement("SELECT id,name,email,department,role,created_at FROM users ORDER BY created_at DESC")) {
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new StudentAdmin(r.getInt(1), r.getString(2), r.getString(3), r.getString(4), r.getString(5), r.getTimestamp(6)));
                }
            }
        }
        return out;
    }

    public int count(String table, int user) throws Exception {
        String sql = switch (table) {
            case "skills" -> "SELECT COUNT(*) FROM skills WHERE user_id=?";
            case "exchange_requests" -> "SELECT COUNT(*) FROM exchange_requests WHERE requester_id=? OR owner_id=?";
            default -> "SELECT COUNT(*) FROM users";
        };
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(sql)) {
            if (table.equals("skills") || table.equals("exchange_requests")) {
                p.setInt(1, user);
            }
            if (table.equals("exchange_requests")) {
                p.setInt(2, user);
            }
            try (ResultSet r = p.executeQuery()) {
                r.next();
                return r.getInt(1);
            }
        }
    }

    public DashboardStats dashboardStats(int userId) throws Exception {
        try (Connection c = Database.get()) {
            int totalAvail = queryCount(c, "SELECT COUNT(*) FROM skills WHERE user_id<>?", userId);
            int activeEx = queryCount(c, "SELECT COUNT(*) FROM exchange_requests WHERE (requester_id=? OR owner_id=?) AND status='ACCEPTED'", userId, userId);
            int completedEx = queryCount(c, "SELECT COUNT(*) FROM exchange_requests WHERE (requester_id=? OR owner_id=?) AND status='COMPLETED'", userId, userId);
            int pendingEx = queryCount(c, "SELECT COUNT(*) FROM exchange_requests WHERE (requester_id=? OR owner_id=?) AND status='PENDING'", userId, userId);
            int mySkills = queryCount(c, "SELECT COUNT(*) FROM skills WHERE user_id=?", userId);
            int totalStudents = queryCount(c, "SELECT COUNT(*) FROM users");
            int unreadNotifs = queryCount(c, "SELECT COUNT(*) FROM notifications WHERE user_id=? AND is_read=FALSE", userId);
            int unreadMsgs = queryCount(c, "SELECT COUNT(*) FROM messages WHERE receiver_id=? AND is_read=FALSE", userId);
            return new DashboardStats(totalAvail, activeEx, completedEx, pendingEx, mySkills, totalStudents, unreadNotifs, unreadMsgs);
        }
    }

    private int queryCount(Connection c, String sql, int... params) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                p.setInt(i + 1, params[i]);
            }
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getInt(1) : 0;
            }
        }
    }

    public void updateProfile(int id, String name, String dept, String bio) throws Exception {
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement("UPDATE users SET name=?,department=?,bio=? WHERE id=?")) {
            p.setString(1, name.trim());
            p.setString(2, dept.trim());
            p.setString(3, bio.trim());
            p.setInt(4, id);
            p.executeUpdate();
        }
    }

    public List<String> notifications(int id) throws Exception {
        List<String> out = new ArrayList<>();
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement("SELECT id,body FROM notifications WHERE user_id=? ORDER BY id DESC")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(r.getString(1) + "|" + r.getString(2));
                }
            }
        }
        return out;
    }

    public List<NotificationItem> notificationsDetailed(int userId) throws Exception {
        List<NotificationItem> out = new ArrayList<>();
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(
                "SELECT id, body, is_read, created_at FROM notifications WHERE user_id=? ORDER BY id DESC LIMIT 30")) {
            p.setInt(1, userId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new NotificationItem(r.getInt("id"), r.getString("body"), r.getBoolean("is_read"), r.getTimestamp("created_at")));
                }
            }
        }
        return out;
    }

    public void markRead(int id, int user) throws Exception {
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement("UPDATE notifications SET is_read=TRUE WHERE id=? AND user_id=?")) {
            p.setInt(1, id);
            p.setInt(2, user);
            p.executeUpdate();
        }
    }

    public void markAllRead(int user) throws Exception {
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement("UPDATE notifications SET is_read=TRUE WHERE user_id=? AND is_read=FALSE")) {
            p.setInt(1, user);
            p.executeUpdate();
        }
    }

    public List<ConversationSummary> conversations(int userId) throws Exception {
        List<ConversationSummary> out = new ArrayList<>();
        String sql = """
            SELECT u.id, u.name, u.department, u.bio,
              (SELECT m.body FROM messages m
               WHERE (m.sender_id = u.id AND m.receiver_id = ?) OR (m.sender_id = ? AND m.receiver_id = u.id)
               ORDER BY m.created_at DESC, m.id DESC LIMIT 1) AS last_msg,
              (SELECT m.created_at FROM messages m
               WHERE (m.sender_id = u.id AND m.receiver_id = ?) OR (m.sender_id = ? AND m.receiver_id = u.id)
               ORDER BY m.created_at DESC, m.id DESC LIMIT 1) AS last_time,
              (SELECT COUNT(*) FROM messages m
               WHERE m.sender_id = u.id AND m.receiver_id = ? AND m.is_read = FALSE) AS unread_cnt
            FROM users u
            WHERE u.id <> ?
            ORDER BY last_time IS NULL, last_time DESC, u.name ASC
            """;
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, userId);
            p.setInt(2, userId);
            p.setInt(3, userId);
            p.setInt(4, userId);
            p.setInt(5, userId);
            p.setInt(6, userId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new ConversationSummary(
                            r.getInt("id"),
                            r.getString("name"),
                            r.getString("department"),
                            r.getString("bio"),
                            r.getString("last_msg"),
                            r.getTimestamp("last_time"),
                            r.getInt("unread_cnt")
                    ));
                }
            }
        }
        return out;
    }

    public List<MessageItem> messagesWith(int userId, int peerId) throws Exception {
        List<MessageItem> out = new ArrayList<>();
        String sql = """
            SELECT id, sender_id, receiver_id, body, is_read, created_at
            FROM messages
            WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)
            ORDER BY created_at ASC, id ASC
            """;
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, userId);
            p.setInt(2, peerId);
            p.setInt(3, peerId);
            p.setInt(4, userId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(new MessageItem(
                            r.getInt("id"),
                            r.getInt("sender_id"),
                            r.getInt("receiver_id"),
                            r.getString("body"),
                            r.getBoolean("is_read"),
                            r.getTimestamp("created_at")
                    ));
                }
            }
        }
        return out;
    }

    public void markMessagesRead(int userId, int peerId) throws Exception {
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(
                "UPDATE messages SET is_read=TRUE WHERE sender_id=? AND receiver_id=? AND is_read=FALSE")) {
            p.setInt(1, peerId);
            p.setInt(2, userId);
            p.executeUpdate();
        }
    }

    public void sendMessage(int senderId, int receiverId, String body) throws Exception {
        if (body == null || body.isBlank()) throw new IllegalArgumentException("Message cannot be empty.");
        try (Connection c = Database.get(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO messages(sender_id, receiver_id, body) VALUES(?,?,?)")) {
            p.setInt(1, senderId);
            p.setInt(2, receiverId);
            p.setString(3, body.trim());
            p.executeUpdate();
        }
    }

    private SkillDetail mapSkillDetail(ResultSet r) throws SQLException {
        return new SkillDetail(
                r.getInt("id"),
                r.getInt("user_id"),
                r.getString("owner"),
                r.getString("owner_dept"),
                r.getString("title"),
                r.getString("category"),
                r.getString("level"),
                r.getString("skill_type"),
                r.getString("description"),
                r.getTimestamp("created_at")
        );
    }

    private void notify(Connection c, int user, String body) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("INSERT INTO notifications(user_id,body) VALUES(?,?)")) {
            p.setInt(1, user);
            p.setString(2, body);
            p.executeUpdate();
        }
    }
}
