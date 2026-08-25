# CipherVault

A JavaFX desktop application for encrypting and decrypting files using AES-GCM, with password-based key derivation via PBKDF2. Built entirely on JDK-native cryptography (`javax.crypto`) — no external crypto library, no database, just Java's standard library and a GUI wrapped around it.

## What This Demonstrates

- Real, correctly-implemented AES encryption — not a toy example
- **PBKDF2** password-based key derivation (65,536 iterations, 256-bit key) — passwords are never used directly as encryption keys
- A **random salt per file**, so identical passwords never produce identical keys
- A **random IV (initialization vector) per file**, so encrypting the same file twice never produces identical ciphertext
- **AES-GCM** (Galois/Counter Mode) — authenticated encryption that detects tampering and fails loudly on a wrong password, rather than silently producing garbage output
- Secure handling of password input as `char[]` rather than `String`, avoiding the security risks of Java's immutable string pool
- JavaFX drag-and-drop file handling, alongside a traditional file-picker fallback

## Tech Stack

- Java 17
- JavaFX 21 (Controls + FXML libraries — UI built programmatically, no FXML files used)
- `javax.crypto` (JDK-native — `Cipher`, `SecretKeyFactory`, `SecureRandom`)
- Maven (with the `javafx-maven-plugin`)

No database, no third-party crypto library, no Spring.

## Prerequisites

- JDK 17+
- Maven 3.8+

## Running It

```bash
mvn clean compile
mvn javafx:run
```

## How to Use

1. **Select a file** — either drag and drop it onto the drop zone, or click **Browse**
2. **Enter a password**
3. Click **Encrypt** — produces a new file with `.enc` appended to the original name, in the same folder
4. To reverse it: select the `.enc` file, enter the **same** password, click **Decrypt** — produces a restored file (with `.enc` stripped, or `decrypted_` prepended if the original name didn't end in `.enc`)
5. An incorrect password on decrypt fails cleanly with an error alert — it will never silently produce corrupted output, thanks to GCM's built-in authentication check

## How the Encryption Actually Works

### Key derivation (`AesEncryptor.deriveKey`)

The password is never used as the AES key directly. Instead:
1. A random 16-byte **salt** is generated per file
2. `PBKDF2WithHmacSHA256` runs the password + salt through 65,536 iterations of hashing, deliberately slow to make brute-force password guessing computationally expensive
3. The result is a proper 256-bit AES key

### Encryption (`AesEncryptor.encrypt`)

1. Generate a random salt (16 bytes) and IV (12 bytes)
2. Derive the AES key from the password + salt
3. Encrypt the file's bytes using `AES/GCM/NoPadding`, with a 128-bit authentication tag
4. Output format: `[salt][iv][ciphertext]` — concatenated into one file, so decryption only ever needs the password; the salt and IV travel with the file itself

### Decryption (`AesEncryptor.decrypt`)

1. Split the input back into `salt` (first 16 bytes), `iv` (next 12 bytes), and `ciphertext` (the rest)
2. Re-derive the key using the same password and the salt read from the file
3. Decrypt — if the password is wrong, GCM's authentication check fails and the operation throws, rather than returning corrupted plaintext

## Project Structure

```
CipherVaultApp.java   — JavaFX UI: drag-and-drop, file picker, password field, Encrypt/Decrypt buttons
crypto/
  AesEncryptor.java   — key derivation, encryption, decryption (the actual cryptography)
util/
  FileUtil.java       — simple whole-file read/write helpers
```

## Security Notes

- This project is built for learning and demonstrates correct use of standard cryptographic primitives — it has not undergone professional security review or penetration testing, and shouldn't be treated as a substitute for audited, production-grade encryption tools for genuinely sensitive data.
- Passwords are handled as `char[]` (not `String`) specifically so they can be explicitly cleared from memory after use, rather than lingering indefinitely in Java's string pool.
- There is no password strength enforcement — a weak password undermines even correctly-implemented AES-GCM, since PBKDF2's slowdown only raises the cost of brute-forcing, it doesn't make a weak password strong.

## Possible Future Directions

- Password strength meter/enforcement on the input field
- Batch encryption/decryption (multiple files at once)
- Progress indication for large files
- Secure deletion of the original file after successful encryption (currently the original plaintext file remains on disk untouched)