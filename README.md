# StudyHub

StudyHub is an Android application designed to help students organize their coursework, manage assignments and find study partners. Students can search for study groups, request membership and collaborate with classmates based on their courses and availability.

**Kotlin · Jetpack Compose · Firebase Authentication · Cloud Firestore**

## My Contributions

I'm [Rami Badran](https://github.com/RamiB17). I developed StudyHub alongside four other students as part of a software engineering class project. My responsibilities focused on study group discovery, membership requests and administrative functionality.

- Implemented case-insensitive study group search and filtering by course code, title and category.
- Developed membership request functionality, allowing students to request access to study groups and track their request status.
- Contributed to the administrator welcome screen and user interface.

## How Group Requests Work

Students can search for study groups associated with a specific course. When multiple groups are available, students can compare meeting times and locations before requesting to join.

Once a request is submitted, its status changes to **Pending**. The group leader can then approve or decline the request.

## Running the Application

1. Clone the repository.
2. Open the project in Android Studio.
3. Sync Gradle dependencies.
4. Configure Firebase Authentication and Cloud Firestore.
5. Run the application on an Android device or emulator.

To build a debug APK using Windows PowerShell, run the following command from the project root.

`.\gradlew.bat assembleDebug`

## Design Notes

- [UML Class Diagram](docs/StudyHub_UML.svg) · [PlantUML Source](docs/StudyHub_UML.puml)
- User roles are managed independently, allowing a single account to hold multiple roles.
- Group capacity excludes the group leader. A group with five available spots can accommodate five students plus the leader.
- Known limitation: deleting a user in the application does not release their email address for another registration.
