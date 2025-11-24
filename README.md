🚀 Features
🔐 User Authentication

Secure local login & registration using SQLite

Professional Material-designed login UI

📅 Calendar-Based Tracking

Select days from a monthly calendar

View daily calorie totals

Add, edit, and remove meals per day

🍽️ Meal Logging

Add foods with quantity, unit, and full nutritional breakdown

Edit and delete entries

Choose from saved favorites

🔍 Food Search (OpenFoodFacts API)

Integrated online food search using Retrofit

Auto-fill nutrition data from OpenFoodFacts

📷 Barcode Scanner (CameraX + ML Kit)

Scan food barcodes to instantly auto-fill calories & macros

Supports EAN-13, EAN-8, UPC-A, UPC-E

Falls back to manual entry when products are not found

⭐ Favorites System

Save commonly used foods

Quickly reuse items without re-typing nutrition info

📊 Nutrition Analytics

Daily macro breakdown using a custom PieChart view

Weekly statistics: totals, averages, and daily trends

🎯 Goals

Set daily goals for calories, fat, protein, carbs, sugar, and water


💧 Water Intake Tracking

Add +250ml or +500ml quickly

Daily water goal with circular progress indicator

Stored per day in a dedicated SQLite table

🗃️ Offline-First Data Storage

All meals, favorites, water entries, and users stored locally

App works fully without Internet (except for API search/scanning)

🏗️ Tech Stack

Kotlin

Jetpack Compose (Calendar & UI elements)

XML + Material Components

CameraX — Live preview for barcode scanning

ML Kit Barcode Scanning

Retrofit2 + Gson — API integration

SQLite (User, Food, Favorites, Water intake)

SharedPreferences — Goals and settings

ConstraintLayout — Professional UI layouts
