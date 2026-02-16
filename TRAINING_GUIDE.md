# دليل تدريبي شامل: مشروع إدارة جهات الاتصال (Contact Manager Backend)

---

## الفصل الأول: ما هو هذا المشروع؟ (الصورة الكبيرة)

### الفكرة ببساطة

تخيّل أن لديك **دفتر هاتف** ورقي تكتب فيه أسماء أصدقائك وأرقامهم. هذا المشروع هو نفس الفكرة، لكن بدل الدفتر الورقي، بنينا **برنامجًا** يعمل على الإنترنت يسمح لك بـ:

- **إضافة** جهة اتصال جديدة (اسم، إيميل، رقم هاتف)
- **عرض** كل جهات الاتصال أو جهة اتصال واحدة
- **تعديل** بيانات جهة اتصال موجودة
- **حذف** جهة اتصال لم تعد بحاجة إليها

لكن هذا الدفتر ليس مفتوحًا للجميع! فيه نظام **حماية**: كل شخص يريد استخدامه لازم يسجّل حسابًا ويسجّل دخوله أولاً. وهناك نوعان من المستخدمين:

- **ADMIN** (المدير): يقدر يضيف ويعدّل ويحذف جهات الاتصال
- **USER** (مستخدم عادي): يقدر **يشوف** فقط، لكن لا يقدر يضيف أو يعدّل أو يحذف

### تشبيه من الحياة اليومية

فكّر في المشروع كأنه **مكتبة**:
- **الباب الأمامي** = نقطة الدخول (تسجيل الدخول)
- **بطاقة المكتبة** = رمز الدخول (JWT Token) - بدونها لا تدخل
- **أمين المكتبة** (ADMIN) = يقدر يضيف كتب جديدة، يعدّل معلوماتها، أو يحذفها
- **الزائر** (USER) = يقدر يتصفّح الكتب ويقرأها فقط
- **دفاتر السجل** = قاعدة البيانات التي تحفظ كل المعلومات

### ما التقنيات المستخدمة؟

| التقنية | وظيفتها | تشبيه من الحياة |
|---------|---------|-----------------|
| **Java 17** | لغة البرمجة الأساسية | اللغة التي نكتب بها |
| **Spring Boot 4** | الإطار (Framework) الذي يسهّل بناء التطبيق | مثل القالب الجاهز لبناء بيت - بدل ما تبني كل شيء من الصفر |
| **Oracle Database** | قاعدة البيانات - تخزّن المعلومات | مثل الخزنة التي تحفظ فيها أوراقك المهمة |
| **Spring Security + JWT** | نظام الحماية والتحقق من الهوية | مثل حارس الأمن + بطاقة الدخول |
| **Flyway** | أداة تدير تغييرات قاعدة البيانات | مثل سجل التعديلات على مخطط المبنى |
| **MapStruct** | يحوّل البيانات من شكل لآخر | مثل المترجم بين لغتين |
| **Lombok** | يختصر كتابة كود متكرر | مثل الاختصارات على لوحة المفاتيح |
| **Maven** | يدير المكتبات والتبعيات | مثل مدير المشتريات - يجيب لك كل الأدوات التي تحتاجها |

---

## الفصل الثاني: هيكل المشروع (خريطة الملفات)

### النظرة العامة

المشروع مقسّم إلى **3 أقسام رئيسية** (packages):

```
edu.qou.contact.manager.app.backend/
│
├── auth/          ← كل ما يتعلق بالتسجيل وتسجيل الدخول والحماية
│   ├── config/        ← إعدادات الأمان
│   ├── controller/    ← نقاط الدخول (APIs) للتسجيل والدخول
│   ├── filter/        ← فلتر يتحقق من رمز الدخول (JWT) في كل طلب
│   ├── handler/       ← يتعامل مع أخطاء الحماية
│   ├── model/         ← الكيانات والبيانات المنقولة (Entity + DTOs)
│   ├── repository/    ← التواصل مع قاعدة البيانات
│   └── service/       ← منطق العمل (Business Logic)
│
├── contact/       ← كل ما يتعلق بإدارة جهات الاتصال
│   ├── controller/    ← نقاط الدخول (APIs) لعمليات CRUD
│   ├── model/         ← الكيانات والبيانات المنقولة
│   ├── repository/    ← التواصل مع قاعدة البيانات
│   └── service/       ← منطق العمل
│
└── common/        ← أشياء مشتركة يستخدمها الجميع
    ├── entity/        ← الكيان الأساسي المشترك
    └── exception/     ← التعامل مع الأخطاء
```

### تشبيه: المشروع كشركة

تخيّل الشركة فيها 3 أقسام:
- **قسم الأمن** (`auth`) = مسؤول عن من يدخل ومن يخرج
- **قسم العمليات** (`contact`) = يقوم بالعمل الفعلي (إدارة جهات الاتصال)
- **الخدمات المشتركة** (`common`) = أشياء يحتاجها الجميع (مثل قوالب النماذج ونظام الشكاوى)

### نمط الطبقات (Layered Architecture)

كل قسم (auth و contact) مبني على نفس النمط المكوّن من 4 طبقات:

```
        الطلب من المستخدم
              ↓
     ┌─────────────────┐
     │   Controller     │  ← يستقبل الطلب ويردّ النتيجة
     └────────┬────────┘
              ↓
     ┌─────────────────┐
     │    Service       │  ← ينفّذ منطق العمل (القرارات)
     └────────┬────────┘
              ↓
     ┌─────────────────┐
     │   Repository     │  ← يتكلم مع قاعدة البيانات
     └────────┬────────┘
              ↓
     ┌─────────────────┐
     │    Database      │  ← تخزين البيانات
     └─────────────────┘
```

**تشبيه: المطعم**
- **Controller** = النادل (Waiter) - يأخذ الطلب من الزبون ويعيد له الأكل
- **Service** = الشيف (Chef) - يقرّر كيف يطبخ الأكل وينفّذ الوصفة
- **Repository** = أمين المخزن - يجيب المكونات من المخزن أو يخزّن شيء جديد
- **Database** = المخزن (الثلاجة) - فيه كل المكونات محفوظة

---

## الفصل الثالث: قاعدة البيانات (المخزن)

### ما هي قاعدة البيانات؟

قاعدة البيانات هي **المكان الذي تُحفظ فيه كل المعلومات بشكل دائم**. حتى لو أطفأت الخادم (Server) وشغّلته مرة ثانية، البيانات تبقى محفوظة.

### الجداول (Tables)

المشروع فيه **جدولان** أساسيان. فكّر في الجدول كأنه **جدول Excel**:

#### جدول المستخدمين (`users`)

| العمود | النوع | الوصف | إلزامي؟ |
|--------|------|-------|---------|
| `id` | رقم | المعرّف الفريد لكل مستخدم (يتولّد تلقائيًا) | نعم |
| `email` | نص | البريد الإلكتروني (لا يتكرر) | نعم |
| `password` | نص | كلمة المرور (مشفّرة) | نعم |
| `first_name` | نص | الاسم الأول | نعم |
| `last_name` | نص | اسم العائلة | نعم |
| `role` | نص | الدور: ADMIN أو USER | نعم (الافتراضي USER) |
| `created_at` | تاريخ/وقت | متى أُنشئ الحساب | نعم |
| `updated_at` | تاريخ/وقت | متى آخر تعديل | نعم |
| `created_by` | نص | من أنشأ الحساب | لا |
| `updated_by` | نص | من عدّل آخر مرة | لا |

#### جدول جهات الاتصال (`contacts`)

