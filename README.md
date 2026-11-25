# Study Hub App Group 81

## Students Contributing to this project

| Name | Student Number | Github Username |
| :--- | :---: | :--- |
| Jean-François Gamache | 300420444 | 8x5y1a  |
| Mikey Gebara | 300496010 | MikeyG223  |
| Rami Badran | 300475926 | RamiB17  |
| Ismael Abed Ali | 300471260 | ismaelabd  |
| Ibrahima Badiane | 300380670 | Ibrahim-44|

## Github Repository

https://github.com/SEG2105-Garzon-uOttawa/seg2105f26-group_81_project

You can find our UML code (.puml) in /docs/StudyHub_UML.puml

## Notes

After deleting a user, it is not possible to re-use an account email for a new account due to limitation of Firebase Authentication implementation. 

For the UML, our implementation does not use generalization between User and individual roles. Instead, roles are handled separately from the User class, allowing users to be assigned roles dynamically.

This approach provides greater scalability and flexibility, as new roles and permissions can be introduced or modified without significantly changing the existing class structure or refactoring large portions of the codebase. It also separates user information from access-control logic, making the system easier to maintain and extend.

## Study Group Management

Study Group Leaders can:
- Create study groups associated with a course.
- View and manage their own study groups.
- Edit group information, meeting details and capacity.
- Activate or deactivate study groups.
- Delete study groups.

Study group information is stored in Firebase Firestore.
All core group management operations were manually tested
using the Pixel 7 Android emulator.
