# Mini_Project_POSCoffee (SQLite)

ระบบ POS Coffee นี้ถูกปรับให้ใช้ฐานข้อมูล SQLite แล้ว

## 1) เตรียม SQLite JDBC Driver

1. ดาวน์โหลดไฟล์ `sqlite-jdbc-<version>.jar` (เช่น `sqlite-jdbc-3.46.1.3.jar`)
2. วางไว้ในโฟลเดอร์ `lib/` ของโปรเจกต์

## 2) Compile

```powershell
javac -cp "lib/*" -d out src\Main.java src\db\*.java src\repository\*.java src\model\*.java src\service\*.java
```

## 3) Run

Console mode:
```powershell
java -cp "out;lib/*" Main
```

UI mode (Swing):
```powershell
java -cp "out;lib/*" UIMain
```

เมื่อรันครั้งแรก ระบบจะสร้างไฟล์ฐานข้อมูล `poscoffee.db` อัตโนมัติ

## ตารางที่ใช้

- `users`
- `products`
- `orders`
- `order_items`

## หมายเหตุ

- ถ้าไม่ใส่ JDBC driver ใน `lib/` จะขึ้น error:
  `No suitable driver found for jdbc:sqlite:poscoffee.db`