| العمود | النوع | الوصف | إلزامي؟ |
|--------|------|-------|---------|
| `id` | رقم | المعرّف الفريد | نعم     |
| `first_name` | نص | الاسم الأول | نعم     |
| `last_name` | نص | اسم العائلة | نعم     |
| `email` | نص | البريد الإلكتروني | نعم     |
| `phone` | نص | رقم الهاتف | لا      |
| `notes` | نص | ملاحظات | لا      |
| `created_at` | تاريخ/وقت | متى أُنشئ | نعم     |
| `updated_at` | تاريخ/وقت | متى آخر تعديل | نعم     |
| `created_by` | نص | من أنشأ | لا      |
| `updated_by` | نص | من عدّل | لا      |

### كيف تُنشأ هذه الجداول؟ (Flyway)

بدل ما ننشئ الجداول يدويًا في كل مرة، نستخدم أداة اسمها **Flyway**. فكّر فيها كـ**سجل تعديلات**:

الملف `V1__create_tables.sql`:
```sql
-- أولاً: نُنشئ عدّادات تلقائية للمعرّفات
CREATE SEQUENCE users_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE contacts_seq START WITH 1 INCREMENT BY 1;

-- ثانياً: نُنشئ جدول المستخدمين
CREATE TABLE users (
    id         NUMBER DEFAULT users_seq.NEXTVAL NOT NULL,
    email      VARCHAR2(255) NOT NULL,
    password   VARCHAR2(255) NOT NULL,
    first_name VARCHAR2(100) NOT NULL,
    last_name  VARCHAR2(100) NOT NULL,
    role       VARCHAR2(20) DEFAULT 'USER' NOT NULL,
    -- ... باقي الأعمدة
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('ADMIN', 'USER'))
);
```

**شرح المصطلحات:**
- `SEQUENCE` = عدّاد تلقائي. كل ما نضيف مستخدم جديد، يعطيه رقم أكبر من السابق (1، 2، 3، ...)
- `PRIMARY KEY` = المفتاح الرئيسي - رقم فريد يميّز كل صف عن غيره (مثل رقم الهوية)
- `UNIQUE` = لا يمكن أن يتكرر (لا يوجد مستخدمان بنفس الإيميل)
- `NOT NULL` = لا يمكن تركه فارغاً
- `CHECK` = قيد يتحقق أن القيمة ضمن خيارات محددة

### التلاعب بالمتغيرات - ماذا يحدث لو...؟

- **لو حذفت `UNIQUE` من عمود `email`؟** ← سيسمح النظام بتسجيل حسابين بنفس الإيميل! كارثة
- **لو غيّرت `NOT NULL` لعمود `password` إلى NULL مسموح؟** ← يمكن إنشاء حسابات بدون كلمة مرور! ثغرة أمنية خطيرة
- **لو غيّرت `DEFAULT 'USER'` إلى `DEFAULT 'ADMIN'`؟** ← كل من يسجّل حسابًا جديدًا سيكون مديرًا تلقائيًا! فوضى

---

## الفصل الرابع: الكيانات (Entities) - تمثيل البيانات في Java

### ما هو الكيان (Entity)؟

الكيان هو **فئة Java (Class)** تمثّل جدولاً في قاعدة البيانات. كل **كائن (Object)** من هذه الفئة يمثّل **صفاً واحداً** في الجدول.

### الكيان الأساسي المشترك (BaseEntity)

بما أن كلا الجدولين يتشاركان حقول التتبع (created_at, updated_at, ...)، أنشأنا كياناً أساسيًّا يرثه الآخرون:

```java
// هذا الكيان لا يُنشئ جدولاً بنفسه، بل يعطي حقوله للكيانات التي ترثه
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class) // يملأ الحقول تلقائياً
public abstract class BaseEntity {

    @CreatedDate                              // يُملأ تلقائياً بتاريخ الإنشاء
    @Column(name = "created_at", updatable = false) // لا يتغيّر بعد الإنشاء
    private Instant createdAt;

    @LastModifiedDate                         // يتحدّث تلقائياً مع كل تعديل
    @Column(name = "updated_at")
    private Instant updatedAt;

    @CreatedBy                                // يُملأ تلقائياً باسم المُنشئ
    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @LastModifiedBy                           // يتحدّث تلقائياً باسم آخر معدّل
    @Column(name = "updated_by")
    private String updatedBy;
}
```

**تشبيه**: BaseEntity مثل **قالب فورم** جاهز فيه تاريخ ووقت والاسم. كل نموذج جديد (User, Contact) يأخذ نسخة من هذا القالب ويضيف عليها حقوله الخاصة.

### كيان المستخدم (User Entity)

```java
@Entity(name = "User")          // أخبر Spring أن هذا كيان (يمثل جدول)
@Table(name = "users")          // اسم الجدول في قاعدة البيانات
public class User extends BaseEntity implements UserDetails {
    // يرث من BaseEntity ← حقول التتبع
    // ينفّذ UserDetails ← لأن Spring Security يحتاج هذا الشكل للتعرف على المستخدم

    @Id  // هذا هو المفتاح الرئيسي
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_seq")
    private Long id;

    @Column(nullable = false, unique = true)  // لا يتكرر ولا يكون فارغاً
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, length = 20)
    private String role;   // "ADMIN" أو "USER"

    // هذه الدالة مطلوبة من UserDetails
    // تخبر Spring Security بصلاحيات هذا المستخدم
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
        // لو role = "ADMIN" ← ترجع "ROLE_ADMIN"
        // لو role = "USER"  ← ترجع "ROLE_USER"
    }

    @Override
    public String getUsername() {
        return email;  // نستخدم الإيميل كاسم مستخدم
    }
}
```

**لماذا `implements UserDetails`؟**

Spring Security لا يعرف شكل المستخدم في مشروعك. قد يكون عندك اسم مستخدم أو إيميل أو رقم هاتف. فـ`UserDetails` هي "عقد" (Interface) يقول: "أنا أحتاج منك أن توفّر لي هذه المعلومات عن المستخدم:
- اسم المستخدم (`getUsername()`)
- كلمة المرور (`getPassword()`)
- صلاحياته (`getAuthorities()`)

وأنت تقرر كيف توفّرها.

### التلاعب بالمتغيرات:

- **لو حذفت `implements UserDetails` من User؟** ← Spring Security لن يعرف كيف يتعامل مع المستخدم، ولن يعمل تسجيل الدخول
- **لو غيّرت `getUsername()` ليرجع `firstName` بدل `email`؟** ← تسجيل الدخول سيكون بالاسم الأول بدل الإيميل (لكن الأسماء قد تتكرر!)
- **لو أزلت `"ROLE_"` من `getAuthorities()`؟** ← لن تعمل صلاحية `hasRole('ADMIN')` لأن Spring Security يتوقع البادئة `ROLE_`

### كيان جهة الاتصال (Contact Entity)

```java
@Entity(name = "Contact")
@Table(name = "contacts")
public class Contact extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "contacts_seq")
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(length = 500)
    private String notes;
}
```

---

## الفصل الخامس: نقل البيانات بأمان (DTOs و Mappers)

### المشكلة: لماذا لا نرسل الكيان مباشرة؟

تخيّل أنك تعمل في بنك. عميل يسأل: "أعطني بيانات حسابي." هل تعطيه **الملف الكامل** الذي يتضمن كلمة سر الحساب والملاحظات الداخلية؟ طبعاً لا! تعطيه **نسخة منقّحة** فيها فقط المعلومات المسموح له برؤيتها.

هذا بالضبط ما يفعله **DTO** (Data Transfer Object = كائن نقل البيانات).

### أنواع DTOs في المشروع

