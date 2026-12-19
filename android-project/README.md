# EMS — Education Management System (Version 4.0)

Complete offline-first Android Education Management System built with **Kotlin**, **Jetpack Compose (Material Design 3)**, **Room Database**, **DataStore Preferences**, **Navigation Compose**, **Biometric Fingerprint Security**, and **Native Android PDF Generation**.

Created & Developed by **Muhammad Aliyaan Umar**.

## Key Features
- **Security & Biometrics**: Salted PBKDF2-HMAC-SHA256 administrator PIN/password protection paired with Android `BiometricPrompt` fingerprint unlock, automatic session timeout, and PIN change.
- **Smart Dashboard**: Live Room-backed statistics (total & active students, today's attendance, monthly fee collection & pending dues, recent admissions, upcoming tests, study tasks, top performers, latest notices).
- **Student Registration & Profiles**: 6-section registration form, photo capture/gallery import, search by name/father name/roll number, class filter, sorting, and individual profiles with performance reports.
- **Smart Attendance**: Daily class-wise Present/Absent/Leave marking with duplicate-entry protection (`UNIQUE(studentId, date)`), monthly calendar view, and attendance percentages.
- **Fee Management & PDF Receipts**: Monthly fee setup, partial payments, auto-calculated remaining balance, collection/outstanding reports, branded PDF receipts (`PdfDocument`), and WhatsApp reminders.
- **Examinations & Result Analytics**: Exam & subject creation, marks entry, automatic totals, percentages, grades, class positions, individual result cards, class reports, and Compose Canvas performance analytics.
- **Study Planner & Curriculum**: Daily, weekly, monthly, and exam prep tasks plus Punjab curriculum templates (Nursery–Class 12).
- **Timetable, Digital Notice Board & Backups**: Full weekly class timetable CRUD, categorized notices, 8 PDF report types, and offline JSON backup/restore.
- **Bilingual UI**: Instant English & Urdu (`RTL`) layout switching plus Light & Dark themes.

## Automated APK Build via GitHub Actions
1. Push this directory as the root of a GitHub repository (branch `main`).
2. GitHub Actions workflow `.github/workflows/build-apk.yml` runs automatically on push or via **Actions -> Build EMS APK -> Run workflow**.
3. Download the compiled `ems-v4.0-debug-apk` artifact (`app-debug.apk`).
