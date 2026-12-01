package uniaccounts.repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import uniaccounts.model.StudentAccount;
import uniaccounts.observer.AccountEventManager;
import uniaccounts.util.AuditLogger;
import uniaccounts.util.DatabaseConnection;

/**
 * Pattern: Singleton.
 * Role: the one and only repository that stores all the accounts (in MySQL).
 */
public class AccountRepository {

    // Singleton: the single instance
    private static AccountRepository instance;

    // Singleton: private constructor
    private AccountRepository() { }//يمنع انشاء كاين من هدا الكلاس خارج الكلاس نفسه 

    // Singleton: lazy initialization
    public static AccountRepository getInstance() {
        if (instance == null) {
            instance = new AccountRepository();
        }
        return instance;
    }

    private Connection con() {
        return DatabaseConnection.getInstance().getConnection();
    }

    public void add(StudentAccount a) {
        add(a, "CREATED"); 
    }

    // the event name is published to the observers (CREATED or IMPORTED)// يتم نشر اسم الحدث الي المراقبين
    public void add(StudentAccount a, String event) {
        if (findById(a.getId()) != null) {
            AuditLogger.getInstance().log("REJECTED duplicate id " + a.getId());//تم رفظ العمليه بسب تكرار المعرف 
            throw new IllegalStateException("id deja existant: " + a.getId());//المعرف موجود مسبق
        }
        Connection con = con();
        try { // اداة لتجهيز الاستعلام
            con.setAutoCommit(false);// الغاء خاصية الحفظ التلقاىي
            try (PreparedStatement ps = con.prepareStatement(//يطلب تجهيز امر استعلام
                "INSERT INTO students (id, full_name, email, phone, level, major, scholarship, status) "
              + "VALUES (?,?,?,?,?,?,?,?)")) {// ترجع object الامر المجهز
                ps.setString(1, a.getId()); // ضيف قيمه نصيه للاستعلام
                ps.setString(2, a.getFullName());
                ps.setString(3, a.getEmail());
                ps.setString(4, a.getPhone());
                ps.setString(5, a.getLevel()); //  دوال تستخدم لتمرير قيم للاستعلام
                ps.setString(6, a.getMajor()); // موجودين داخل اوضمن مكتبة JDBC
                ps.setBoolean(7, a.isScholarship());
                ps.setString(8, a.getStatus());
                ps.executeUpdate();// تنفيد امر الاستعلام المجهز
            }
            try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO student_courses (student_id, course) VALUES (?,?)")) {
                for (String c : a.getCourses()) {
                    ps.setString(1, a.getId());
                    ps.setString(2, c);
                    ps.addBatch();// تضيف لامر المجهز الي مجموعة تنفيد
                }
                ps.executeBatch();// تنفد امر لاستعلام المجهز
            }
            con.commit(); // اعتمد التغيرات واحفظها نهايا
        } catch (SQLException e) { // التقط الخطء وتعامل معه
            try { con.rollback(); } catch (SQLException ignored) { }// في حالة حصل خطء يتراجع عن حفظ التغيرات
            throw new IllegalStateException("Erreur BD: " + e.getMessage(), e);
        } finally { // نفدهدا الجزء سواء حصل خطاء اولا
            try { con.setAutoCommit(true); } catch (SQLException ignored) { }
        }
        // Observer: notify all the observers// اخطار جميع المراقبين
        AccountEventManager.getInstance().publish(event, a);
    }

    // State: saves the new status of the account in the database
    public void updateStatus(StudentAccount a) { //  تحديث حالة حساب طالب داخل قاعدة البيانات
        try (PreparedStatement ps = con().prepareStatement(
                "UPDATE students SET status = ? WHERE id = ?")) {
            ps.setString(1, a.getStatus());
            ps.setString(2, a.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur BD: " + e.getMessage(), e);
        }
        // Observer: notify all the observers // ابلاغ جميع المراقبين بتغيير
        String event = switch (a.getStatus()) {
            case "ACTIVE" -> "ACTIVATED";
            case "SUSPENDED" -> "SUSPENDED";
            case "CLOSED" -> "CLOSED";
            default -> "UPDATED";
        };
        AccountEventManager.getInstance().publish(event, a);
    }

    public StudentAccount findById(String id) {  //  تجيب الحساب من قاعدة البيانات بل id
        try (PreparedStatement ps = con().prepareStatement("SELECT * FROM students WHERE id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { // يرجع مجموعة نتايج من قاعدة البيانات
                if (!rs.next()) return null;//  تحاول الانتقال الي اول صف من النتايج
        // true يوجد طالب 
                // Builder: rebuild the object from the database row // قاعدة البيانات ترجع  النتيجه على شكل جدول
                StudentAccount.Builder b = new StudentAccount.Builder(rs.getString("id"), rs.getString("full_name"), rs.getString("email"))
                    .phone(rs.getString("phone"))
                    .level(rs.getString("level"))
                    .major(rs.getString("major"))
                    .scholarship(rs.getBoolean("scholarship"))
                    .status(rs.getString("status"));

                try (PreparedStatement ps2 = con().prepareStatement(
                        "SELECT course FROM student_courses WHERE student_id = ?")) {
                    ps2.setString(1, id);
                    try (ResultSet rs2 = ps2.executeQuery()) {
                        while (rs2.next()) b.course(rs2.getString("course"));
                    }
                }
                return b.build();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur BD: " + e.getMessage(), e);
        }
    }

    // returns all the accounts (used by the export) // ترجع جميع الحسابات الموجوده في قاعدة البيانات
    public List<StudentAccount> findAll() {
        List<String> ids = new ArrayList<>();
        try (Statement st = con().createStatement(); // تستدعي اداه لتنفيد الاستعلام
             ResultSet rs = st.executeQuery("SELECT id FROM students ORDER BY id")) { //  تنفيد استعلام قراة بيانات
            while (rs.next()) ids.add(rs.getString("id")); // تنتقل للسطر الاول
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur BD: " + e.getMessage(), e);
        }
        List<StudentAccount> result = new ArrayList<>();
        for (String id : ids) result.add(findById(id));
        return result;
    }

    public int count() {
        try (Statement st = con().createStatement(); // تستدعي اداة لي انشاء الاسنعلام
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM students")) { // احسب عدد الصفوف الموجوده داخل جدول الطلاب
            rs.next();
            return rs.getInt(1); // ناخد قيمة اول صف
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur BD: " + e.getMessage(), e);
        }
    }

    // removes every account (used by the demos)// تستخدم في العروض التجريبيه
    public void deleteAll() {
        try (Statement st = con().createStatement()) {// اداة جاهزه لتنفيد اوامر الاستعلام
            st.executeUpdate("DELETE FROM students");
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur BD: " + e.getMessage(), e);
        }
    }
}