#### DTOs الخاصة بالتسجيل والدخول:

```java
// ما يرسله المستخدم عند تسجيل الدخول
public record LoginRequest(
    @NotBlank String email,        // @NotBlank = لا يمكن أن يكون فارغاً
    @NotBlank String password
) {}

// ما يرسله المستخدم عند إنشاء حساب جديد
public record RegisterRequest(
    @NotBlank String firstName,
    @NotBlank String lastName,
    @NotBlank @Email String email,           // @Email = لازم يكون بصيغة إيميل صحيحة
    @NotBlank @Size(min = 6) String password // @Size(min=6) = على الأقل 6 أحرف
) {}

// ما يُرجعه الخادم بعد تسجيل الدخول أو التسجيل
public record AuthResponse(
    String token,           // رمز الدخول JWT
    UserResponse user       // بيانات المستخدم (بدون كلمة المرور!)
) {}

// بيانات المستخدم المنقّحة (الآمنة للإرسال)
public record UserResponse(
    Long id,
    String email,
    String firstName,
    String lastName,
    String role
    // لاحظ: لا يوجد password هنا!
) {}
```

**ما هو `record`؟** هو نوع خاص من الفئات في Java يُنشئ تلقائياً: constructor، getters، equals، hashCode، toString. مثالي لنقل البيانات لأنه مختصر ولا يمكن تعديله بعد إنشائه (immutable).

#### DTOs الخاصة بجهات الاتصال:

```java
// ما يرسله المستخدم عند إضافة/تعديل جهة اتصال
public record ContactRequest(
    @NotBlank @Size(min = 2, max = 50) String firstName,
    @NotBlank @Size(min = 2, max = 50) String lastName,
    @NotBlank @Email String email,
    @Size(max = 20) String phone,
    @Size(max = 500) String notes
) {}

// ما يُرجعه الخادم
public record ContactResponse(
    Long id,
    String firstName,
    String lastName,
    String email,
    String phone,
    String notes,
    Instant createdAt,
    Instant updatedAt
) {}
```

### المحوّلات (Mappers) - الترجمة بين الأشكال

**MapStruct** يكتب كود التحويل تلقائياً. بدل أن تكتب يدوياً:
```java
// بدون MapStruct - كتابة يدوية مملة!
ContactResponse response = new ContactResponse(
    contact.getId(),
    contact.getFirstName(),
    contact.getLastName(),
    // ... كل حقل لوحده
);
```

نكتب فقط:
```java
@Mapper(componentModel = "spring")
public interface ContactMapper {
    // حوّل من ContactRequest إلى Contact (تجاهل id وحقول التتبع)
    @Mapping(target = "id", ignore = true)
    Contact toContact(ContactRequest request);

    // حوّل من Contact إلى ContactResponse
    ContactResponse toContactResponse(Contact contact);

    // حدّث Contact موجود من ContactRequest
    @Mapping(target = "id", ignore = true)
    void updateContactFromRequest(ContactRequest request, @MappingTarget Contact contact);
}
```

MapStruct يولّد الكود الكامل تلقائياً في وقت الترجمة (Compile Time).

### تشبيه: تدفق البيانات

```
المستخدم يرسل JSON ──→ ContactRequest (DTO)
                              ↓ (Mapper يحوّل)
                         Contact (Entity)
                              ↓ (Repository يحفظ)
                         قاعدة البيانات
                              ↓ (Repository يسترجع)
                         Contact (Entity)
                              ↓ (Mapper يحوّل)
                         ContactResponse (DTO)
المستخدم يستقبل JSON ←───────┘
```

### التلاعب بالمتغيرات:

- **لو أرسلنا User Entity مباشرة بدون DTO؟** ← كلمة المرور المشفّرة ستظهر في الاستجابة! ثغرة أمنية
- **لو أزلت `@NotBlank` من حقل email في LoginRequest؟** ← يمكن إرسال طلب دخول بإيميل فارغ
- **لو أزلت `@Size(min = 6)` من password في RegisterRequest؟** ← يمكن إنشاء حساب بكلمة مرور حرف واحد

---

## الفصل السادس: طبقة الوصول لقاعدة البيانات (Repository)

### ما هو الـ Repository؟

الـ Repository هو **الوسيط بين الكود وقاعدة البيانات**. بدل ما تكتب SQL يدوياً، تستخدم دوال جاهزة.

```java
public interface UserRepository extends JpaRepository<User, Long> {
    // JpaRepository يوفّر تلقائياً:
    // - save(user)          ← حفظ مستخدم
    // - findById(id)        ← البحث برقم المعرّف
    // - findAll()           ← جلب الكل
    // - delete(user)        ← حذف مستخدم
    // - count()             ← عدد المستخدمين

    // دوال مخصصة نكتبها نحن:
    Optional<User> findByEmail(String email);     // البحث بالإيميل
    boolean existsByEmail(String email);          // هل يوجد هذا الإيميل؟
}
```

```java
public interface ContactRepository extends JpaRepository<Contact, Long> {
    // لا نحتاج دوال مخصصة - الدوال الجاهزة كافية!
}
```

**كيف يعمل السحر؟** Spring Data JPA يقرأ اسم الدالة ويفهم ماذا تريد:
- `findByEmail` ← يترجمها إلى: `SELECT * FROM users WHERE email = ?`
- `existsByEmail` ← يترجمها إلى: `SELECT COUNT(*) > 0 FROM users WHERE email = ?`

لا تحتاج كتابة سطر واحد من SQL!

### التلاعب بالمتغيرات:

- **لو غيّرت `JpaRepository<User, Long>` إلى `JpaRepository<User, String>`؟** ← خطأ! لأن `id` في User هو `Long` وليس `String`. الرقم الثاني يجب أن يطابق نوع المفتاح الرئيسي
- **لو كتبت `findByFirstName` بدل `findByEmail`؟** ← سيبحث بالاسم الأول بدل الإيميل. Spring يفهم من الاسم!

---

## الفصل السابع: طبقة الخدمات (Service) - عقل المشروع

### لماذا نحتاج طبقة Service؟

الـ Controller يستقبل الطلب، والـ Repository يتكلم مع قاعدة البيانات. لكن أين **القرارات**؟ أين **المنطق**؟

مثال: عند تسجيل مستخدم جديد، يجب أن:
1. نتحقق إذا الإيميل مستخدم من قبل
2. نشفّر كلمة المرور
3. نحفظ المستخدم
4. نولّد رمز JWT
5. نرجع الاستجابة

كل هذا المنطق يعيش في طبقة **Service**.

### خدمة التسجيل والدخول (AuthServiceImpl)

```java
@Service                        // أخبر Spring أن هذا خدمة
@RequiredArgsConstructor        // Lombok ينشئ Constructor تلقائياً
@Transactional(readOnly = true) // افتراضياً: عمليات قراءة فقط
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;
```

#### عملية تسجيل الدخول (Login):

```java
public AuthResponse login(LoginRequest request) {
    // الخطوة 1: حاول التحقق من الإيميل وكلمة المرور
    var authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.email(), request.password())
    );
    // لو فشل التحقق ← يرمي BadCredentialsException تلقائياً ← 401

    // الخطوة 2: استخرج بيانات المستخدم
    User user = (User) authentication.getPrincipal();

    // الخطوة 3: أنشئ رمز JWT
    String token = jwtService.generateToken(user);

    // الخطوة 4: أرجع الرمز + بيانات المستخدم
    return new AuthResponse(token, userMapper.toUserResponse(user));
}
```

