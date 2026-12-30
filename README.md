# StudyHub

StudyHub is an Android app that helps students organize their coursework and find classmates to study with. Four classmates and I built it for a software engineering course at the University of Ottawa.

## Why we built it

Finding someone in the same course is only part of organizing a study group. You also need to know when the group meets and whether there’s room to join. We wanted students to be able to check those details and send a request in one place.

## Features

- Create courses and keep track of assignments
- Browse study groups and check availability
- Request to join a group and see whether the request is still pending
- Approve or decline requests as a group leader
- Manage users, course categories and groups as an administrator

## What I worked on

I worked mainly on how students find and join groups.

- I built the search so students can find groups by course code, title or category. For example, searching for `iti1121` also finds `ITI1121`.
- I added the option to request a spot in a group and check the status of that request.
- I also helped build the admin welcome screen.

## Technologies

- Kotlin and Jetpack Compose
- Firebase Authentication and Cloud Firestore
- Android Studio

## How to run it

1. Download or clone the repository and open it in Android Studio.
2. To use your own Firebase project, register the Android app as `com.example.studyhub`, enable email and password sign-in, and set up Cloud Firestore. Put your `google-services.json` file in the `app` folder.
3. Sync the project with Gradle.
4. Select a device or emulator running Android 16 (API 36) or later and click **Run**.

[UML class diagram](docs/StudyHub_UML.svg) · [PlantUML source](docs/StudyHub_UML.puml)

## Screenshots

<img src="https://github.com/user-attachments/assets/9ba5b90b-3901-44e8-83d1-1b844593da67" height="360" alt="Course form with a choice of cover images">

<img src="https://github.com/user-attachments/assets/97633309-585b-4fa9-9b9d-0be2cf90bd57" height="360" alt="Cybersecurity group with a Request to join button">

<img src="https://github.com/user-attachments/assets/569388f4-bd8d-4d2d-b89e-9e78813ee3b0" height="360" alt="Cybersecurity request pending while Java is still available">

<img src="https://github.com/user-attachments/assets/420f8965-09fe-4cba-aaab-eb4fe9be269d" height="360" alt="Administrator dashboard with three management options">

<img src="https://github.com/user-attachments/assets/d667b267-6392-4318-8f13-06517b4581dc" height="360" alt="Course categories with edit and delete controls">

<img src="https://github.com/user-attachments/assets/2257cedb-0183-4500-be47-3210368d33a8" height="360" alt="Group meeting details, capacity and membership controls">
