# 📱 Campus App - Side Menu & Navigation Structure

## نظرة عامة على الهيكلية

تم بناء نظام التنقل في تطبيق Campus باستخدام نمط حديث يجمع بين:
1. **القائمة الجانبية (Side Menu/Drawer)** - للوصول السريع لجميع أقسام التطبيق
2. **شريط التنقل السفلي (Bottom Navigation Bar)** - للأقسام الرئيسية الخمسة

---

## 🎨 تصميم القائمة الجانبية (Side Menu)

### المواصفات الفنية:
- **الخلفية**: تدرج لوني عمودي (أخضر → تركواز → أزرق سماوي)
  - `#16A34A` (أخضر)
  - `#0D9488` (تركواز)
  - `#0EA5E9` (أزرق سماوي)
- **العرض**: 320dp
- **الانيميشن**: Spring animation مع fade in/out
- **Overlay**: خلفية سوداء شفافة (alpha 0.5)

### الأقسام الرئيسية:

#### 1. 👤 قسم الملف الشخصي (Profile Section)
```
┌─────────────────────────────┐
│  [صورة]  Mustafa Ahmed      │
│          St.                │
└─────────────────────────────┘
```
- صورة دائرية بحجم 64dp
- الاسم الكامل للمستخدم
- شارة الدور (Badge) باللون الشفاف

#### 2. 🧭 التنقل الرئيسي (Main Navigation)
| الأيقونة | العنوان (عربي) | المعرف | Badge |
|----------|-----------------|--------|-------|
| 🏠 Home | الرئيسية | Home | - |
| 📊 Dashboard | لوحة المهام | Dashboard | - |
| 🎓 Courses | الكورسات | Courses | - |
| 📚 Library | المكتبة | Library | - |
| 💬 Messages | الرسائل | Messages | 🔴 3 |

#### 3. 🏛️ خدمات الحرم الجامعي (Campus Services)
| الأيقونة | العنوان (عربي) | المعرف | الحالة |
|----------|-----------------|--------|--------|
| 👥 Groups | الأندية | Clubs | قادم |
| 📰 Newspaper | الأخبار | News | قادم |
| 📅 Event | الفعاليات | Events | قادم |
| 🗺️ Map | خريطة الحرم | CampusMap | قادم |
| 🏆 EmojiEvents | الإنجازات | Achievements | قادم |
| 💼 Work | مركز التوظيف | CareerCenter | قادم |
| 🏪 Store | سوق الجامعة | UniversityMarket | ✨ جديد |

#### 4. ⚙️ النظام (System Menu)
| الأيقونة | العنوان (عربي) | المعرف | الوظيفة |
|----------|-----------------|--------|---------|
| ⚙️ Settings | الإعدادات | Settings | إعدادات التطبيق |
| ❓ Help | المساعدة والدعم | Help | الدعم الفني |
| 🔖 Bookmark | المحفوظات | Saved | العناصر المحفوظة |
| 🚪 Logout | تسجيل الخروج | Logout | تسجيل الخروج |

#### 5. 📝 Footer
```
┌─────────────────────────────┐
│   Al-Nahrain Campus v1.0    │
│   © 2025 All rights reserved│
└─────────────────────────────┘
```

---

## 🎯 حالات التفاعل (Interaction States)

### العنصر النشط (Active State):
- **لون الخلفية**: Primary Blue شفاف (`PrimaryBlue.copy(alpha = 0.3f)`)
- **لون النص**: Primary Blue (`#243AF2` في Light Mode)
- **الوزن**: SemiBold

### العنصر غير النشط (Inactive State):
- **لون الخلفية**: شفاف
- **لون النص**: أبيض
- **الوزن**: Normal

### عند الضغط (Pressed State):
- **بدون Ripple Effect** (كما طلبت)
- **تغيير طفيف في الخلفية**: أبيض شفاف 10%

---

## 📊 هيكلية التبويبات الكاملة

### التبويبات الخمسة الأساسية (Bottom Nav):

```kotlin
sealed class MainDestination {
    object Home        // المجتمع والمنشورات
    object Dashboard   // لوحة المهام الأكاديمية
    object Chats       // المحادثات والرسائل
    object Books       // المكتبة والكتب
    object Courses     // الكورسات والمحاضرات
}
```

### التبويبات الإضافية (من Side Menu):

#### تبويبات قيد التطوير:
1. **Clubs** - الأندية الطلابية
2. **News** - أخبار الجامعة
3. **Events** - الفعاليات والندوات
4. **CampusMap** - خريطة الحرم الجامعي
5. **Achievements** - الإنجازات والجوائز
6. **CareerCenter** - مركز التوظيف
7. **UniversityMarket** - سوق الجامعة ⭐