**تشبيه**: مثل دخول فندق:
1. تعطي بطاقة الهوية لموظف الاستقبال (email + password)
2. يتحقق من حجزك في النظام (authenticate)
3. لو تم التحقق، يعطيك كرت الغرفة (JWT token)
4. تستخدم الكرت للدخول لغرفتك ولكل مرافق الفندق

#### عملية التسجيل (Register):

```java
@Transactional  // هذه عملية كتابة - تحتاج Transaction
public AuthResponse register(RegisterRequest request) {
    // الخطوة 1: تحقق أن الإيميل غير مستخدم
    if (userRepository.existsByEmail(request.email())) {
        throw new DuplicateResourceException("An account with this email already exists.");
    }

    // الخطوة 2: أنشئ كائن User جديد
    User user = User.builder()
            .email(request.email())
            .password(passwordEncoder.encode(request.password())) // شفّر كلمة المرور!
            .firstName(request.firstName())
            .lastName(request.lastName())
            .role("USER")            // المستخدم الجديد دائماً USER (وليس ADMIN)
            .build();

    // الخطوة 3: احفظ في قاعدة البيانات
    user = userRepository.save(user);

    // الخطوة 4: أنشئ رمز JWT
    String token = jwtService.generateToken(user);

    // الخطوة 5: أرجع الرمز + بيانات المستخدم
    return new AuthResponse(token, userMapper.toUserResponse(user));
}
```

**لماذا `passwordEncoder.encode()`؟**

لا نحفظ كلمة المرور كما هي أبداً! لو قال المستخدم كلمة مروره `password`، نحوّلها إلى شيء مثل:
`$2a$10$N9qo8uLOickgx2ZMRZoMye...`

لماذا؟ لأنه لو اخترق أحد قاعدة البيانات، لن يستطيع معرفة كلمات المرور الأصلية. هذا التشفير أحادي الاتجاه (يعني يمكنك التشفير لكن لا يمكنك فك التشفير).

### خدمة جهات الاتصال (ContactServiceImpl)

```java
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;
    private final ContactMapper contactMapper;

    // جلب كل جهات الاتصال
    public List<ContactResponse> getAllContacts() {
        return contactRepository.findAll()     // 1. جلب الكل من قاعدة البيانات
                .stream()                      // 2. حوّلها لتيار (Stream)
                .map(contactMapper::toContactResponse)  // 3. حوّل كل واحدة إلى DTO
                .toList();                     // 4. اجمعها في قائمة
    }

    // جلب جهة اتصال بالمعرّف
    public ContactResponse getContactById(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Contact with id " + id + " not found"));
        // orElseThrow = لو ما لقيتها ← ارمِ خطأ 404
        return contactMapper.toContactResponse(contact);
    }

    // إنشاء جهة اتصال جديدة
    @Transactional  // عملية كتابة
    public ContactResponse createContact(ContactRequest request) {
        Contact contact = contactMapper.toContact(request);  // حوّل DTO ← Entity
        contact = contactRepository.save(contact);           // احفظ في قاعدة البيانات
        return contactMapper.toContactResponse(contact);     // حوّل Entity ← DTO
    }

    // تحديث جهة اتصال
    @Transactional
    public ContactResponse updateContact(Long id, ContactRequest request) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Contact with id " + id + " not found"));
        contactMapper.updateContactFromRequest(request, contact); // حدّث الحقول
        contact = contactRepository.save(contact);
        return contactMapper.toContactResponse(contact);
    }

    // حذف جهة اتصال
    @Transactional
    public void deleteContact(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Contact with id " + id + " not found"));
        contactRepository.delete(contact);
    }
}
```

### ما معنى `@Transactional`؟

**تشبيه**: تحويل بنكي.

عندما تحوّل مبلغاً من حساب لآخر، لازم تحصل عمليتان:
1. خصم المبلغ من حسابك
2. إضافة المبلغ لحساب المستلم

ماذا لو نجحت العملية الأولى وفشلت الثانية؟ تضيع فلوسك!

`@Transactional` تضمن أن **كل العمليات تنجح معاً أو تفشل معاً**. لو حصل خطأ في أي خطوة، تُلغى كل التغييرات.

`@Transactional(readOnly = true)` تخبر قاعدة البيانات: "أنا أقرأ فقط ولن أعدّل شيئاً" - وهذا يجعل القراءة أسرع.

### التلاعب بالمتغيرات:

- **لو أزلت فحص `existsByEmail` من التسجيل؟** ← سيحاول حفظ مستخدمين بنفس الإيميل، وسيرمي قاعدة البيانات خطأ قبيحاً بدل رسالة واضحة
- **لو أزلت `passwordEncoder.encode()`؟** ← كلمة المرور تُحفظ كنص عادي. كارثة أمنية!
- **لو غيّرت `.role("USER")` إلى `.role("ADMIN")` في التسجيل؟** ← كل مستخدم جديد يصبح مديراً تلقائياً
- **لو أزلت `@Transactional` من `deleteContact`؟** ← في أغلب الحالات يعمل، لكن ممكن تحدث مشاكل في التوقيت (concurrency) في بيئة إنتاج

---

## الفصل الثامن: نقاط الدخول (Controllers) - الواجهة مع العالم الخارجي

### ما هو Controller؟

الـ Controller هو **نقطة الاتصال بين التطبيق والعالم الخارجي**. يستقبل طلبات HTTP ويردّ عليها.

### واجهة جهات الاتصال (ContactController)

```java
@RestController                    // هذا Controller يرجع JSON (وليس صفحات HTML)
@RequestMapping("/contacts")       // كل الروابط تبدأ بـ /contacts
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    // GET /api/contacts ← جلب كل جهات الاتصال
    @GetMapping
    public ResponseEntity<List<ContactResponse>> getAllContacts() {
        return ResponseEntity.ok(contactService.getAllContacts());
        // ResponseEntity.ok = رمز حالة 200 (نجاح)
    }

    // GET /api/contacts/5 ← جلب جهة اتصال رقم 5
    @GetMapping("/{id}")
    public ResponseEntity<ContactResponse> getContactById(@PathVariable Long id) {
        return ResponseEntity.ok(contactService.getContactById(id));
        // @PathVariable = خذ قيمة {id} من الرابط
    }

    // POST /api/contacts ← إنشاء جهة اتصال جديدة (للمدير فقط)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")  // فقط ADMIN يقدر ينفّذ هذا
    public ResponseEntity<ContactResponse> createContact(
            @Valid @RequestBody ContactRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)  // رمز حالة 201 (تم الإنشاء)
                .body(contactService.createContact(request));
        // @Valid = تحقق من القيود (NotBlank, Size, ...)
        // @RequestBody = حوّل JSON القادم إلى كائن Java
    }

    // PUT /api/contacts/5 ← تحديث جهة اتصال رقم 5 (للمدير فقط)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContactResponse> updateContact(
            @PathVariable Long id,
            @Valid @RequestBody ContactRequest request) {
        return ResponseEntity.ok(contactService.updateContact(id, request));
    }

    // DELETE /api/contacts/5 ← حذف جهة اتصال رقم 5 (للمدير فقط)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteContact(@PathVariable Long id) {
        contactService.deleteContact(id);
        return ResponseEntity.noContent().build();  // رمز حالة 204 (تم بدون محتوى)
    }
}
```

### خريطة كل نقاط الدخول (API Endpoints)

