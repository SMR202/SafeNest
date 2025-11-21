# SafeNest - Home Security Application

A JavaFX-based home security application converted from React. This is a step-by-step recreation of the Smart Home Security App UI.

## Project Structure

```
SafeNest/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           ├── Main.java
│   │   │           └── controller/
│   │   │               └── LoginController.java
│   │   └── resources/
│   │       └── com/
│   │           └── example/
│   │               ├── login.fxml
│   │               └── styles.css
│   └── test/
└── pom.xml
```

## Features Implemented

### Login Page ✅

-   **Left Panel (Branding)**

    -   SecureHome logo with shield icon
    -   Hero title and subtitle
    -   Feature highlights (24/7 Monitoring, Smart Automation)
    -   Blue gradient background matching the React design

-   **Right Panel (Form)**
    -   Email input field with icon
    -   Password field with toggle visibility button
    -   Remember me checkbox
    -   Forgot password link
    -   Sign In button with hover effects
    -   Sign up link

## Running the Application

### Prerequisites

-   Java 21 or higher
-   Maven 3.6 or higher

### Build and Run

1. **Using Maven:**

    ```bash
    mvn clean javafx:run
    ```

2. **Using IntelliJ IDEA:**

    - Open the project in IntelliJ
    - Right-click on `Main.java`
    - Select "Run 'Main.main()'"

3. **Build JAR:**
    ```bash
    mvn clean package
    ```

## Design Notes

### Color Scheme

-   **Primary Blue:** #2563eb
-   **Dark Blue:** #1e40af
-   **Indigo:** #4338ca
-   **Background:** #f8fafc
-   **Text Gray:** #111827, #6b7280
-   **Input Background:** #f3f4f6

### Typography

-   Font Family: Segoe UI, Arial, sans-serif
-   Hero Title: 42px, weight 600
-   Brand Title: 28px, weight 600
-   Form Title: 32px, weight 500
-   Body Text: 14-18px

### Layout

-   Window Size: 1400x800
-   Two-column layout (50/50 split)
-   Left panel: Blue gradient with branding
-   Right panel: White with centered form (max-width 450px)

## Next Steps

### To Implement:

1. **Sign Up Page** - Similar layout to Login
2. **Dashboard** - Main application screen
3. **Authentication Logic** - Connect to backend/database
4. **Password Visibility Toggle** - Full implementation
5. **Form Validation** - Enhanced client-side validation
6. **Remember Me** - Persistent login functionality
7. **Password Recovery** - Forgot password flow

## Differences from React Version

1. **Icons:** Using emoji icons (🛡, ✉, 🔒, 👁) instead of Lucide React icons for simplicity
2. **Gradient:** JavaFX uses linear-gradient syntax slightly different from CSS
3. **Hover Effects:** Implemented using CSS pseudo-classes
4. **Password Toggle:** Requires swapping between PasswordField and TextField (simplified for now)

## Customization

### Changing Colors

Edit `src/main/resources/com/example/styles.css` and update the color values.

### Modifying Layout

Edit `src/main/resources/com/example/login.fxml` to adjust spacing, sizes, and structure.

### Adding Functionality

Edit `src/main/java/com/example/controller/LoginController.java` to add new features.

## Troubleshooting

### JavaFX Runtime Error

If you get "JavaFX runtime components are missing", make sure:

-   JavaFX dependencies are in pom.xml
-   You're using `mvn javafx:run` or have JavaFX modules configured

### CSS Not Loading

-   Check that the path in Main.java matches your CSS file location
-   Ensure the CSS file is in `src/main/resources/com/example/`

### FXML Load Error

-   Verify the fx:controller path in login.fxml matches your package structure
-   Check that all @FXML annotated fields match the fx:id in the FXML file

## License

Educational Project

## Author

Converted from React to JavaFX