#### تبويبات النظام:
1. **Settings** - الإعدادات العامة
2. **Help** - المساعدة والدعم
3. **Saved** - المحفوظات
4. **Logout** - تسجيل الخروج

---

## 🔄 تدفق التنقل (Navigation Flow)

```mermaid
graph TD
    A[Splash Screen] --> B[Onboarding]
    B --> C[Main Screen]
    C --> D{User Action}
    
    D -->|Menu Button| E[Open Side Menu]
    E --> F{Select Item}
    F -->|Home/Dashboard/etc| G[Navigate to Tab]
    F -->|Campus Services| H[Open New Screen]
    F -->|Settings/Help| I[Open System Screen]
    
    D -->|Bottom Nav| J[Switch Tab]
    
    style E fill:#16A34A
    style F fill:#0D9488
    style G fill:#0EA5E9
```

---

## 💡 الميزات التقنية المضافة

### 1. Modal Navigation Drawer
```kotlin
ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = { SideMenu(...) }
) {
    Scaffold(...)
}
```

### 2. Coroutine Scope للتحكم
```kotlin
val scope = rememberCoroutineScope()
IconButton(onClick = { scope.launch { drawerState.open() } })
```

### 3. حالة نشطة ديناميكية
```kotlin
activeTab = selectedDestination.route
```

### 4. معالجة ذكية للتنقل
```kotlin
when (route) {
    "Home" -> selectedDestination = MainDestination.Home
    "UniversityMarket" -> TODO()
    // ...
}
```

---

## 🎨 نظام الألوان المتكامل

### الألوان المستخدمة في Side Menu:

| العنصر | Light Mode | Dark Mode |
|--------|-----------|-----------|
| Gradient Start | #16A34A | #16A34A |
| Gradient Middle | #0D9488 | #0D9488 |
| Gradient End | #0EA5E9 | #0EA5E9 |
| Active Background | Primary Blue 30% | Primary Blue 30% |
| Active Text | #243AF2 | #0095F6 |
| Inactive Text | White | White |
| Badge | Error Red | Error Red |

---

## 📱 التكامل مع الشاشات الأخرى

### TopAppBar المخصص:
```kotlin
TopAppBar(
    title = { Text("Al-Nahrain Campus") },
    navigationIcon = {
        IconButton(onClick = { openDrawer() }) {
            Icon(Icons.Default.Menu, "Open menu")
        }
    }
)
```

### BottomNavigationBar:
- يظهر فقط في التبويبات الرئيسية الخمسة
- يختفي تلقائياً عند الدخول لتفاصيل معينة
- انيميشن سلس عند الظهور/الاختفاء

---

## 🔮 التطويرات المستقبلية

### قريباً:
1. ✅ سوق الجامعة (University Market)
2. ⏳ خريطة تفاعلية للحرم
3. ⏳ نظام الإشعارات المتقدم
4. ⏳ المحفوظات السحابية

### لاحقاً:
1. تخصيص القائمة الجانبية
2. اختصارات سريعة (Quick Actions)
3. وضع عدم الإزعاج من القائمة
4. إحصائيات سريعة في الفوتر

---

## 📝 ملاحظات التطوير

### الملفات المنشأة:
1. `/ui/components/sidemenu/SideMenu.kt` - مكون القائمة الجانبية
2. `/ui/screens/main/MainScreen.kt` - الشاشة الرئيسية المحدثة

### المكتبات المطلوبة:
```kotlin
implementation("androidx.compose.material:material-icons-extended")
implementation("androidx.compose.material3:material3")
```

### أفضل الممارسات:
- ✅ لا يوجد Ripple Effect على الأزرار
- ✅ انيميشن سلس باستخدام Spring
- ✅ فصل واضح بين الأقسام
- ✅ Badges للإشعارات
- ✅ دعم كامل للـ Dark/Light Mode
- ✅ كود نظيف وقابل للتطوير

---

## 🎯 الخلاصة

تم إنشاء نظام تنقل متكامل يجمع بين:
- **سهولة الوصول**: قائمة جانبية شاملة
- **الكفاءة**: شريط تنقل سفلي سريع
- **الجمال**: تصميم متدرج عصري
- **الأداء**: انيميشن سلس واستجابة فورية

النظام جاهز للتوسع وإضافة ميزات جديدة بسهولة تامة! 🚀