| الطريقة | الرابط | الوصف | من يقدر يستخدمها؟ | رمز النجاح |
|---------|--------|-------|-------------------|-----------|
| `POST` | `/api/auth/register` | تسجيل حساب جديد | الجميع | 201 |
| `POST` | `/api/auth/login` | تسجيل الدخول | الجميع | 200 |
| `POST` | `/api/auth/logout` | تسجيل الخروج | الجميع | 200 |
| `GET` | `/api/contacts` | جلب كل جهات الاتصال | أي مستخدم مسجّل دخوله | 200 |
| `GET` | `/api/contacts/{id}` | جلب جهة اتصال محددة | أي مستخدم مسجّل دخوله | 200 |
| `POST` | `/api/contacts` | إنشاء جهة اتصال | ADMIN فقط | 201 |
| `PUT` | `/api/contacts/{id}` | تحديث جهة اتصال | ADMIN فقط | 200 |
| `DELETE` | `/api/contacts/{id}` | حذف جهة اتصال | ADMIN فقط | 204 |

### أمثلة عملية - كيف يبدو الطلب والاستجابة؟

#### مثال 1: تسجيل حساب جديد

**الطلب:**
```http
POST /api/auth/register
Content-Type: application/json

{
    "firstName": "أحمد",
    "lastName": "محمد",
    "email": "ahmad@example.com",
    "password": "mypassword123"
}
```

**الاستجابة (نجاح - 201):**
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSw...",
    "user": {
        "id": 1,
        "email": "ahmad@example.com",
        "firstName": "أحمد",
        "lastName": "محمد",
        "role": "USER"
    }
}
```

#### مثال 2: تسجيل الدخول (فشل)

**الطلب:**
```http
POST /api/auth/login
Content-Type: application/json

{
    "email": "ahmad@example.com",
    "password": "wrong_password"
}
```

**الاستجابة (فشل - 401):**
```json
{
    "status": 401,
    "error": "Unauthorized",
    "message": "Invalid email or password."
}
```

#### مثال 3: إنشاء جهة اتصال (كمدير)

**الطلب:**
```http
POST /api/contacts
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{
    "firstName": "سارة",
    "lastName": "علي",
    "email": "sara@example.com",
    "phone": "0599999999",
    "notes": "زميلة العمل"
}
```

**الاستجابة (نجاح - 201):**
```json
{
    "id": 1,
    "firstName": "سارة",
    "lastName": "علي",
    "email": "sara@example.com",
    "phone": "0599999999",
    "notes": "زميلة العمل",
    "createdAt": "2026-02-12T10:30:00Z",
    "updatedAt": "2026-02-12T10:30:00Z"
}
```

#### مثال 4: طلب مرفوض (مستخدم عادي يحاول الإنشاء)

**الاستجابة (403):**
```json
{
    "status": 403,
    "error": "Forbidden",
    "message": "Access denied"
}
```

### التلاعب بالمتغيرات:

- **لو أزلت `@PreAuthorize("hasRole('ADMIN')")` من `createContact`؟** ← أي مستخدم مسجّل دخوله يقدر يضيف جهات اتصال
- **لو غيّرت `@PostMapping` إلى `@GetMapping` في `createContact`؟** ← لإنشاء جهة اتصال، يجب إرسال طلب GET بدل POST (وهذا مخالف لمعايير REST)
- **لو أزلت `@Valid`؟** ← لن يتم التحقق من البيانات المرسلة، ويمكن إرسال بيانات فارغة أو غير صالحة

---

## الفصل التاسع: نظام الحماية (Security) - حارس المشروع

هذا هو **الجزء الأهم والأكثر تعقيداً** في المشروع. لنفككه ببطء.

### ما هو JWT؟

**JWT** = JSON Web Token (رمز ويب بصيغة JSON)

**تشبيه**: تذكرة دخول مدينة ملاهي.

عندما تشتري التذكرة (= تسجّل دخولك):
1. يُكتب عليها **اسمك ونوع التذكرة** (VIP أو عادية) = البيانات (Claims)
2. يُختم عليها **ختم رسمي** لا يمكن تزويره = التوقيع (Signature)
3. مكتوب عليها **تاريخ انتهاء** = انتهاء الصلاحية (Expiration)

كل ما تريد الدخول للعبة، تُري حارس اللعبة تذكرتك. الحارس:
- يتحقق أن الختم صحيح (التوقيع)
- يتحقق أن التذكرة لم تنتهِ صلاحيتها
- يشوف نوع تذكرتك (VIP يدخل كل الألعاب، العادي بعض الألعاب فقط)

### كيف يُنشأ رمز JWT؟

```java
public String generateToken(User user) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("id", user.getId());       // ضع معرّف المستخدم في الرمز
    claims.put("role", user.getRole());   // ضع دوره (ADMIN/USER)

    return Jwts.builder()
            .setClaims(claims)                           // البيانات الإضافية
            .setSubject(user.getEmail())                 // الإيميل كموضوع رئيسي
            .setIssuedAt(new Date())                     // تاريخ الإنشاء = الآن
            .setExpiration(new Date(
                System.currentTimeMillis() + jwtProperties.getExpiration()))
                                                         // تاريخ الانتهاء
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                                                         // وقّع بالمفتاح السري
            .compact();                                  // ابنِ النص النهائي
}
```

الرمز الناتج يبدو مثل هذا:
```
eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwicm9sZSI6IkFETUlOIn0.abc123...
```

لاحظ أنه مكوّن من **3 أجزاء** مفصولة بنقطة:
1. **Header** (الرأس): نوع الخوارزمية المستخدمة
2. **Payload** (الحمولة): البيانات (الإيميل، الدور، تاريخ الانتهاء)
3. **Signature** (التوقيع): يضمن أن لا أحد غيّر البيانات

### كيف يُتحقق من JWT في كل طلب؟ (JwtFilter)

هذا الفلتر يعمل **تلقائياً مع كل طلب** يصل للخادم:

```java
public class JwtFilter extends OncePerRequestFilter {
    // OncePerRequestFilter = ينفّذ مرة واحدة لكل طلب

