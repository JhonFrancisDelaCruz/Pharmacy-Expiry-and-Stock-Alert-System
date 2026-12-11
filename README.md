# Pharmacy Expiry and Stock Alert System

## How to run
1. Open XAMPP and start Apache and MySQL.
2. Open http://localhost/phpmyadmin, click Import, choose database/pharmastock.sql, click Go.
   (It creates the pharmastock database for you.)
3. Open this project in NetBeans. If it reports a missing library, right-click
   Libraries > Add JAR/Folder and choose your MySQL Connector/J .jar.
4. Run the project (F6). Login: admin / admin123

If your MySQL root account has a password, change it in src/db/DBconnection.java.
Already imported an older pharmastock.sql? You do not need to import again. The program adds
the new users.recovery_code_hash column by itself the first time it is needed.
The suppliers, medicines and batches in the SQL file are sample data.

## Accounts and password recovery
- On the login screen, **Create an account** opens the sign-up window (screens/SingUp.java).
  When the account is saved, a pop-up shows its **recovery code** (a 6-digit PIN, for example 482915).
  The code is shown only once and the window cannot be closed until "I have saved my recovery code" is ticked.
- **Forgot password?** (screens/ForgotPasswordDialog.java) asks for the username, the recovery code
  and a new password. A recovery code works once, so a **new code is shown** after every reset.
- Only a SHA-256 hash of the code is stored, the same way as passwords. PINs are 6 random digits made with SecureRandom.
- The default admin account has no code yet, so it is given one the first time it logs in.
- Username: 3-30 letters, numbers, dot, dash or underscore. Password: at least 6 characters.

## Where the OOP principles are (for your presentation)
| Principle     | Where to look |
|---------------|---------------|
| Encapsulation | Private fields with getters/setters: model/Product.java |
| Constructors  | Every class in model/ |
| Inheritance   | Medicine and NonMedicine extend Product |
| Polymorphism  | canSell() and requiresExpiry() are overridden; used in dao/SaleDAO.java |
| Abstraction   | abstract class Product; interface util/Refreshable |

## Design
The colors, buttons, inputs and tables are styled in src/util/Theme.java.
The screens are arranged by code when the program runs, so the NetBeans Design tab
still shows the older layout. Run the project to see the real design.

## Packages
- screens: the pages      - components: sidebar, pop-up forms, recovery code pop-up
- model: OOP classes      - dao: SQL with PreparedStatement
- db: connection          - util: validation and helpers

## Rules the system follows
- Near expiry means 90 days or less.
- Sales use the batch that expires first. Expired batches are never sold.
- Deleting a medicine hides it and clears its stock; old sales stay in reports.
- A supplier with stock records cannot be deleted.
- Adding an existing medicine name adds a new batch.
- Expired stock loss is computed at selling price.

## Known limitations
- One user account type. Anyone who can open the program can create an account, and every account
  has full access. There is no screen to change a password while logged in.
- If a recovery code is lost, the password can only be reset directly in the database (phpMyAdmin).
- No receipt printing.
- Passwords use plain SHA-256, which is enough for a school project only.
