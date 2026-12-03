# Tasky — Room Database Assignment

Android (Java) app that implements the **Room Database** lecture (Task Dispatcher example) and completes it with an insert screen and a list screen.

**Student:** Samer Abo Shomar — 120222561

## Screens

1. **My Tasks (list):** every task saved in Room, shown as cards with photo, title, location, priority badge, status and date. Updates live through `LiveData`. An empty state appears when there are no tasks, and the **"Add Task" Floating Action Button** opens the insert screen.
2. **New Task (insert):** title and location fields with validation, priority (chips), status (toggle buttons) and a **photo picked from the gallery** (Android Photo Picker, no permission needed). Asks before discarding a half-filled form.
3. **Task Details:** full-size photo and all fields; mark as *In Progress* / *Completed*, or delete the task (Lecture 5 lab).

## Room components (from the lecture)

| Component | File |
| --- | --- |
| Entity | `data/local/entity/TaskEntity.java` (+ `image_path` column) |
| DAO with `LiveData` queries | `data/local/dao/TaskDao.java` |
| Type converters (`Date`, `Priority`) | `data/local/converters/Converters.java` |
| Database singleton | `data/local/AppDatabase.java` |
| Repository (background writes) | `data/repository/TaskRepository.java` |

Picked photos are copied (resized) into the app's private storage and the database stores that file path, so images stay available after the app restarts.

## Build

Open the project in Android Studio and press **Run**, or:

```
./gradlew assembleDebug
```