    protected void doFilterInternal(HttpServletRequest request, ...) {
        // الخطوة 1: ابحث عن رأس Authorization في الطلب
        final String authHeader = request.getHeader("Authorization");

        // الخطوة 2: لو ما فيه رأس أو ما يبدأ بـ "Bearer " ← مرّر بدون تسجيل دخول
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // الخطوة 3: استخرج الرمز (بعد كلمة "Bearer ")
        final String jwt = authHeader.substring(7);
        // "Bearer eyJhbGci..." ← "eyJhbGci..."

        try {
            // الخطوة 4: استخرج الإيميل من الرمز
            final String email = jwtService.extractEmail(jwt);

            // الخطوة 5: لو الإيميل موجود ولم يسبق تسجيل الدخول في هذا الطلب
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // الخطوة 6: حمّل بيانات المستخدم من قاعدة البيانات
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                // الخطوة 7: تحقق أن الرمز صالح
                if (jwtService.isTokenValid(jwt, userDetails)) {
                    // الخطوة 8: سجّل المستخدم كـ"مسجّل دخوله" في هذا الطلب
                    UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (JwtException e) {
            // الرمز تالف أو منتهي الصلاحية ← تجاهل واستمر بدون تسجيل دخول
        }

        filterChain.doFilter(request, response);
    }
}
```

### تشبيه بصري لتدفق الطلب الكامل:

```
المستخدم يرسل طلب
       ↓
  ┌──────────────────────────┐
  │      JwtFilter           │  "هل معك بطاقة دخول؟"
  │                          │
  │  فيه Authorization؟      │── لا ──→ مرّر بدون تسجيل دخول
  │      ↓ نعم              │
  │  الرمز صالح؟             │── لا ──→ مرّر بدون تسجيل دخول
  │      ↓ نعم              │
  │  سجّل الدخول            │
  └──────────┬───────────────┘
             ↓
  ┌──────────────────────────┐
  │  SecurityFilterChain     │  "هل هذا الرابط يحتاج تسجيل دخول؟"
  │                          │
  │  /auth/login أو          │
  │  /auth/register?         │── نعم ──→ مرّر بدون تحقق
  │      ↓ لا               │
  │  مسجّل دخوله؟           │── لا ──→ 401 Unauthorized
  │      ↓ نعم              │
  │  مرّر                   │
  └──────────┬───────────────┘
             ↓
  ┌──────────────────────────┐
  │  @PreAuthorize           │  "هل عنده الصلاحية؟"
  │  (في بعض الدوال فقط)      │
  │                          │
  │  hasRole('ADMIN')?       │── لا ──→ 403 Forbidden
  │      ↓ نعم              │
  │  نفّذ العملية           │
  └──────────┬───────────────┘
             ↓
      الاستجابة ترجع للمستخدم
```

### إعدادات الحماية (SecurityConfiguration)

```java
@Configuration
@EnableWebSecurity        // فعّل نظام حماية الويب
@EnableMethodSecurity     // فعّل @PreAuthorize على مستوى الدوال
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
            // إعدادات CORS (مشاركة الموارد بين المصادر)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // إلغاء حماية CSRF (لأننا نستخدم JWT وليس Sessions)
            .csrf(AbstractHttpConfigurer::disable)

            // لا نستخدم جلسات (Stateless) - كل طلب مستقل
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // قواعد الوصول
            .authorizeHttpRequests(auth -> auth
                // هذان الرابطان مفتوحان للجميع (بدون تسجيل دخول)
                .requestMatchers("/auth/login", "/auth/register").permitAll()
                // كل شيء آخر يحتاج تسجيل دخول
                .anyRequest().authenticated())

            // معالجة أخطاء الحماية
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint)   // 401
                .accessDeniedHandler(accessDeniedHandler))           // 403

            // أضف فلتر JWT قبل الفلتر الافتراضي
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
```

### ما هو CORS ولماذا نحتاجه؟

**تشبيه**: تخيّل أن الواجهة الأمامية (Angular) تعمل على العنوان `localhost:4200`، والخادم الخلفي (Spring Boot) يعمل على `localhost:8080`.

المتصفح لديه قاعدة أمان تقول: "لا يمكن لصفحة من عنوان أن تطلب بيانات من عنوان مختلف" (نفس الأصل = Same Origin Policy).

CORS يقول للمتصفح: "لا بأس، أنا أسمح لـ`localhost:4200` بالتواصل معي."

```java
CorsConfiguration configuration = new CorsConfiguration();
configuration.setAllowedOrigins(List.of("http://localhost:4200"));
configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
configuration.setAllowCredentials(true);
```

### التلاعب بالمتغيرات:

- **لو أزلت `csrf(AbstractHttpConfigurer::disable)`؟** ← ستفشل كل طلبات POST/PUT/DELETE لأن CSRF يحتاج رمزاً خاصاً لا نستخدمه في API
- **لو غيّرت `STATELESS` إلى `IF_REQUIRED`؟** ← الخادم سيبدأ بإنشاء جلسات (Sessions) لكل مستخدم، مما يستهلك ذاكرة ويتعارض مع فلسفة JWT
- **لو أزلت `.permitAll()` من `/auth/login`؟** ← لن يستطيع أحد تسجيل الدخول! لأنك تحتاج تسجيل الدخول أولاً لتسجّل الدخول (دائرة مغلقة)
- **لو غيّرت مدة JWT من 10 دقائق إلى 30 يوماً؟** ← أمان أقل: لو سُرق الرمز، يظل صالحاً لشهر كامل
- **لو أزلت `addFilterBefore(jwtFilter, ...)`؟** ← لن يتم التحقق من JWT أبداً، وكل الطلبات ستُعامل كغير مسجّل دخولها

---

## الفصل العاشر: التعامل مع الأخطاء (Exception Handling)

### المشكلة

عندما يحدث خطأ في أي مكان بالمشروع، نحتاج أن:
1. لا يرى المستخدم رسالة خطأ تقنية مخيفة
2. يحصل على رسالة واضحة ومفيدة
3. يحصل على رمز حالة HTTP مناسب

### الحل: GlobalExceptionHandler

هذا الملف مثل **مركز الطوارئ** - يلتقط كل الأخطاء من كل أنحاء المشروع ويحوّلها لرسائل مرتبة:

```java
@ControllerAdvice  // اعترض كل الأخطاء من كل Controllers
public class GlobalExceptionHandler {

    // خطأ: بيانات دخول خاطئة
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(...) {
        return ResponseEntity.status(401)
            .body(new ErrorResponse(401, "Unauthorized",
                "Invalid email or password.", null));
    }

    // خطأ: محاولة تسجيل بإيميل موجود
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(...) {
        return ResponseEntity.status(409)
            .body(new ErrorResponse(409, "Conflict", ex.getMessage(), null));
    }

    // خطأ: البحث عن شيء غير موجود
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(...) {
        return ResponseEntity.status(404)
            .body(new ErrorResponse(404, "Not Found", ex.getMessage(), null));
    }

    // خطأ: بيانات غير صالحة (فشل التحقق Validation)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(...) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.status(400)
            .body(new ErrorResponse(400, "Bad Request", "Validation failed", errors));
    }

    // خطأ: صلاحية غير كافية
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(...) {
        return ResponseEntity.status(403)
            .body(new ErrorResponse(403, "Forbidden", "Access denied", null));
    }

    // أي خطأ آخر غير متوقع
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(...) {
        return ResponseEntity.status(500)
            .body(new ErrorResponse(500, "Internal Server Error",
                "An unexpected error occurred", null));
    }
}
```

### جدول رموز الحالة (HTTP Status Codes)

| الرمز | المعنى | متى يُستخدم في مشروعنا |
|-------|--------|----------------------|
| `200` | OK (نجاح) | عرض أو تحديث ناجح |
| `201` | Created (تم الإنشاء) | إنشاء مستخدم أو جهة اتصال جديدة |
| `204` | No Content (تم بدون محتوى) | حذف ناجح |
| `400` | Bad Request (طلب خاطئ) | بيانات غير صالحة (إيميل بصيغة خاطئة، ...) |
| `401` | Unauthorized (غير مصرّح) | كلمة مرور خاطئة أو رمز JWT مفقود/تالف |
| `403` | Forbidden (ممنوع) | مستخدم عادي يحاول إضافة/تعديل/حذف |
| `404` | Not Found (غير موجود) | جهة اتصال بمعرّف غير موجود |
| `409` | Conflict (تعارض) | محاولة تسجيل بإيميل مستخدم من قبل |
| `500` | Internal Server Error | خطأ غير متوقع |

### مثال عملي: كيف يتدفق الخطأ

```
المستخدم يرسل:  POST /api/contacts  (بدون رمز JWT)
       ↓
JwtFilter: "لا يوجد رمز ← مرّر بدون تسجيل دخول"
       ↓
SecurityFilterChain: "هذا الرابط يحتاج تسجيل دخول، لكن لم يسجّل ← ارمِ خطأ"
       ↓
CustomAuthenticationEntryPoint: يلتقط الخطأ ويرجع:
{
    "status": 401,
    "error": "Unauthorized",
    "message": "Authentication required."
}
```

---

## الفصل الحادي عشر: ملفات الإعدادات (Configuration)

### الإعدادات الرئيسية (application.yaml)

```yaml
server:
  port: 8080           # المنفذ: التطبيق يعمل على localhost:8080
  servlet:
    context-path: /api # كل الروابط تبدأ بـ /api

