# Jupiter: The GPA Calculator

A Java desktop app that helps university students calculate, track and print their GPA. Students create an account, add their subjects with credit hours and grades, and Jupiter calculates their GPA on a 4.0 or 5.0 scale, saves it to their profile, and prints a clean summary.

![Jupiter cover](images/cover.jpg)

---

## Features

- **Sign up and log in** with email validation, a duplicate-email check, and password strength rules (8+ characters, upper and lower case, a number and a special character)
- **Password security:** passwords are hashed with SHA-256 before they are stored, never saved as plain text
- **Password reset:** the app confirms the account exists, then lets the user choose a new password that follows the same rules
- **GPA calculator:** add, edit and delete subjects. The GPA is recalculated instantly on a 4.0 or 5.0 scale and saved to the user's profile
- **Summary:** a table of every subject with total hours and GPA, which can be **printed or saved as a PDF** through the system print dialog
- **Personalisation:** a colour picker sets the app's background colour, saved per user and applied on every screen
- **Feedback form:** users can send comments about the app, which are stored in the database
- **Contact Us** information on the start screen

## Tech Stack

- **Java** with **Swing**, with screens designed in the NetBeans GUI Builder
- **Apache Derby (Java DB)** as the database
- **JDBC** with prepared statements for every query, which protects against SQL injection

## Database Design

| Table | Columns |
|---|---|
| `Users` | `email` (primary key), `username`, `password`, `GPA`, `scale`, `theme` |
| `Subjects` | `subject_id` (auto-generated), `subject_Name`, `credit_hours`, `grade`, `user_email` |
| `Feedback` | `id`, `user_email`, `feedback_text`, `created_at` |

`Subjects` and `Feedback` link to `Users` through a foreign key with `ON DELETE CASCADE`, so deleting a user also removes their data. Subjects are edited and deleted by their `subject_id`, so two subjects with the same name never get mixed up. The full schema is in [`database/schema.sql`](database/schema.sql).

## Design

The project started with a software design specification: functional requirements, a system design diagram, and use cases.

![Functional requirements](images/functional-requirements.jpg)

![System design diagram](images/system-design-diagram.jpg)

![Use case diagram](images/use-case-diagram.jpg)

## Interfaces

![Homepage and login](images/homepage-and-login.jpg)

![Sign up and reset password](images/signup-and-email-confirmation.jpg)

![Reset password and main menu](images/reset-password-and-main-menu.jpg)

![Calculator and summary](images/calculator-and-summary.jpg)

![Preferences and feedback](images/preferences-and-feedback.jpg)

## How to Run

1. Open the `Jupiter` folder in **NetBeans** as a project
2. In the **Services** tab, start **Java DB** and create a database called `jupiter` (username `jupiter`, password `jupiter`)
3. Connect to it and run [`database/schema.sql`](database/schema.sql) to create the tables
4. Run the project. It opens on the start screen (`jupiter.Jupiter`)

## Project Structure

```
├── Jupiter/                    # NetBeans project
│   └── src/jupiter/
│       ├── Jupiter.java            # Entry point
│       ├── JupiterMain.java        # Start screen
│       ├── LogIn.java              # Login
│       ├── SignIn.java             # Sign up and password rules
│       ├── PasswordReset.java      # Find the account to reset
│       ├── Reset.java              # Choose a new password
│       ├── Welcome.java            # Main menu
│       ├── JupiterCalculator.java  # Add, edit and delete subjects, calculate GPA
│       ├── Summary.java            # Summary table and printing
│       ├── Preference.java         # Background colour picker
│       ├── FeedbackDialog.java     # Feedback form
│       ├── Database.java           # All account queries in one place
│       └── User.java               # User data model
├── database/schema.sql         # Table definitions
├── images/                     # Screenshots and design diagrams
└── README.md
```

## Planned Improvements

- Add a salt to password hashing, or switch to bcrypt
- Use the official Saudi 5-point grade values instead of converting from the 4-point scale
- Send a real verification email before allowing a password reset

## About the Project

Built for the **Software Engineering** course at Imam Abdulrahman Bin Faisal University (first semester, 2024–2025).

I designed the app's structure, screens and database, and wrote the code, using AI tools to help with some parts.
