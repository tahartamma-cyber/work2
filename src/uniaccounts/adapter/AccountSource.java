package uniaccounts.adapter;
// نمط المحول :يحول طرية التعامل مع بيانات النظام القديم لي تناسب النظام الجديد
import java.util.List;
import uniaccounts.model.StudentAccount;
//  تمثل الشكل  الدي يتوقعه نظامنا الجديد للحصول على الحسابات 
//   تحدد الطريقه الموحده التي نريد من خلالها الحصول على بيانات الطلاب مهما كان مصدرالبيانات
/** Pattern: Adapter. Role: Target (the interface that our system expects). */
public interface AccountSource { 
    List<StudentAccount> loadAccounts();
}