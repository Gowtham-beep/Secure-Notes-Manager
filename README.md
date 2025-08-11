
````markdown
# Secure Notes Manager (Java)

A simple command-line Java application to securely store and retrieve personal notes using AES encryption.  
Each note's content is encrypted with a password before being saved to disk, ensuring privacy even if the file is accessed directly.

## Features
- **Password-protected notes** — encrypts note content before saving.
- **AES encryption** (128-bit key derived from password via SHA-256).
- **Custom serialization** — title stored in plaintext, content stored encrypted.
- **Base64 encoding** for safe storage of encrypted binary data.
- **Simple CLI interface** for adding, viewing, saving, and loading notes.

## How It Works
- The `Note` class overrides Java’s `writeObject` / `readObject` methods to manually encrypt/decrypt note content during serialization.
- The password is never stored in the file — you must enter it again to decrypt after loading.
- Notes are saved to a `notes.ser` file.

## Usage
1. **Compile**
   ```bash
   javac SecureNotesManager.java
````

2. **Run**

   ```bash
   java SecureNotesManager
   ```

3. **Menu Options**

   ```
   1. Set/Change Password
   2. Add Note
   3. View Notes
   4. Save
   5. Load
   6. Exit
   ```

4. **Example Flow**

    * Set a password (menu option 1).
    * Add notes (menu option 2).
    * Save notes (menu option 4).
    * Later, load notes (menu option 5) — you’ll be prompted for the password.

## File Format

* Notes are stored in `notes.ser` as serialized Java objects.
* Titles are plaintext.
* Content is AES-encrypted and Base64-encoded.

## Limitations & Security Notes

* Uses AES in ECB mode (default) — not recommended for sensitive data in production.
* No salt or key stretching — passwords are directly hashed with SHA-256.
* Vulnerable to brute-force attacks if weak passwords are used.
* Relies on Java native serialization (unsafe for untrusted input).

## Future Improvements

* Switch to AES-GCM with random IV for better security.
* Add PBKDF2 (or Argon2) with salt for key derivation.
* Replace Java serialization with JSON or another safe format.
* Securely clear password data from memory after use.


