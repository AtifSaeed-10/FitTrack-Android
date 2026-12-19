# FitTrack Android Client (Assignment 2 & Assignment 3)

A native Android application built using Java and XML layouts, serving as a client interface for the FitTrack gym management system.

---

## 🚀 Assignment 3 New Features Implemented

1. **Adapters & RecyclerView**:
   - Implemented `WorkoutAdapter` (extending `RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder>`) to display a dynamic list of fitness workout plans (`item_workout.xml`).
   - Supports item clicks, long clicks, and popup menu integration.

2. **Data Source Integration**:
   - Created `WorkoutDataSource` supplying local structured data (categories: Strength, Cardio, Yoga, durations, calories burned, trainers).
   - Maintained integration with backend REST API endpoints (FastAPI / PostgreSQL) for Authentication (`POST /auth/login`, `GET /auth/me`), Membership Plans (`GET /membership-plans/`), Subscriptions (`GET /subscriptions/`), and Payments (`GET /payments/`).

3. **Menus (Options, Context, & Popup)**:
   - **Options Menu** (`menu_dashboard.xml`): Toolbar actions for Search Workouts, Refresh Data, Settings, and Log Out.
   - **Context Menu** (`menu_context.xml`): Long-click on any workout item in the RecyclerView to trigger context actions ("View Details", "Edit Workout", "Delete Workout").
   - **Popup Menu** (`menu_popup.xml`): Overflow button (three dots) on each workout card item providing quick item-specific options ("Share Workout", "Mark as Favorite", "Quick Info").

4. **Navigation Components (Tabs & Navigation Drawer)**:
   - **Navigation Drawer** (`DrawerLayout` + `NavigationView`): Accessible via hamburger icon or edge swipe, containing navigation links to Dashboard Overview, Workouts (Adapters), Attendance Records, Payment History, Member Profile, and Log Out.
   - **Tab Navigation** (`TabLayout`): Integrated into the Workouts module, enabling users to filter exercises across categories ("All Workouts", "Strength", "Cardio", "Yoga").

---

## 📱 Core Application Screens (Assignment 2 & 3)

1. **Welcome Screen (`WelcomeActivity`)**: Branding and entry point forwarding authenticated users to Dashboard.
2. **Login & Registration Screens (`LoginActivity`, `RegisterActivity`)**: JWT authentication and client-side validation.
3. **Password Recovery (`ForgotPasswordActivity`, `ResetPasswordActivity`)**: Token/OTP verification flow.
4. **Dashboard & Navigation Drawer (`DashboardActivity`)**: Central hub combining drawer navigation, toolbar options menu, overview cards, and tabbed workouts.
5. **Workout Plans Module (`fragment_workouts.xml`)**: RecyclerView powered by `WorkoutAdapter`, `WorkoutDataSource`, and `TabLayout`.
6. **Member Profile (`ProfileActivity`)**: Account details and session management.

---

## 🛠️ Tech Stack & Architecture

- **Language**: Java 11 & XML Layouts
- **UI Components**: `RecyclerView`, `ViewPager2`, `TabLayout`, `DrawerLayout`, `NavigationView`, `MaterialCardView`, `MaterialToolbar`.
- **Minimum SDK**: Android 7.0 (API Level 24) | **Target SDK**: Android 15 (API Level 37)
- **Networking**: Retrofit 2, Gson Converter, OkHttp Logging Interceptor
- **Session Management**: `SharedPreferences` (`SessionManager`) handling secure JWT token storage.

---

## 🚀 How to Run

1. Start your local FastAPI backend:
   ```bash
   uvicorn app.main:app --reload --host 127.0.0.1 --port 8000
   ```
2. Open the project in Android Studio and run on an Android Emulator (`http://10.0.2.2:8000/`).
