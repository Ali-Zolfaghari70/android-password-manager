# 🔐 Android Password Manager

A secure Android Password Manager developed with Kotlin and Jetpack Compose as part of the Native Mobile Development course at FH JOANNEUM.

The application focuses on secure password storage using Android Keystore, AES-256-GCM encryption, and biometric authentication.

## 🎯 Project Goals

- Store multiple password entries securely.
- Encrypt passwords before storing them.
- Use Android Keystore for cryptographic key management.
- Protect sensitive operations with biometric authentication.
- Follow the MVVM architecture pattern.
- Provide a simple and intuitive user interface.

## 🛠️ Technologies

| Technology | Purpose |
|---|---|
| Kotlin | Programming language |
| Jetpack Compose | User interface |
| Android Keystore | Secure key management |
| AES-256-GCM | Password encryption |
| BiometricPrompt | Biometric authentication |
| MVVM | Application architecture |
| Gradle | Build automation |

## 🏗️ Architecture

The project follows a modular MVVM structure:

```text
app/
├── data/
│   ├── local/
│   ├── model/
│   └── repository/
│
├── security/
│   ├── biometric/
│   └── keystore/
│
├── ui/
│   ├── components/
│   ├── screens/
│   ├── theme/
│   └── viewmodel/
│
└── MainActivity.kt
```

## 🔒 Security Features

Planned security features:

- AES-256-GCM authenticated encryption.
- Android Keystore-based key protection.
- Biometric authentication using BiometricPrompt and CryptoObject.
- Secure handling of initialization vectors (IVs).
- Detection and handling of biometric enrollment changes.
- No plaintext password storage.

## 🚧 Development Status

The project is currently under development.

- [x] Initial Android project setup
- [x] Gradle configuration
- [x] GitHub repository setup
- [x] MVVM package structure
- [ ] Password data model
- [ ] Password storage
- [ ] Android Keystore integration
- [ ] AES-256-GCM encryption
- [ ] Biometric authentication
- [ ] Error handling and security tests
- [ ] Release APK

## 🎓 Academic Context

Developed as Assignment A2 for the Native Mobile Development course at FH JOANNEUM, Austria.

## 👨‍💻 Author

**Ali Zolfaghari**

Mobile Software Development Student  
FH JOANNEUM – Graz, Austria

GitHub: [Ali-Zolfaghari70](https://github.com/Ali-Zolfaghari70)

---

*This project is developed for educational purposes.*