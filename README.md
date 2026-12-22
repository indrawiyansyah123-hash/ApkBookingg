# Booking & Customer Data Management App — Wirasatya Jaya Games PlayStation

An **Android (Kotlin/Java)** application designed to support online PlayStation (PS3 & PS4) console booking and customer data management for **Wirasatya Jaya Games**, Medan.

> **Project Status:** Undergraduate Thesis Archive (S1 Informatics) — Universitas Potensi Utama (2025).  
> Built using **Android Studio** with **SQL Server (JDBC)** and archived as part of a mobile development portfolio.

---

## Background & Objective

Previously, console reservations at Wirasatya Jaya Games were handled manually on-site, which often caused queues, schedule conflicts, and unstructured customer records.

This application was built to:
- Allow **customers** to check console availability in real time and place bookings remotely.
- Help **admins/operators** manage member records, booking and console statuses, and period-based transaction reports.
- Send booking confirmation details via **automated email**.

---

## Key Features

### Customer (Member)
- **Registration & Login:** Create an account and sign in using a phone number and password.
- **Console Booking:** Select a console unit (PS3/PS4), date, start time, and rental duration with automatic price calculation.
- **Booking History & Status:** Track reservations and statuses (*Pending Payment*, *CheckIn*, *CheckOut*, or *Cancel*).
- **QRIS Payment Info:** Displays a QRIS code for manual payment and confirmation via email or WhatsApp.
- **Email Notifications:** Sends confirmation emails after a booking is submitted.

### Admin
- **Dashboard Summary:** Displays sales overview, total members, available consoles (*availability*), and active bookings.
- **Member Management:** Add, update, view, and delete customer records.
- **Console Availability Management:** Manage PS3/PS4 units, hourly rates, and statuses (*Ready* / *Not Ready*).
- **Booking Management:** *Approve*, *CheckIn*, *CheckOut*, or *Cancel* customer bookings.
- **Booking Reports:** Filter transaction history by date range (*Start Date* – *End Date*), including total bookings and total revenue.

---

## Tech Stack

- **Platform:** Android (Native)
- **Languages:** Kotlin & Java
- **IDE & Build Tool:** Android Studio, Gradle (Kotlin DSL)
- **UI & Components:** XML Layouts, ViewBinding, RecyclerView, Material Design, Lottie Animation
- **Database & Connectivity:** SQL Server (`jtds` JDBC Driver) with Stored Procedures
- **Analysis & Design:** Fishbone Diagram, UML (*Use Case, Activity, Sequence, Class Diagram*)

---

## Project Structure

```text
app/src/main/java/com/example/apkbooking/
├── adapter/   # RecyclerView adapters (Booking, Availability, Member)
├── model/     # Data models (Booking, Availability, Member)
├── server/    # Database connection setup (Connection.java)
├── tools/     # Login session helper (SessionLogin)
└── ui/        # Activities (Login, Main, Booking, Availability, Member, Report)
```

---

## Usage & Security Notes

1. **Database Configuration:** `Connection.java` connects directly to SQL Server via JDBC. For production or public repositories, move database access behind a **REST API** and keep credentials outside source control.
2. **Future Improvements:**
   - In-app payment proof upload.
   - Native push notifications.
   - Report export to **PDF / Excel**.

---

## Author

**Indra Wiyansyah**  
B.Sc. in Informatics — Universitas Potensi Utama, Medan (2025)  
GitHub: [@indrawiyansyah123-hash](https://github.com/indrawiyansyah123-hash)