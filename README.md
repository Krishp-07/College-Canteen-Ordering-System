# 🍔 College Canteen Ordering System

A native Android application designed to streamline the food ordering process within a college campus. It eliminates long queues by allowing students to browse the menu, place orders, and track order statuses right from their phones, while providing the canteen administration with a powerful dashboard to manage the menu and incoming orders.

## ✨ Features

### 👨‍🎓 Student / User Module
* **Quick Login & Registration:** Simple credential-based login. Enter credentials and click "Create Account" or "Login".
* **Categorized Menu:** Browse food items neatly organized into categories (Drinks, Chaat & Street Food, Bakery Items, Frankie & Maggi, Sandwiches & Burgers).
* **Smart Cart System:** Interactive pop-ups to add items to the cart, easily increase or decrease quantities using **+** and **-** icons, and view total prices instantly.
* **Order Placement:** Review cart items and place an order seamlessly.
* **Order History & Tracking:** View past orders and track current order statuses in real-time (Pending, Accepted, Ready, Delivered) with color-coded tags.
* **User Profile:** View login information including user ID, name, and registered phone number/username.

### 👨‍🍳 Admin Module
* **Menu Management:** Add new food items, update prices, categorize items, or delete unavailable items directly from the app.
* **Live Order Dashboard:** View all incoming orders placed by students.
* **Order Status Updates:** Change the status of any order (Pending -> Accepted -> Ready -> Delivered) to keep students informed automatically.

## 🛠️ Tech Stack
* **Language:** Java
* **Platform:** Android SDK (Minimum SDK 24, Target SDK 37)
* **UI/UX:** XML Layouts, Material Design 3 Components
* **Database:** SQLite (Local Database via `SQLiteOpenHelper`)
* **Architecture:** Traditional MVC (Model-View-Controller) structure for Android.

## 🚀 Installation & Setup
1. Clone this repository or download the source code.
2. Open the project in **Android Studio**.
3. Allow Gradle to sync and download the required dependencies.
4. Build and Run the project on an Android Emulator or a physical device.

## 🔑 Default Credentials
To test the admin features, use the default administrator credentials created upon the first database initialization:
* **Username:** `admin`
* **Password:** `admin123`

*(Note: New users can simply enter a desired username and password on the Login screen and click "Create Account" to start using the student view).*

