# SafeBuddy - Emergency & Safety Android Application

**Course:** Android Application Development  
**Assignment:** Assignment 3 Extension (Adapters, Data Integration, Menus, Navigation & Advanced Features)  
**Project Name:** SafeBuddy  

---

## 📱 Project Overview
**SafeBuddy** is a native Android application developed using Java and XML in Android Studio. It serves as a personal safety and emergency companion, offering instant SOS alerts, incident reporting, safety guidelines, and guardian contact management.

---

## ✨ Newly Implemented Features (Assignment 3 Requirements)

1. **Adapters & Data Display**:
   - **Custom Adapter (`EmergencyContactAdapter`)**: Extends `ArrayAdapter<EmergencyContact>` to display emergency contacts inside a `ListView`.
   - **Internal Data Source Integration**: Integrated `UserManager` with `SharedPreferences` to persistently store, retrieve, add, update, and delete emergency contacts per user session.

2. **Menus**:
   - **Options Menu**: Implemented in `DashboardActivity` using `options_menu.xml` providing app-level actions (*Settings, About SafeBuddy, Logout*).
   - **Context Menu**: Registered the emergency contacts `ListView` for context menu actions (*Edit Contact, Delete Contact* via long-press).
   - **Popup Menu**: Implemented item-specific popup menus via the overflow button (`[⋮]`) on each emergency contact row.

3. **Navigation Components**:
   - **Tab Navigation**: Implemented `TabLayout` allowing users to switch between the **Dashboard Hub** and **Emergency Contacts**.
   - **Navigation Drawer**: Implemented `DrawerLayout` and `NavigationView` (`drawer_menu.xml`) accessible via the toolbar hamburger icon to navigate across all application modules.

4. **Advanced & Optional Modules**:
   - **Web Services (REST API)**: Integrated `SafetyApiService` using `HttpURLConnection` and background workers to fetch live safety advisory bulletins (fully Postman compatible).
   - **WebView Mini Browser**: Embedded web safety portal via `SafetyWebActivity`.
   - **Google Maps Integration**: Interactive emergency location map view in `SosActivity`.
   - **System Notification Area Broadcasting**: High-priority push notifications dispatched during emergency events.
   - **AI OCR Text Recognition**: Google ML Kit AI text scanning for emergency documents and IDs (`OcrScanActivity`).
   - **Multi-Channel SOS Emergency Alert System**: Prioritizes Firebase Cloud Messaging (FCM) / cloud push notifications when online (working with zero SIM balance), with automatic cellular SMS/Call fallback and offline local storage.

---

## 🗺️ Navigation & Chronological Flow

1. **Splash Screen (`MainActivity`)** → **Welcome Screen (`WelcomeActivity`)** → **Login/Register (`LoginActivity` / `RegisterActivity`)**
2. **Main Dashboard (`DashboardActivity`)**:
   - **Top Bar**: Toolbar with Navigation Drawer hamburger toggle and Options Menu.
   - **Tabs**: Switch between **Dashboard Hub** (grid of safety module cards) and **Emergency Contacts** (custom adapter list view with context & popup menus).
   - **Navigation Drawer**: Access Dashboard, SOS Emergency Alert, Report Accident, Safety Tips, Safety Web Portal, AI OCR Scanner, Edit Profile, and Logout.
3. **Feature Activities**:
   - `SosActivity`: Multi-channel SOS trigger with 5s countdown, system notifications, and map integration.
   - `ReportAccidentActivity`: Incident reporting form.
   - `SafetyTipsActivity`: Interactive safety categories and REST API bulletin sync.
   - `SafetyWebActivity`: Embedded WebView browser.
   - `OcrScanActivity`: AI OCR text recognition scanner.
   - `EditProfileActivity`: Profile and guardian management.

---

## 🛠️ Tech Stack
* **Language:** Java
* **UI Markup:** XML, Material Design Components (`CardView`, `GridLayout`, `TabLayout`, `NavigationView`, `DrawerLayout`)
* **Data Sources:** Internal `SharedPreferences` (offline support), REST API Web Services, Google Maps, Google ML Kit AI
* **IDE:** Android Studio