spring:
  application:
    name: contact-manager-app-backend
  profiles:
    active: dev        # استخدم إعدادات التطوير (dev)
  jpa:
    open-in-view: false  # ممارسة جيدة: لا تبقِ اتصال قاعدة البيانات مفتوحاً أثناء إنشاء الاستجابة
  jackson:
    time-zone: UTC     # كل التواريخ بتوقيت UTC
```

### إعدادات التطوير (application-dev.yml)

```yaml
spring:
  datasource:
    url: jdbc:oracle:thin:@localhost:1521:XE  # عنوان قاعدة البيانات المحلية
    username: contact_manager_dev
    password: contact_manager_dev123

  jpa:
    show-sql: true      # اطبع كل استعلامات SQL في وحدة التحكم (مفيد للتطوير)
    hibernate:
      ddl-auto: none    # لا تنشئ جداول تلقائياً (Flyway يتولى ذلك)

  flyway:
    enabled: true
    locations:
      - classpath:db/migration    # الترحيلات الأساسية
      - classpath:db/dev          # بيانات تجريبية للتطوير فقط
    clean-disabled: false         # اسمح بحذف كل شيء (للتطوير فقط!)

application:
  security:
    jwt:
      secret-key: 73mBWzUEwJ0t...  # المفتاح السري لتوقيع JWT
      expiration: 600000            # 10 دقائق (بالميلي ثانية)
```

### الفرق بين Dev و Prod

| الإعداد | التطوير (Dev) | الإنتاج (Prod) |
|---------|-------------|----------------|
| المنفذ | 8080 | 9090 |
| عرض SQL | نعم (للتصحيح) | لا (للأداء) |
| بيانات تجريبية | نعم | لا |
| مدة JWT | 10 دقائق | 24 ساعة |
| حذف قاعدة البيانات | مسموح | ممنوع |
| بيانات الاتصال | مكتوبة في الملف | من متغيرات البيئة (أمان) |
| `ddl-auto` | none | validate (يتحقق فقط) |

### التلاعب بالمتغيرات:

- **لو غيّرت `context-path` من `/api` إلى `/v1`؟** ← كل الروابط تتغير: `/v1/contacts` بدل `/api/contacts`
- **لو غيّرت `expiration` إلى `1000` (ثانية واحدة)؟** ← كل رمز JWT ينتهي بعد ثانية! المستخدم يحتاج يسجّل دخوله مع كل طلب تقريباً
- **لو نسيت تغيير `clean-disabled: false` في بيئة الإنتاج؟** ← يمكن لـ Flyway حذف كل بيانات الإنتاج! كارثة
- **لو وضعت كلمة مرور قاعدة البيانات مباشرة في ملف الإنتاج؟** ← لو أحد وصل للكود (مثلاً من GitHub)، يقدر يدخل قاعدة بيانات الإنتاج

---

## الفصل الثاني عشر: تسلسل التنفيذ الكامل من البداية للنهاية

### المرحلة 1: تشغيل التطبيق

```
1. تشغّل التطبيق (mvnw spring-boot:run)
2. Spring Boot يقرأ ملفات الإعدادات (application.yaml + application-dev.yml)
3. ينشئ اتصال بقاعدة البيانات Oracle
4. Flyway يُنفّذ ملفات الترحيل:
   - V1__create_tables.sql    ← ينشئ الجداول
   - V2__seed_admin_user.sql  ← يضيف حساب مدير افتراضي
   - R__seed_data.sql         ← يضيف بيانات تجريبية (dev فقط)
5. Spring يُنشئ كل الكائنات (Beans): Controllers, Services, Repositories, Filters
6. التطبيق جاهز على http://localhost:8080/api
```

### المرحلة 2: تسجيل مستخدم جديد

```
المستخدم ← POST /api/auth/register {اسم، إيميل، كلمة مرور}
           ↓
    SecurityFilterChain: "/auth/register" مسموح للجميع
           ↓
    AuthController.register(): يستقبل الطلب ويتحققه (@Valid)
           ↓
    AuthServiceImpl.register():
      1. هل الإيميل موجود؟ ← لا
      2. شفّر كلمة المرور
      3. أنشئ كائن User بدور USER
      4. احفظ في قاعدة البيانات
      5. أنشئ رمز JWT
      6. أرجع {token, user}
           ↓
المستخدم ← 201 Created {token: "eyJ...", user: {...}}
```

### المرحلة 3: تسجيل الدخول

```
المستخدم ← POST /api/auth/login {إيميل، كلمة مرور}
           ↓
    AuthController.login()
           ↓
    AuthServiceImpl.login():
      1. authenticationManager.authenticate(إيميل، كلمة مرور)
         ↓
         ApplicationConfig.UserDetailsService:
           ابحث عن المستخدم بالإيميل في قاعدة البيانات
         ↓
         PasswordEncoder:
           قارن كلمة المرور المرسلة مع المشفّرة ← متطابقة
      2. استخرج المستخدم
      3. أنشئ رمز JWT
      4. أرجع {token, user}
           ↓
المستخدم ← 200 OK {token: "eyJ...", user: {...}}
```

### المرحلة 4: طلب محمي (عرض جهات الاتصال)

```
المستخدم ← GET /api/contacts
           Authorization: Bearer eyJhbGci...
           ↓
    JwtFilter:
      1. استخرج الرمز من الرأس
      2. استخرج الإيميل من الرمز
      3. حمّل المستخدم من قاعدة البيانات
      4. تحقق أن الرمز صالح (غير منتهٍ، التوقيع صحيح)
      5. سجّل الدخول في SecurityContext
           ↓
    SecurityFilterChain: الطلب يحتاج تسجيل دخول ← مسجّل
           ↓
    ContactController.getAllContacts()
           ↓
    ContactServiceImpl.getAllContacts():
      1. اجلب كل جهات الاتصال من قاعدة البيانات
      2. حوّل كل واحدة إلى ContactResponse
      3. أرجع القائمة
           ↓
المستخدم ← 200 OK [{...}, {...}, ...]
```

### المرحلة 5: طلب محمي مرفوض

```
مستخدم عادي (USER) ← POST /api/contacts {بيانات جهة اتصال}
                      Authorization: Bearer eyJ... (رمز مستخدم عادي)
           ↓
    JwtFilter: الرمز صالح ← سجّل الدخول كـ USER
           ↓
    SecurityFilterChain: مسجّل دخوله
           ↓
    ContactController.createContact()
    @PreAuthorize("hasRole('ADMIN')") ← هذا المستخدم USER وليس ADMIN!
           ↓
    AuthorizationDeniedException ← GlobalExceptionHandler
           ↓
المستخدم ← 403 Forbidden {"message": "Access denied"}
```

---

## الفصل الثالث عشر: أخطاء شائعة يقع فيها المبتدئون

### 1. نسيان `@Valid` في Controller

```java
// خطأ
public ResponseEntity<ContactResponse> createContact(@RequestBody ContactRequest request)

// صحيح
public ResponseEntity<ContactResponse> createContact(@Valid @RequestBody ContactRequest request)
```
بدون `@Valid`، لن يتم التحقق من البيانات حتى لو وضعت `@NotBlank` و `@Size` في DTO.

### 2. حفظ كلمة المرور بدون تشفير

```java
// خطأ
user.setPassword(request.password());

// صحيح
user.setPassword(passwordEncoder.encode(request.password()));
```
دائماً شفّر كلمة المرور قبل حفظها!

### 3. إرجاع Entity مباشرة بدل DTO

```java
// خطأ - يكشف كلمة المرور ومعلومات حساسة
@GetMapping("/{id}")
public User getUser(@PathVariable Long id) {
    return userRepository.findById(id).orElseThrow();
}

