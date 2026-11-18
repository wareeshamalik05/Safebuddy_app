# SafeBuddy - Emergency & Safety Android Application

**Course:** Android Application Development  
**Assignment:** Assignment 2 (Java + XML)  
**Project Name:** SafeBuddy  

---

## Project Overview
**SafeBuddy** is a native Android application developed using Java and XML in Android Studio. It serves as a personal safety and emergency companion, offering instant SOS alerts, incident reporting, safety guidelines, and guardian contact management.

---

##  Chronological Navigation Flow

1. **Splash Screen (`MainActivity`)**
   - Displays the SafeBuddy app logo and a smooth loading progress bar.
   - Automatically checks session status (`UserManager`) and navigates authenticated users directly to the **Dashboard**, or unauthenticated users to the **Welcome Screen**.

2. **Welcome & Onboarding Gateway (`WelcomeActivity`)**
   - Introduces core app features (*Instant SOS, Guardian Alerts, Safety Tips*).
   - Provides two clear pathways: **`LOG IN TO ACCOUNT`** or **`CREATE NEW ACCOUNT`**.

3. **Authentication Screens (`LoginActivity` & `RegisterActivity`)**
   - **Login Screen**: Accepts email/username and password with local authentication validation against saved user profiles. Features links to **Register** and **Forgot Password**.
   - **Registration Screen**: Captures Full Name, Email, Password, Confirm Password, Guardian Name, and SOS Emergency Contact number with rigorous input validation.

4. **Password Recovery Screens (`ForgotPasswordActivity` & `ResetPasswordActivity`)**
   - **Forgot Password**: Accepts a registered email address to initiate simulated recovery instructions.
   - **Reset Password**: Accepts a new password and confirmation password with length and matching validation.

5. **Main Dashboard (`DashboardActivity`)**
   - Displays safety modules organized in a **`GridLayout`** using Material **`CardView`** components, each featuring an icon and descriptive text:
     - **SOS Alert**
     - **Report Accident**
     - **Safety Tips**
     - **Edit Profile**
   - Includes a secure **Logout** button that clears the active session and returns to the Welcome screen.

6. **Feature Modules**
   - **SOS Emergency Screen (`SosActivity`)**: Features a large emergency trigger button with a 5-second cancelable countdown, live GPS location status, and direct dial/SMS intents for notifying guardians.
   - **Report Accident Screen (`ReportAccidentActivity`)**: Incident reporting form with accident type selector, severity level radio buttons, and location/details inputs.
   - **Safety Tips Screen (`SafetyTipsActivity` & `activity_safety_tips.xml`)**: Informative safety cards covering personal safety, home/kids safety, and road safety.
   - **Edit Profile Screen (`EditProfileActivity` & `activity_edit_profile.xml`)**: Allows users to view and update their profile and guardian emergency contact details.

---

##  Mandatory Technical Requirements Met

* **Layout Managers**: Demonstrates the use of `LinearLayout` (forms), `GridLayout` (dashboard cards), and `ConstraintLayout` (splash/welcome screen).
* **UI Controls**: Appropriate `EditText` input types (`textEmailAddress`, `textPassword`, `phone`, `textPersonName`), Spinners, RadioGroups, and Buttons.
* **Intent Navigation**: Uses explicit `Intents` for seamless transitions between all Activities.
* **Input Validation**: Form input validation checks for empty fields, email pattern matching, password length requirements ($\ge$ 6 characters), and password matching.
* **Android Resources**: Externalized UI text strings in `strings.xml`, custom colors in `colors.xml`, themes in `themes.xml`, and **Night-Mode** theme support (`values-night/themes.xml`).
* **Local Authentication**: Simulated authentication and password recovery stored locally via `SharedPreferences` (`UserManager`).

---

## 🛠️ Tech Stack
* **Language:** Java
* **UI Markup:** XML, Material Design Components (`CardView`, `GridLayout`)
* **Architecture:** ViewBinding, MVVM Pattern
* **IDE:** Android Studio
