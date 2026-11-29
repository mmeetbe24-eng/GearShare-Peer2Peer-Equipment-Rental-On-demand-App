# GearShare: Dynamic Peer-to-Peer Equipment Rental Marketplace
**Course:** UCS553: Enterprise Web Application  
**Technology:** Core Java, Object-Oriented Design Patterns, SQLite JDBC, JavaFX & Web UI

---

## 🎯 Syllabus Mapping (Units 1 to 5)

Every concept in your course syllabus is implemented in this codebase:

| Syllabus Unit | Core Topics | Corresponding Java Code in this Project |
| :--- | :--- | :--- |
| **Unit 1: Java Foundations & OOP** | JVM, JDK, Project Packages, Abstract Classes, Interfaces, Inheritance, Access Modifiers, Maven | • `com.gearshare.domain.model.RentalItem` (Abstract base class)<br>• Subclasses: `ElectronicsAsset`, `MachineryAsset`, `VehicleAsset`<br>• Interfaces: `BookingSubject`, `BookingObserver`<br>• Build file: `pom.xml` |
| **Unit 2: Exceptions, Collections & Generics** | Custom Exception Hierarchy, Collections (`ArrayList`, `HashMap`, `HashSet`), `Comparator`, `LocalDate`, `Optional` | • Custom Checked Exceptions: `ScheduleCollisionException`, `InvalidDateRangeException`, `GearShareException`<br>• Collections & Comparators: `EquipmentService.java`<br>• Date calculations: `DateUtil.java` |
| **Unit 3: File IO, Persistence & Logging** | Byte/Character Streams, Object Serialization/Deserialization, `config.properties`, `java.util.logging` | • Configuration: `AppConfig.java` & `src/main/resources/config.properties`<br>• Rotating Logging: `LoggerUtil.java` (writes to `gearshare-system.log`)<br>• Serialization: `BackupManager.java` (exports `.ser` snapshots) |
| **Unit 4: JDBC & Database Connectivity** | SQLite Connectivity, `PreparedStatement`, `ResultSet`, Transaction Management (commit/rollback), DAO Pattern | • Connection Manager: `DatabaseConnection.java`<br>• DAO Classes: `EquipmentDAO.java`, `BookingDAO.java`, `UserDAO.java`<br>• Atomic Transactions: `BookingDAO.createBookingWithSlot()` |
| **Unit 5: Interactive UI & Events** | JavaFX Stages, Scenes, Layouts (`BorderPane`, `VBox`, `HBox`, `GridPane`), TableView, Event Listeners, Alerts, Web UI | • JavaFX Desktop GUI: `JavaFXApp.java`<br>• Embedded HTTP Web Server: `WebServer.java`<br>• Rich Web Client: `src/main/resources/web/index.html`, `item-detail.html`, `owner-dashboard.html`, `error-demo.html` |

---

## 🚀 How to Run in VS Code

1. Launch **Visual Studio Code**.
2. Click **File $\rightarrow$ Open Folder...** and select:  
   `C:\Users\HP\Desktop\Java_Project`
3. If prompted to install recommended Java extensions (*Extension Pack for Java*), click **Install**.
4. In the Explorer tree, navigate to:  
   `src/main/java/com/gearshare/Main.java`
5. Click the **▶ Run** button at the top-right of the editor (or press **F5**).
6. The app will:
   - Initialize the local **SQLite database** (`gearshare.db`) and seed initial data.
   - Start the embedded web server at `http://localhost:8080`.
   - Automatically launch your browser to the **GearShare Marketplace** UI.
   - Provide an interactive menu in the VS Code terminal.

---

## 💻 1-Click Execution (Windows)

Simply double-click **`run.bat`** inside the `Java_Project` folder.

---

## 🧪 Key Demonstration Flows for Viva / Evaluation

1. **Equipment Catalog & Polymorphism:**
   - Open `http://localhost:8080/index.html` (or `JavaFXApp`).
   - Filter between `ElectronicsAsset`, `MachineryAsset`, and `VehicleAsset`.
   - Explain how `calculateSecurityDeposit()` is overridden polymorphically for each subclass.

2. **Dynamic Pricing Engine:**
   - Select the **RED V-Raptor 8K Camera**.
   - Show how the backend applies a **+20% weekend surge** and **-10% discount** for bookings $\ge$ 7 days.

3. **Double-Booking Collision Prevention (HTTP 409):**
   - Click *Simulate Overlapping Date Collision* (`error-demo.html`).
   - Explain how `BookingSlot.overlapsWith()` detects the conflicting date window and triggers `ScheduleCollisionException`.

4. **Observer Pattern Event Bus:**
   - Go to `owner-dashboard.html`.
   - Click **"Accept & Lock"** on an incoming booking request.
   - Show how `BookingService` notifies `EmailNotificationService` and `InAppNotificationService` in a decoupled, event-driven manner.
