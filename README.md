# 🔐 Android Password Manager

A secure Android Password Manager developed with **Kotlin** and **Jetpack Compose** as part of Assignment A2 for the Native Mobile Development course at **FH JOANNEUM**.

The application provides secure password storage using Android Keystore, AES-256-GCM encryption, and biometric authentication.

## 🎯 Project Goals

- Store multiple password entries.
- Encrypt passwords before storing them.
- Use Android Keystore for cryptographic key management.
- Protect password operations with biometric authentication.
- Follow the MVVM architecture pattern.
- Provide a simple and intuitive user interface.

## 🛠️ Technologies

| Technology | Purpose |
|---|---|
| Kotlin | Programming language |
| Jetpack Compose | User interface |
| Android Keystore | Secure key management |
| AES-256-GCM | Authenticated password encryption |
| BiometricPrompt | Biometric authentication |
| CryptoObject | Connects biometric authentication with cryptographic operations |
| Room | Local database storage |
| StateFlow | Reactive UI state management |
| MVVM | Application architecture |
| Gradle | Build automation |

## 🏗️ Architecture

The application follows the MVVM architecture pattern.

Main components include:

- **Data Layer:** Room database, DAO, entities, and repository.
- **Security Layer:** Android Keystore, AES encryption, and biometric authentication.
- **UI Layer:** Jetpack Compose screens and reusable UI components.
- **ViewModel:** Manages application state and communicates between the UI and data layers.

## 🔒 Security Features

- AES-256-GCM authenticated encryption for passwords.
- Cryptographic key stored in Android Keystore.
- Biometric authentication using BiometricPrompt and CryptoObject.
- A separate initialization vector (IV) is stored with each encrypted password.
- Biometric authentication is required when saving and revealing passwords.
- Biometric enrollment changes are detected through key invalidation.
- Passwords are stored encrypted, not as plaintext.
- Titles and usernames can be stored without encryption.

### Biometric Enrollment Changes

The application uses one encryption key for all password entries.

If a new biometric credential is enrolled and the key becomes invalidated, the application informs the user. The user can reset the encryption key and start again. Existing encrypted passwords are deleted because they can no longer be decrypted.

## 📱 Application Features

- Create password entries with a title, username, and password.
- Display a list of saved entries.
- Reveal passwords after successful biometric authentication.
- Hide revealed passwords.
- Delete password entries.
- Handle biometric cancellation and authentication errors.
- Reset the encryption key after biometric key invalidation.

## ⚙️ Requirements

- Android Studio
- JDK 17
- Android SDK 37
- Minimum Android version: Android 12 (API 31)

## 🚀 Build the Project

Clone the repository:

```bash
git clone https://github.com/Ali-Zolfaghari70/android-password-manager.git
```

Open the project in Android Studio and allow Gradle to synchronize.

To build the project on Windows:

```powershell
.\gradlew.bat build
```

To build the release variant:

```powershell
.\gradlew.bat assembleRelease
```

The signed release APK is generated separately using Android Studio's **Generate Signed Bundle / APK** wizard and the release signing keystore.

## 📋 Development Status

This project was developed as Assignment A2.

- [x] Android project setup and Gradle configuration
- [x] MVVM architecture
- [x] Room database and repository layer
- [x] Android Keystore integration
- [x] AES-256-GCM encryption and decryption
- [x] Biometric authentication with CryptoObject
- [x] Password creation, viewing, and deletion
- [x] Biometric cancellation and error handling
- [x] Biometric enrollment change handling
- [x] Signed release APK with R8
- [x] Application testing

## 🎓 Academic Context

**Course:** Native Mobile Development  
**Assignment:** A2 – Android Password Manager  
**Institution:** FH JOANNEUM, Austria

## 👨‍💻 Author

**Ali Zolfaghari**

Mobile Software Development  
FH JOANNEUM – Graz, Austria

GitHub: [Ali-Zolfaghari70](https://github.com/Ali-Zolfaghari70)

---

*This project was developed for educational purposes.*