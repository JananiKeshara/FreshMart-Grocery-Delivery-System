<<<<<<< HEAD
# FreshMart Grocery Delivery System

A command-line grocery delivery management system written in plain Java (no external
libraries or frameworks). Built for the Kingston University Programming III - Patterns
and Algorithms module, Coursework 2.

- **Student ID prefix:** every class, interface and enum is named `_XXXXXXXX_...`
- **Language:** Java (compiles with JDK )
- **Interface:** command line (CLI)
- **Storage:** CSV files in the `data/` folder (no database)

## Features

**Administrator**
- Add, update and remove products
- Update stock quantity and stock status (In Stock / Low Stock / Out of Stock)
- View inventory by category and search products
- View customers and orders
- Move an order to its next stage and view invoices
- View the order activity log

**Customer**
- Register an account and log in with the NIC
- Browse products by category and search by ID or name
- Place orders (products, quantities, delivery date and time slot)
- View order history, cancel an order and view invoices
- Receive notifications when an order changes status
- View and update account details

## Business rules implemented

- Orders can contain only products that are **In Stock**, and the quantity must be available
- The order value must reach the category's **minimum order value**
- A **discount** applies only when the order value is **more than LKR 10,000**
- Bill order: product total, then discount, then delivery fee, then tax
- **Same-day delivery is not allowed**; delivery must be tomorrow or later
- An order can be cancelled only before it is **Out for Delivery**
- Cancelling an order puts the stock back

## Design patterns

| Pattern | Used for | Package |
|---|---|---|
| Strategy | Category-specific delivery fee, minimum order value, discount and tax rates | `strategy` |
| Decorator | Building the bill in layers: discount, delivery fee, tax | `decorator` |
| State | Order lifecycle: Placed, Processing, Out for Delivery, Delivered, Cancelled | `state` |
| Observer | Notifying customers (and the admin log) when an order changes | `observer` |
| Builder | Creating a delivery order step by step with full validation | `builder` |

## Project structure

```
src/freshmart/
  model/       Product, Customer, Order, OrderLine, Invoice and the enums
  strategy/    Pricing strategies and the strategy registry
  decorator/   Bill component and the bill decorators
  state/       Order state classes
  observer/    Order observers (customer notifier, admin audit logger)
  builder/     OrderBuilder
  service/     Inventory, customer, order, billing and invoice services
  ui/          Menus and console input/output
  util/        Validation, money helpers, CSV handling and seed data
  exception/   Custom exceptions
```

## How to compile and run

Requirements: JDK 8 or newer. Run these commands from the top-level `freshmart` folder.

**Windows PowerShell**
```powershell
javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin freshmart._2703095_FreshMartApp
```

**macOS / Linux**
```bash
javac -d bin $(find src -name '*.java')
java -cp bin freshmart._2703095_FreshMartApp
```

Run the program from a real terminal (for example the VS Code integrated terminal) so that
it can read keyboard input.

## Logging in

| Role | How to log in |
|---|---|
| Administrator | Username `admin`, password `admin123` |
| Customer | Register from the main menu, or use a sample customer |

Sample customers created on the first run:

| Name | NIC |
|---|---|
| Kamal Perera | 200012345678 |
| Nimali Silva | 951234567V |
| Ruwan Fernando | 198812345678 |

## Data storage

On the first run the system creates the `data/` folder with sample products and customers.
After that, every change is saved automatically to:

- `products.csv`
- `customers.csv`
- `orders.csv`
- `order_lines.csv`

To reset the system to its starting state, close the program and delete the `data/` folder.

## Assumptions

- Orders may contain products from more than one category
- The product total must reach the highest minimum order value among the categories in the order
- The discount uses each category's own rate and applies to that category's subtotal
- One delivery fee is charged per order, using the highest fee among the categories in the order
- Tax is calculated on the discounted product value of each category; the delivery fee is not taxed
- A product with 10 units or fewer is treated as Low Stock
- "Processing" is an assumed intermediate order status between Placed and Out for Delivery
- Customers log in with their NIC only; the administrator uses a fixed username and password
- Notifications are simulated on screen and kept for the current session only
=======
# FreshMart-Grocery-Delivery-System
CLI Java project built for Grocery Delivery Service by using relavant Object Oriented Programming concepts,Data Structures, Algorithms and relavant patterns as best practices.
>>>>>>> a7d1cc5a2f0a679eeb0bc3e5958ccab57f0c2054
