# ShopEase Order Management System

A menu-driven Java console application for the ShopEase store (OOP assignment).
It uses only the standard JDK: no frameworks, no files, no database. All data lives in memory.

**Java version used:** Java 17 (`javac 17.0.12`). Any JDK 11 or newer will also work.

## Project structure

All source files are in `src/` (default package):

| File | Role |
|------|------|
| `OrderStatus.java` | Enum of the 5 statuses with labels and the `canMoveTo` transition rule |
| `Product.java` | Abstract parent of every product (id, name, basePrice) |
| `RegularProduct.java`, `BulkProduct.java`, `FragileProduct.java` | The three pricing rules |
| `OrderItem.java` | One line of an order (product + quantity 1–50) |
| `PaymentMethod.java` | Interface: `getName`, `calculateFee`, `pay` |
| `CashOnDelivery.java`, `CardPayment.java`, `WalletPayment.java` | The three simulated payment methods |
| `Order.java` | Items, total, payment, status changes and all business rules |
| `Store.java` | Product catalog, list of orders, order ID generation |
| `Main.java` | Console menu (the only class that reads input / prints) |

## How to compile and run

From the project root (`orderManagementtask`):

```
javac -d out/production src/*.java
java -cp out/production Main
```

You can also open the folder in IntelliJ IDEA and run `Main`.

### Reproducing `sample-run.txt`

When input is piped from a file the typed text is not shown, so `Main` supports an optional
`-Decho=true` flag that prints each line it reads:

```
java -Decho=true -cp out/production Main < input.txt > sample-run.txt
```

## Design notes

- All fields are `private`; classes report problems with `IllegalArgumentException` /
  `IllegalStateException` and never print. `Main` catches them and prints `Error: <message>`.
- No `instanceof` or `getClass()` is used. `Order` and `OrderItem` only work through `Product`
  and `PaymentMethod` references. The only places that pick a concrete class are the `Store`
  constructor (catalog) and the payment-method `switch` in `Main` (object creation).
- Every status change goes through `OrderStatus.canMoveTo(...)` via one private helper in `Order`.
- `Order.getItems()`, `Store.getCatalog()` and `Store.getAllOrders()` return read-only copies.
- A failed `createOrder` (blank name) does not use up an order number.

## Known limitations

Nothing from the mandatory requirements is missing. The optional extras (refunding back to the
card/wallet, filter by status, decline reasons, test class) were not implemented.
