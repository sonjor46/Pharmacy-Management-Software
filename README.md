# Pharmacy Management System (Pharma)

Java Swing + JDBC desktop application with **Register**, **Login**, and a **Dashboard** UI.

## Run

1. Install **Java JDK 8+**
2. Open this folder in terminal
3. Run `compile.bat` then `run.bat`
4. Or run **`src/Main.java`** from your IDE (add `lib/h2-2.2.224.jar` to classpath)

## User flow

1. **Register** — username, email (Gmail), password, name, phone (saved in database)
2. **Login** — same username **or** email + same password
3. **Dashboard** opens first — stats, charts, purchase list
4. Use sidebar for all features

## Features

| Menu | Function |
|------|----------|
| Dashboard | Summary cards, charts, purchase list |
| Purchase | Record purchases from suppliers |
| Sale | Sell medicine, update stock |
| Product / Medicine | Manage medicine stock |
| Suppliers | Supplier CRUD |
| Customer | Customer CRUD |
| Invoice | View sales as invoices |
| Orders | Customer orders |
| Sales Report | Totals and low stock |
| Settings | Profile and password |
| Help | Quick guide |

## Images

- `resources/images/pms_login.png` — login screen (left banner)
- `resources/images/pms_register.png` — register screen (left banner)

## Project structure

All Java files are separate under `src/`:

- `Main.java` — start here
- `database/` — JDBC connection
- `model/` — data classes
- `dao/` — database operations
- `ui/` — screens and dashboard
- `util/` — theme, session, passwords

## Database

H2 file database: `data/pharmacy.mv.db` (created automatically)
