# Homework2: أنماط التصميم (Design Patterns), نظام إدارة طلبات بسيط

تطبيق Console بلغة Java لمتجر إلكتروني بسيط، طُبّقت فيه خمسة أنماط تصميم:
**State, Strategy, Adapter, Facade, Decorator**.

---

## 1. طريقة التشغيل

**المتطلبات:** JDK 17 أو أحدث (تم الاختبار على JDK 21).

**من سطر الأوامر (داخل مجلد `Homework2`):**

Linux / macOS / Git Bash:
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out Main
```

Windows (PowerShell):
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out Main
```

**من IntelliJ IDEA:** افتح مجلد `Homework2`، اجعل `src` هو Sources Root، ثم شغّل `Main`.

**تشغيل السيناريوهات الجاهزة (اختياري):** ملفات الإدخال موجودة في `tests/`:
```bash
java -Decho=true -cp out Main < tests/1_card.txt
```

**القائمة:**
```
1) Create order   2) Choose payment method   3) Pay (checkout)   4) Ship
5) Deliver        6) Cancel                  7) Show status      8) Exit
```

---

## 2. جدول الأنماط

| النمط | الكلاسات المشاركة | مكان الكود | المشكلة التي حلّها |
|---|---|---|---|
| **State** | `Order` (Context)، `OrderState` (interface)، `BaseOrderState`، `PendingState`، `PaidState`، `ShippedState`، `DeliveredState`، `CancelledState` | `src/model/Order.java`، `src/state/*.java` | الطلب يتصرف بشكل مختلف حسب حالته. بدل سلسلة `if/switch` على الحالة في كل دالة، كل حالة كلاس مستقل يقرر العمليات المسموحة والانتقال التالي، والعملية الممنوعة تطبع خطأ ولا تغيّر الحالة. |
| **Strategy** | `PaymentStrategy` (interface)، `CardPayment`، `CashOnDelivery`، `PayPalAdapter`، و`Order` يحتفظ بالاستراتيجية | `src/payment/*.java`، `Order.setPaymentStrategy()`، `PendingState.pay()` | طرق دفع متعددة قابلة للتبديل وقت التشغيل وقابلة للإضافة دون تعديل الكود الموجود، ولا يوجد `if/else` أو `switch` على نوع الدفع داخل كود تنفيذ الدفع. |
| **Adapter** | `PayPalAdapter` (Adapter)، `ExternalPayPalLib` (Adaptee)، `PaymentStrategy` (Target) | `src/payment/PayPalAdapter.java`، `src/payment/ExternalPayPalLib.java` | مكتبة PayPal الخارجية واجهتها `makeTransaction(double, String)` مختلفة عن `pay(double)` ولا يجوز تعديلها. الـ Adapter يحوّل الاستدعاء فيصبح PayPal استراتيجية دفع ثالثة عادية. |
| **Facade** | `CheckoutFacade`، `InventoryService`، `ShippingService`، `NotificationService` | `src/facade/CheckoutFacade.java`، `src/service/*.java` | عملية الشراء تحتاج تنسيق عدة خدمات بترتيب معيّن. الـ Facade يقدّم دالة واحدة `placeOrder()` (مخزون ← دفع ← شحن ← إشعار، وتحديث الحالة)، و`Main` يستدعيها مرة واحدة دون معرفة الخدمات. |
| **Decorator** | `OrderService` (Component)، `BasicOrderService` (الأصلي)، `OrderServiceDecorator`، `LoggingOrderService`، `CachingOrderService` | `src/orders/*.java`، وطريقة التركيب في `Main.java` | إضافة Logging وCaching إلى خدمة الطلبات **دون تعديل الكلاس الأصلي** `BasicOrderService`، عبر تغليفه بطبقات تطبّق نفس الواجهة: `new LoggingOrderService(new CachingOrderService(new BasicOrderService()))`. |

---

## 3. مخطط UML

![UML Class Diagram](docs/uml.png)

كل نمط محاط بإطار ملوّن مكتوب عليه اسمه:
- أزرق: **State**
- أخضر: **Strategy**، وبداخله برتقالي: **Adapter**
- بنفسجي: **Facade**
- أحمر: **Decorator**

