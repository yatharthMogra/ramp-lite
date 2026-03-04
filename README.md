# RampPay Lite

**Spend visibility for small teams, without enterprise complexity.**

RampPay Lite is a friendly Android budgeting app where you can create budgets, add transactions, and immediately see if you are safe, close to limit, or over limit.

## Product Preview

![RampPay Lite Happy Flow](assets/demo/happy-flow.svg)

## Screenshots

| Login | Budget List |
|---|---|
| ![Auth Screen](assets/screenshots/auth-screen.svg) | ![Budget List Screen](assets/screenshots/budget-list-screen.svg) |

| Budget Detail | Add Transaction |
|---|---|
| ![Budget Detail Screen](assets/screenshots/budget-detail-screen.svg) | ![Add Transaction Screen](assets/screenshots/add-transaction-screen.svg) |

## Happy Flow

1. Sign in with email and password.
2. Create a budget (ex: NYC Trip, Team X, Vendor ABC).
3. Add transactions as spending happens.
4. Watch remaining budget update instantly.
5. Get warnings when budget is almost exhausted.
6. Get an alert when spending crosses the limit.
7. Keep using the app offline and sync when online.

## What This App Includes

- Local auth with remembered session
- Budget create/edit/archive
- Budget detail with progress and recent transactions
- Add transaction flow (amount, merchant, category, date, note)
- In-app warning alerts for near-limit and over-limit states
- Offline-first local data with sync queue

## Quick Start

1. Open this folder in Android Studio.
2. Ensure Android SDK 34 is installed.
3. Start backend:
   - `cd backend`
   - `python3 -m venv .venv && source .venv/bin/activate`
   - `pip install -r requirements.txt`
   - `python flask_app.py`
4. Run the `app` module on emulator/device.

Demo credentials:
- `demo@ramppay.com`
- `demo123`

## Built With

Kotlin, Jetpack Compose, MVVM, Coroutines, Flow, Room, WorkManager, Retrofit, Flask, OpenAPI.
