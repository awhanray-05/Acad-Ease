# 📘 Acad-Ease

Acad-Ease is a modern, modular Android application developed using **Jetpack Compose**. It aims to simplify academic management for students by offering features like timetable tracking, announcement viewing, complaint submission, and profile settings—all in one seamless app.

---

## 🚀 Features

- 🔐 **Authentication** – Login and signup using Firebase Auth
- 🏠 **Home Screen** – Central dashboard for navigation
- 🗓️ **Timetable Management**
  - View weekly schedule
  - Edit timetable on the go
- 📢 **Announcements**
  - View latest academic or admin announcements
- 🛠️ **Complaints Section**
  - Lodge and manage complaints directly from the app
- 👤 **User Profile**
  - View and manage your personal details
- ⚙️ **Settings**
  - Manage app preferences
- 🎬 **Animated Splash Screen**
  - Smooth exit animation using `OvershootInterpolator`
- 🔔 **Notification Permission Handling**
  - Requests POST_NOTIFICATIONS for Android 13+

---

## 🧱 Built With

- **Kotlin**
- **Jetpack Compose** – Modern UI toolkit
- **Android Navigation Component**
- **Firebase Authentication**
- **Material3 Design**
- **ViewModel + LiveData**
- **Edge-to-Edge UI support**

---

## 🧩 Architecture

The app follows **MVVM** architecture and uses **Jetpack Compose Navigation** for routing between screens. It conditionally routes to the **Home** screen or **Login** based on whether the user is authenticated (`authViewModel.currentUser`).

---

## 📂 Key Modules

| Module | Description |
|--------|-------------|
| `LoginScreen`, `SignUpScreen` | Authentication flow |
| `HomeScreen` | Main dashboard after login |
| `TimeTableScreen`, `TimeTableEditScreenView` | View/edit weekly schedule |
| `AnnouncementsScreen` | Fetch and display announcements |
| `ComplaintsScreen` | Submit/view academic complaints |
| `ProfileScreen` | Show student profile info |
| `SettingsScreen` | App settings and preferences |
| `AuthViewModel` | Manages authentication state via Firebase |

---

## 📦 Getting Started

### Prerequisites

- Android Studio Giraffe/Koala (or later)
- Kotlin 1.9+
- Firebase project with Authentication module enabled

### Installation

1. Clone the repo:
   ```bash
   git clone https://github.com/awhanray-05/Acad-Ease.git
