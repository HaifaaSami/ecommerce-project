# شرح تطبيق أنماط التصميم: Homework2

## 1. State: إدارة حالة الطلب
**أين:** `Order` هو الـ Context ويحمل حقل `state` من نوع `OrderState`. الحالات في `src/state/`.
كل دالة في `Order` (`pay/ship/deliver/cancel`) تفوّض العمل للحالة الحالية: `state.ship(this)`.
الكلاس المجرد `BaseOrderState` يجعل كل عملية ممنوعة افتراضياً، ويطبع رسالة خطأ واضحة، وكل حالة تعيد تعريف العمليات المسموحة فيها فقط:

| الحالة | المسموح | الانتقال |
|---|---|---|
| Pending | pay، cancel | ← Paid / Cancelled |
| Paid | ship، cancel (مع استرداد) | ← Shipped / Cancelled |
| Shipped | deliver | ← Delivered |
| Delivered / Cancelled | لا شيء (حالة نهائية) | — |

**لماذا:** سلوك الطلب يتغيّر كلياً حسب حالته. بدون State ستمتلئ كل دالة بـ `if (status == ...)` ويصعب إضافة حالة جديدة.
**المشكلة التي حلّها:** قواعد الانتقال صارت موزعة على كلاسات صغيرة وواضحة، والانتقال الممنوع (مثل `ship()` على طلب Delivered) يُرفض تلقائياً دون أي شرط في `Order`.

## 2. Strategy: اختيار طريقة الدفع
**أين:** الواجهة `PaymentStrategy` بالدالة `pay(double amount)`، والتنفيذات `CardPayment` و`CashOnDelivery` و`PayPalAdapter`. الـ `Order` يحتفظ بالاستراتيجية ويوفّر `setPaymentStrategy()`.
الكود الذي ينفّذ الدفع (`PendingState.pay`) يستدعي فقط `payment.pay(order.getAmount())` **دون أي if/switch على نوع الدفع**. الـ `switch` الوحيد في `Main` هو لقراءة اختيار المستخدم وإنشاء الكائن المناسب، وليس لتنفيذ الدفع.
**لماذا:** طرق الدفع خوارزميات مختلفة لنفس المهمة، ويجب أن تُضاف طرق جديدة لاحقاً.
**المشكلة التي حلّها:** إضافة طريقة دفع جديدة = كلاس جديد فقط، دون تعديل `Order` أو الحالات. وتغيير الطريقة لنفس الطلب يغيّر النتيجة (سيناريو `output_4`: البطاقة برقم خاطئ تُرفض والطلب يبقى Pending، ثم الدفع عند الاستلام ينجح مع رسوم $2).

## 3. Adapter: مكتبة PayPal الخارجية
**أين:** `ExternalPayPalLib` (مكتبة خارجية لم تُعدّل) واجهتها `makeTransaction(double value, String currency)` وتُرجع رقم عملية. `PayPalAdapter` يطبّق `PaymentStrategy`، يحمل كائن المكتبة، ويحوّل `pay(amount)` إلى `makeTransaction(amount, "USD")`، ثم يحوّل النتيجة إلى `boolean`.
**لماذا:** لا يمكن تعديل المكتبة، ونظامنا يتوقع واجهة مختلفة.
**المشكلة التي حلّها:** PayPal أصبح استراتيجية دفع ثالثة، والنظام يتعامل معه مثل غيره دون أن يعرف بوجود الـ Adapter.

## 4. Facade: عملية الشراء
**أين:** `CheckoutFacade.placeOrder(order)` ينسّق: فحص المخزون (`InventoryService`) ← الدفع عبر `order.pay()` الذي يستخدم الـ PaymentStrategy المختارة ويحدّث الحالة إلى Paid ← حجز المخزون وترتيب الشحن (`ShippingService`) ← الإشعار (`NotificationService`). `Main` يستدعي `checkout.placeOrder(order)` مرة واحدة (الخيار 3) ولا يعرف أي خدمة.
**ملاحظة تصميم:** الـ Facade يرتّب الشحن ويُصدر رقم تتبع، أما تسليم الطلب فعلياً للشركة (Paid ← Shipped) فيتم من الخيار 4، لأن القائمة المطلوبة تفصل "دفع" عن "شحن"، ولكي يبقى عمل الـ State ظاهراً.
**المشكلة التي حلّها:** إخفاء تعقيد تنسيق عدة خدمات وترتيبها وحالات فشلها (نفاد المخزون، فشل الدفع) خلف واجهة واحدة بسيطة.

## 5. Decorator: Logging وCaching لخدمة الطلبات
**أين:** `OrderService` واجهة، و`BasicOrderService` هو الكلاس الأصلي (تخزين في الذاكرة) **ولم يُعدّل**. `OrderServiceDecorator` يطبّق نفس الواجهة ويحمل `OrderService` آخر. `LoggingOrderService` يطبع سجلاً قبل/بعد كل استدعاء، و`CachingOrderService` يحفظ نتائج `findOrder` فيظهر `[CACHE] Miss` أول مرة ثم `[CACHE] Hit`.
التركيب في `Main`: `new LoggingOrderService(new CachingOrderService(new BasicOrderService()))`.
**لماذا:** المطلوب إضافة وظائف دون تعديل الكلاس الأصلي، وبطريقة قابلة للتركيب (يمكن استخدام أي طبقة وحدها أو تغيير ترتيبها).
**المشكلة التي حلّها:** تجنّب تعديل الكلاس الأصلي أو إنشاء وراثات كثيرة (LoggingCachingOrderService...)، كل ميزة طبقة مستقلة.

## 6. الفرق بين Strategy وAdapter في مشروعنا
- **الهدف:** Strategy لتوفير **عدة خوارزميات قابلة للتبديل** وقت التشغيل لنفس المهمة (الدفع). Adapter لجعل كلاس **موجود بواجهة غير متوافقة** يعمل مع واجهتنا دون تعديله.
- **متى يُصمَّم:** واجهة Strategy نصمّمها نحن من البداية ونكتب لها تنفيذات. الـ Adapter يأتي عندما نواجه كوداً خارجياً جاهزاً لا نتحكم به.
- **في الكود:** `CardPayment` و`CashOnDelivery` تنفّذان الدفع بنفسيهما. `PayPalAdapter` لا ينفّذ الدفع بنفسه، بل **يترجم** الاستدعاء إلى `ExternalPayPalLib.makeTransaction()`.
- **العلاقة بينهما:** النمطان يعملان معاً. `PayPalAdapter` هو Adapter من الداخل، ومن الخارج هو مجرد Concrete Strategy ثالثة يراها `Order` مثل غيرها.