**ترميز العلاقات:**
- خط متقطع برأس مثلث فارغ: تحقيق واجهة (implements)
- خط متصل برأس مثلث فارغ: وراثة (extends)
- معين ممتلئ: تركيب (Composition)
- معين فارغ: تجميع (Aggregation)
- خط متقطع بسهم: اعتماد (dependency / use)

ملف المصدر للمخطط: `docs/uml.dot` (Graphviz).

---

## 4. مثال تشغيل

### لقطات الشاشة

**1) دفع ناجح بالبطاقة (Strategy + State + Facade)**

![card1](screenshots/card1.png)
![card2](screenshots/card2.png)
![card3](screenshots/card3.png)

**2) دفع ناجح عند الاستلام (Cash on Delivery)**

![cash1](screenshots/cash1.png)
![cash2](screenshots/cash2.png)
![cash3](screenshots/cash3.png)

**3) دفع ناجح عبر PayPal (Adapter)**

![paypal1](screenshots/paypal1.png)
![paypal2](screenshots/paypal2.png)
![paypal3](screenshots/paypal3.png)

**4) تغيير طريقة الدفع لنفس الطلب: البطاقة تُرفض ثم الدفع عند الاستلام ينجح**

![switch_payment 1](screenshots/switch_payment%201.png)
![switch_payment 2](screenshots/switch_payment%202.png)
![switch_payment 3](screenshots/switch_payment%203.png)
![switch_payment 4](screenshots/switch_payment%204.png)

**5) محاولة انتقالات ممنوعة (State)**

![invalid_transition 1](screenshots/invalid_transition%201.png)
![invalid_transition 2](screenshots/invalid_transition%202.png)
![invalid_transition 3](screenshots/invalid_transition%203.png)

### نص المخرجات

المخرجات الكاملة لكل سيناريو موجودة في `docs/`:

| السيناريو | ملف المخرجات |
|---|---|
| دفع ناجح بالبطاقة | `docs/output_1_card.txt` |
| دفع ناجح عند الاستلام | `docs/output_2_cash.txt` |
| دفع ناجح عبر PayPal (Adapter) | `docs/output_3_paypal.txt` |
| تغيير طريقة الدفع لنفس الطلب | `docs/output_4_switch_strategy.txt` |
| انتقالات ممنوعة + نفاد المخزون | `docs/output_5_invalid_transitions.txt` |

**مقتطف من سيناريو ناجح عبر PayPal:**
```
Choose: 3
  [LOG 22:00:30] findOrder(1) called
  [CACHE] Hit for order #1
  ---- Checkout started for order #1 ----
  [Inventory] Laptop: requested 1, available 3 -> OK
  [PayPalAdapter] Converting pay(1200.00) -> makeTransaction(value, "USD") for student@example.com
  [PayPal SDK] Transaction PP-TX-1001 completed: 1200.00 USD
  [STATE] Order #1: Pending -> Paid
  [Inventory] Reserved 1 x Laptop. Remaining: 2
  [Shipping] Shipment arranged for order #1. Tracking number: TRK-5001
  [Notification] To customer of order #1: Payment received via PayPal (student@example.com). Tracking number: TRK-5001.
  ---- Checkout finished. Status: Paid ----
Choose: 4
  Order #1 handed to the courier.
  [STATE] Order #1: Paid -> Shipped
Choose: 5
  Order #1 delivered to the customer.
  [STATE] Order #1: Shipped -> Delivered
```

**مقتطف من محاولة انتقال ممنوعة (State):**
```
  [ERROR] Cannot ship order #1 because it is Pending. The order must be paid first.
  [ERROR] Cannot cancel order #1 because it is Shipped. The order is on its way; it can only be delivered.
  [ERROR] Cannot ship order #1 because it is Delivered. The order is complete (final state).
```

---

## 5. معلومات المجموعة

* *رقم المجموعة:* 37

| الاسم | الرقم الجامعي |
|---|---|
| ريم مامون بلال | 1720051942 |
| هيفاء احمد سامي | 1720041713 |
| اسراء زهير زين | 1721123295 |
