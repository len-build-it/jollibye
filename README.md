# Jollibye

Jollibye is a Java desktop kiosk for a fictional cemetery, made for the CC 104 final project.
It is a student parody of a fast-food ordering kiosk: customers pick a burial plot like a combo meal, add extras, and get an order number.
Tagline: "A service to die for."
Jollibye is not affiliated with any real company.

The app has two modes:

- **Customer kiosk**: browse sections, pick a plot on the map, customize the headstone and add-ons, book a Family Deal, and get a receipt.
- **Staff back office**: dashboard and analytics, bookings and plots (search, sort, find by ID), pending approvals, waitlists, activity log with undo, and SQL export.

## Requirements

- Windows 10 or 11.
- For the JAR and for IntelliJ: **Java 21 with JavaFX**.
  We use **Liberica Full JDK 21** (the "Full" package includes JavaFX).
  Download it from https://bell-sw.com/pages/downloads/ (choose JDK 21, Windows, Full JDK).
- The Windows zip needs no Java install, because it has its own runtime.

## Run the Windows app (easiest)

1. Unzip `Jollibye-Windows.zip` into any folder, for example the Desktop.
2. Open the `Jollibye` folder and double-click `Jollibye.exe`.

## Run the JAR

1. Install Liberica Full JDK 21 (see Requirements).
2. Put `jollibye.jar` in a folder.
3. Open Command Prompt or PowerShell in that folder and run:

```
java -jar jollibye.jar
```

## Open in IntelliJ IDEA

1. Choose **File > Open** and select this project folder.
2. Open **File > Project Structure > Project** and set the SDK to Liberica Full JDK 21.
   The project expects an SDK named `liberica-21`.
   If you have a different name, select your Liberica 21 SDK there.
3. Select the **Jollibye** run configuration and click **Run**.
   The main class is `jollibye.Launcher`.

The self-checks run with the **Checks** run configuration, or with `scripts\check.ps1` in PowerShell.

## Using the app

- The app opens in full screen, like a real kiosk.
  The window close button is turned off on purpose.
- Tap the attract screen to start ordering as a customer.
- To open the staff back office, click **Staff Login** or press **Ctrl+Shift+A**.
- Demo staff login:
  - Username: `admin`
  - Password: `byebee2026`
- To close the app, log in as staff and click **Exit System**.
- After 60 seconds with no input, the app returns to the attract screen and logs staff out.

## Data

- Records are saved in plain text files in a `data` folder next to `jollibye.jar` or `Jollibye.exe`, wherever the app is started from.
- On the first run there is no `data` folder, so the app creates it with sample data.
- If that folder cannot be written, for example under Program Files, the app uses a `Jollibye` folder in your user folder instead.
- Delete the `data` folder to reset to the sample data.
- The app also writes `backend\jollibye_data.sql`, an SQL copy of all records that matches `backend\schema.sql`.
  It is refreshed when the app starts and closes, and with the button on the staff dashboard.

## Project structure

| Folder | Contents |
| --- | --- |
| `src/main/java/jollibye` | App source code |
| `src/main/resources/jollibye` | Stylesheet, logo, mascot and product images |
| `src/test/java/jollibye/checks` | Self-checks for the algorithms, services and layouts |
| `backend` | SQL schema, database design notes and the SQL export |
| `docs` | Product specs, design notes and project deliverables |
| `scripts` | PowerShell scripts to check, run and package the app |

## Build from source

In PowerShell, from the project folder, with Liberica Full JDK 21 on the path:

```
.\scripts\check.ps1     # compile and run the self-checks
.\scripts\run.ps1       # compile and run the app
.\scripts\package.ps1   # build out\jollibye.jar
```

## Team

| Name | Role |
| --- | --- |
| Lenard Angelo Olajay | Team Lead |
| Jan Aris Andrade | Contributor |
| Charles Francis Dela Ostia | Contributor |
| Rutherford Balandra | Design |
| Kenji Alvarez Neuvo | Contributor |
