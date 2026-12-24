# StudyHub

StudyHub is an Android application designed to help students organize their coursework, manage assignments and find study partners. Students can search for study groups, request membership and collaborate with classmates based on their courses and availability.

**Kotlin · Jetpack Compose · Firebase Authentication · Cloud Firestore**

## My Contributions

I'm [Rami Badran](https://github.com/RamiB17). I developed StudyHub alongside four other students as part of a software engineering class project. My responsibilities focused on study group discovery, membership requests and administrative functionality.

- Implemented case-insensitive study group search and filtering by course code, title and category.
- Developed membership request functionality, allowing students to request access to study groups and track their request status.
- Contributed to the administrator welcome screen and user interface.

## App Screenshots

<img width="321" height="585" alt="admin-dashboard" src="https://github.com/user-attachments/assets/420f8965-09fe-4cba-aaab-eb4fe9be269d" />
<img width="323" height="582" alt="browse-groups" src="https://github.com/user-attachments/assets/97633309-585b-4fa9-9b9d-0be2cf90bd57" />
<img width="321" height="602" alt="categories" src="https://github.com/user-attachments/assets/d667b267-6392-4318-8f13-06517b4581dc" />
<img width="325" height="582" alt="create-course" src="https://github.com/user-attachments/assets/9ba5b90b-3901-44e8-83d1-1b844593da67" />
<img width="296" height="582" alt="group-management" src="https://github.com/user-attachments/assets/2257cedb-0183-4500-be47-3210368d33a8" />
<img width="351" height="591" alt="request-pending" src="https://github.com/user-attachments/assets/569388f4-bd8d-4d2d-b89e-9e78813ee3b0" />



### Student View

| Create a Course | Browse Study Groups | Check Request Status |
|:---:|:---:|:---:|
| <img src="screenshots/create-course.webp" height="360" alt="Course form with a choice of cover images"> | <img src="screenshots/browse-groups.webp" height="360" alt="Cybersecurity group with a Request to join button"> | <img src="screenshots/request-pending.webp" height="360" alt="Cybersecurity request pending while Java is still available"> |

In the last two screens, **Cybersecurity** changes from **Request to join** to **Request status: pending**. The student can still request a spot in **Java**, while **Small Study group** is already full.

### Administrator View

| Dashboard | Course Categories | Group Management |
|:---:|:---:|:---:|
| <img src="screenshots/admin-dashboard.webp" height="360" alt="Administrator dashboard with three management options"> | <img src="screenshots/categories.webp" height="360" alt="Course categories with edit and delete controls"> | <img src="screenshots/group-management.webp" height="360" alt="Group meeting details, capacity and membership controls"> |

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

```powershell
.\gradlew.bat assembleDebug
```

## Design Notes

- [UML Class Diagram](docs/StudyHub_UML.svg) · [PlantUML Source](docs/StudyHub_UML.puml)
- User roles are managed independently, allowing a single account to hold multiple roles.
- Group capacity excludes the group leader. A group with five available spots can accommodate five students plus the leader.
- Known limitation: deleting a user in the application does not release their email address for another registration.
