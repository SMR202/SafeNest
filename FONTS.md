# Poppins Font Installation

To use the Poppins font in this JavaFX application, you need to download the font files.

## Download Poppins Font

1. Go to Google Fonts: https://fonts.google.com/specimen/Poppins
2. Click "Download family" button
3. Extract the ZIP file

## Installation Steps

1. Create a `fonts` folder in the resources directory:

    ```
    src/main/resources/com/example/fonts/
    ```

2. Copy these font files from the downloaded Poppins folder to the fonts directory:
    - `Poppins-Regular.ttf` (weight 400)
    - `Poppins-Medium.ttf` (weight 500)
    - `Poppins-SemiBold.ttf` (weight 600)
    - `Poppins-Bold.ttf` (weight 700)

## Folder Structure

```
src/
└── main/
    └── resources/
        └── com/
            └── example/
                ├── fonts/
                │   ├── Poppins-Regular.ttf
                │   ├── Poppins-Medium.ttf
                │   ├── Poppins-SemiBold.ttf
                │   └── Poppins-Bold.ttf
                ├── login.fxml
                ├── signup.fxml
                └── styles.css
```

## Fallback Fonts

If the Poppins font files are not found, the application will automatically fall back to:

-   Segoe UI (Windows default)
-   Arial
-   System sans-serif

## Note

The font is already configured in `styles.css` with `@font-face` rules and will load automatically once the font files are placed in the correct location.
