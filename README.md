# QuizApp (Kotlin, Android Studio)

A simple quiz/exam app with two roles:

- **Admin / Teacher** — creates quizzes, adds multiple-choice questions, creates
  new accounts (student or teacher), and can view all registered accounts.
- **Student** — logs in, browses available quizzes, takes them, and sees a
  history of past scores.

Data is stored locally on-device with **Room** (SQLite). No backend/server is
required to try it out.

## How to open the project

1. Open **Android Studio** (Giraffe or newer recommended).
2. `File > Open...` and select the `QuizApp` folder (the one containing
   `settings.gradle.kts`).
3. Let Gradle sync. If Android Studio asks to create a Gradle wrapper, accept
   — the project doesn't ship the wrapper jar, so the IDE will generate one
   automatically (or you can run `gradle wrapper` once if you have a local
   Gradle install).
4. Run the `app` configuration on an emulator or device (minSdk 24 / Android
   7.0+).

## First login

The database seeds one default admin/teacher account the first time the app
runs:

```

#AS TEACHER
username:teacher
password:teacher123
#AS ADMIN 
username: admin
password: admin123
```

Log in with that account to:
- **Create Account** → make new Student or Teacher/Admin logins.
- **Create New Quiz** → set a title/description, then add multiple-choice
  questions (4 options each, pick the correct one).
- **My Quizzes** → tap a quiz to add more questions to it later.
- **View All Accounts** → see every user in the system.

Any account created with the **Student** role can then log in and:
- **Take a Quiz** → pick from the list of all quizzes, answer question by
  question, and submit for an automatic score.
- **My Results** → see score history for every quiz attempt.

## Project structure

```
app/src/main/java/com/example/quizapp/
├── data/            Room entities, DAOs, and AppDatabase (with default-admin seeding)
├── ui/              All Activities (Login, Admin & Student dashboards, quiz creation/taking, results)
├── adapter/         Reusable RecyclerView adapter for list screens
└── util/            Session.kt — simple in-memory "who's logged in" holder
```

## Notes / things to harden before real-world use

- Passwords are stored in plain text in the local database for simplicity.
  For anything beyond a class project/demo, hash passwords (e.g. BCrypt)
  before storing them, and consider a real backend with proper auth instead
  of on-device storage.
- There's no password-reset flow — an admin would need to create a new
  account if a student forgets their password.
- Quiz questions are multiple-choice only (4 options). Extending to
  true/false or short-answer would mean adding a `type` field to `Question`
  and branching the UI in `AddQuestionActivity` / `TakeQuizActivity`.
