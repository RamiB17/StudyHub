# StudyHub

StudyHub is an Android app for organizing coursework and finding study partners. Students can track assignments, search for groups by course code, and request a spot in a group that fits their schedule.

**Kotlin · Jetpack Compose · Firebase Authentication · Cloud Firestore**

## My contributions

I’m [Rami Badran](https://github.com/RamiB17). I worked on the student side of group discovery and membership requests as part of a five-person team at the University of Ottawa (SEG2105, Fall 2026).

- Implemented study group search in `StudyGroupFinder`.
- Added the action for sending a membership request and showing its status for each group.
- Updated the administrator welcome screen.

## How group requests work

For example, two study groups might meet at different times for `SEG2105`. Searching for the course brings up both groups. If a student requests to join one, its status changes to **Pending** while the other group remains available. The group leader can then accept or decline the request.

## Running the app

Open the project root in Android Studio, sync Gradle, and run the **app** configuration on an Android device or emulator. Sign-in and shared data require a configured Firebase project with Authentication and Cloud Firestore.

To build a debug APK in Windows PowerShell, run `.\gradlew.bat assembleDebug` from the project root.

## Design notes

- [UML class diagram](docs/StudyHub_UML.svg) · [PlantUML source](docs/StudyHub_UML.puml)
- A user’s roles are assigned separately from the user account, so one account can hold multiple roles.
- A group’s capacity counts student members only. A group with five spots can include five students plus the leader.
- Known limitation: deleting a user in the app does not free the email address for another registration.

