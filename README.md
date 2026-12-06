# FitTrack Android Client

A native Android application built using Java and XML layouts, serving as a client interface for the FitTrack FastAPI backend and PostgreSQL database.

---

## 📱 Features & Screens

1. **Welcome Screen (`WelcomeActivity`)**
   - **Layout**: `ConstraintLayout`
   - Entry point into the application featuring app branding, tagline, and navigation to Sign In or Registration. Automatically forwards authenticated users directly to the Dashboard.

2. **Login Screen (`LoginActivity`)**
   - **Layout**: `LinearLayout`
   - Authenticates users against FastAPI backend (`POST /auth/login`). Parses JWT access token and stores session securely in `SharedPreferences`.

3. **Registration Screen (`RegisterActivity`)**
   - **Layout**: `ScrollView` wrapping `LinearLayout`
   - Client-side validation for Name, Email, Phone, and Password. Displays informative feedback explaining backend endpoint status.

4. **Forgot Password Screen (`ForgotPasswordActivity`)**
   - **Layout**: `ConstraintLayout`
   - Validates user email address before prompting to enter a reset token.

5. **Reset Password Screen (`ResetPasswordActivity`)**
   - **Layout**: `ConstraintLayout`
   - Validates reset token/OTP, new password length, and matching password fields.

6. **Dashboard Screen (`DashboardActivity`)**
   - **Layout**: `ConstraintLayout` with a 2-column `GridLayout` containing 5 primary module cards:
     - 💳 **Membership**: Fetches plans (`GET /membership-plans/`) and active subscriptions (`GET /subscriptions/`).
     - 📅 **Attendance**: Gym check-ins and attendance history.
     - 🏋️ **Workouts**: Assigned exercise routines and trainer sessions.
     - 📊 **Progress**: Body composition and fitness milestone analytics.
     - 💵 **Payments**: Payment history records (`GET /payments/`).

7. **Profile Screen (`ProfileActivity`)**
   - **Layout**: `ConstraintLayout`
   - Displays logged-in user details (Name, Email, Role, User ID, JWT Token Status). Features a **Log Out** button that clears the stored session and resets the navigation stack.

---

## 🛠️ Architecture & Tech Stack

- **Language**: Java 11 & XML
- **Minimum SDK**: Android 7.0 (API Level 24) | **Target SDK**: Android 15 (API Level 37)
- **Package Name**: `com.fittrack.android`
- **Networking**: Retrofit 2 & Gson Converter
- **HTTP Client**: OkHttp 3 with Logging Interceptor
- **Session Security**: `SharedPreferences` (`SessionManager`) handling JWT token storage and logout cleanup without logging credentials.

---

## 🔌 FastAPI Backend Endpoints Integrated

- `POST /auth/login`: Authenticates user credentials via FormUrlEncoded data.
- `GET /auth/me`: Retrieves current user profile details using Bearer authorization.
- `GET /membership-plans/`: Retrieves available gym membership plans.
- `GET /subscriptions/`: Retrieves member subscriptions.
- `GET /payments/`: Retrieves payment transaction records.

---

## 🚀 How to Run the App

1. Start your local FastAPI backend:
   ```bash
   uvicorn app.main:app --reload --host 127.0.0.1 --port 8000
   ```
2. Open the project in Android Studio and run on an Android Emulator.
3. The Android app connects to `http://10.0.2.2:8000/` (the Android Emulator alias for host `127.0.0.1`).
# FitTrack-Android
Android Gym Management and Fitness Tracking Application
