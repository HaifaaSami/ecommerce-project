# Book API

تطبيق بسيط لإدارة الكتب (Spring Boot + Maven) يوضّح مبدأ الطبقات و CI و Docker.

## البنية (3 طبقات)

| الطبقة | الصنف | المسؤولية |
|---|---|---|
| العرض | `BookController` | يستقبل طلب HTTP ويمرره لـ `BookService` فقط |
| المنطق | `BookService` / `BookServiceImpl` | قواعد العمل والتحقق |
| البيانات | `BookRepository` / `InMemoryBookRepository` | التخزين في `List` داخل الذاكرة |

الربط بين الطبقات عبر Interface وحقن الاعتمادية في الـ constructor.

## التشغيل بـ Docker

```bash
docker compose up --build
```
التطبيق يعمل على `http://localhost:8080`.

## التشغيل بدون Docker (يتطلب JDK 17 و Maven)

```bash
mvn package
java -jar target/book-api-1.0.0.jar
```

## تجربة الـ API

```bash
# إضافة كتاب
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code","author":"Robert Martin","isbn":"9780132350884","publishedYear":2008}'

# عرض كل الكتب
curl http://localhost:8080/api/books

# حذف كتاب
curl -X DELETE http://localhost:8080/api/books/1

# خطأ 400 (عنوان فارغ)
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" -d '{"title":"","author":"X"}'

# خطأ 404 (كتاب غير موجود)
curl -i -X DELETE http://localhost:8080/api/books/999
```

## CI
الملف `.github/workflows/ci.yml` ينفّذ `mvn -B package` عند كل Push.