// صحيح
@GetMapping("/{id}")
public UserResponse getUser(@PathVariable Long id) {
    User user = userRepository.findById(id).orElseThrow();
    return userMapper.toUserResponse(user);
}
```

### 4. نسيان `@Transactional` في عمليات الكتابة

```java
// خطأ - قد يسبب مشاكل في التوقيت
public void deleteContact(Long id) {
    contactRepository.delete(contact);
}

// صحيح
@Transactional
public void deleteContact(Long id) {
    contactRepository.delete(contact);
}
```

### 5. وضع المفتاح السري (Secret Key) في الكود مباشرة

```java
// خطأ
String secretKey = "my-super-secret-key-12345";

// صحيح - اقرأه من ملف الإعدادات
@Value("${application.security.jwt.secret-key}")
private String secretKey;

// أفضل - في بيئة الإنتاج، استخدم متغيرات البيئة
// في application-prod.yml:
// secret-key: ${JWT_SECRET_KEY}
```

### 6. السماح بتسجيل مستخدم كـ ADMIN عبر API

```java
// خطأ - المستخدم يختار دوره!
User user = User.builder()
    .role(request.role())  // المستخدم أرسل "ADMIN"!
    .build();

// صحيح - الدور دائماً USER عند التسجيل
User user = User.builder()
    .role("USER")
    .build();
```

### 7. عدم معالجة `Optional` بشكل صحيح

```java
// خطأ - قد يسبب NullPointerException
Contact contact = contactRepository.findById(id).get();

// صحيح - أعطِ رسالة خطأ واضحة
Contact contact = contactRepository.findById(id)
    .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
```

### 8. نسيان `"ROLE_"` عند التعامل مع الأدوار

```java
// في Entity
return List.of(new SimpleGrantedAuthority("ROLE_" + role));  // ROLE_ADMIN

// في Controller
@PreAuthorize("hasRole('ADMIN')")  // Spring يضيف ROLE_ تلقائياً هنا
// لا تكتب: hasRole('ROLE_ADMIN') ← خطأ!
```

Spring Security عنده قاعدة: `hasRole('ADMIN')` يبحث عن `ROLE_ADMIN`. لو كتبت `hasRole('ROLE_ADMIN')` سيبحث عن `ROLE_ROLE_ADMIN`!

### 9. فتح `clean-disabled: false` في بيئة الإنتاج

```yaml
# في application-dev.yml فقط
flyway:
  clean-disabled: false

# في application-prod.yml يجب أن يكون
flyway:
  clean-disabled: true  # أو لا تذكره أصلاً (الافتراضي true)
```

### 10. عدم إضافة `/api` قبل الروابط عند الاختبار

```
# خطأ
POST http://localhost:8080/auth/login

# صحيح (لأن context-path = /api)
POST http://localhost:8080/api/auth/login
```

---

## الفصل الرابع عشر: ملخص نهائي - ربط كل الأجزاء

### الصورة الكاملة

```
                    ┌──────────────────────────────────────────┐
                    │            المستخدم (Frontend)            │
                    │         (Angular على localhost:4200)       │
                    └──────────────────┬───────────────────────┘
                                       │ HTTP Request
                                       │ (JSON + JWT Token)
                    ┌──────────────────▼───────────────────────┐
                    │              CORS Filter                  │
                    │  "هل هذا المصدر مسموح؟ (localhost:4200)" │
                    └──────────────────┬───────────────────────┘
                                       │
                    ┌──────────────────▼───────────────────────┐
                    │              JWT Filter                   │
                    │  "هل معه رمز دخول صالح؟"                 │
                    │  ← استخرج الرمز ← تحقق ← سجّل الدخول     │
                    └──────────────────┬───────────────────────┘
                                       │
                    ┌──────────────────▼───────────────────────┐
                    │         Security Filter Chain             │
                    │  "هل هذا الرابط يحتاج تسجيل دخول؟"       │
                    │  "هل مسجّل دخوله؟"                        │
                    └──────────────────┬───────────────────────┘
                                       │
                    ┌──────────────────▼───────────────────────┐
                    │             Controllers                   │
                    │  AuthController    │  ContactController   │
                    │  /auth/login       │  /contacts           │
                    │  /auth/register    │  /contacts/{id}      │
                    │  /auth/logout      │  + @PreAuthorize     │
                    └──────────────────┬───────────────────────┘
                                       │ @Valid (التحقق)
                    ┌──────────────────▼───────────────────────┐
                    │              Services                     │
                    │  AuthServiceImpl   │  ContactServiceImpl  │
                    │  - تسجيل          │  - إنشاء             │
                    │  - دخول            │  - قراءة             │
                    │  - تشفير          │  - تحديث             │
                    │  - إنشاء JWT      │  - حذف               │
                    └──────────────────┬───────────────────────┘
                                       │ Mappers (تحويل)
                    ┌──────────────────▼───────────────────────┐
                    │            Repositories                   │
                    │  UserRepository  │  ContactRepository     │
                    │  - findByEmail   │  - findAll             │
                    │  - existsByEmail │  - findById            │
                    │  - save          │  - save / delete       │
                    └──────────────────┬───────────────────────┘
                                       │ SQL
                    ┌──────────────────▼───────────────────────┐
                    │          Oracle Database                  │
                    │    users table  │  contacts table         │
                    │    (Flyway يدير الهيكل)                   │
                    └──────────────────────────────────────────┘

                    ┌──────────────────────────────────────────┐
                    │       GlobalExceptionHandler              │
                    │  (يلتقط الأخطاء من أي مكان ويحوّلها      │
                    │   لرسائل JSON مرتبة)                      │
                    └──────────────────────────────────────────┘
```

### خلاصة المفاهيم الأساسية

| المفهوم | ماذا يعني | أين يُطبّق في المشروع |
|---------|----------|---------------------|
| **REST API** | طريقة تواصل موحّدة بين البرامج عبر HTTP | كل Controllers |
| **JWT** | بطاقة دخول رقمية مشفّرة | JwtService, JwtFilter |
| **CRUD** | إنشاء، قراءة، تحديث، حذف | ContactService |
| **MVC** | فصل المسؤوليات: Controller/Service/Repository | هيكل المشروع بالكامل |
| **DTO** | نقل البيانات بأمان بدون كشف كل شيء | Request/Response records |
| **ORM** | ربط الكائنات بجداول قاعدة البيانات | Entities + JPA |
| **Hashing** | تشفير أحادي الاتجاه (BCrypt) | كلمات المرور |
| **RBAC** | التحكم بالوصول حسب الدور | ADMIN vs USER |
| **Auditing** | تتبع من أنشأ ومن عدّل ومتى | BaseEntity |
| **Validation** | التحقق من صحة البيانات المدخلة | @Valid + Bean Validation |
| **Migration** | إدارة تغييرات قاعدة البيانات بشكل مُتحكّم | Flyway |
| **Profiles** | إعدادات مختلفة لبيئات مختلفة | dev vs prod |

### قاعدة ذهبية للمبتدئين

> **البيانات تتدفق في اتجاه واحد:**
> المستخدم ← Controller ← Service ← Repository ← قاعدة البيانات
> ثم ترجع بنفس المسار بالعكس.
>
> **كل طبقة لها مسؤولية واحدة:**
> - Controller: يستقبل ويردّ
> - Service: يفكّر ويقرر
> - Repository: يحفظ ويسترجع
>
> **لا تخلط المسؤوليات!** لا تضع منطق عمل في Controller، ولا تتكلم مع قاعدة البيانات مباشرة من Controller.