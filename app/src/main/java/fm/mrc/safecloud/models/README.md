# Shared Models

This directory contains shared data models used across all modules.

## Models

### User.java
- **Defined by**: Member 1
- **Used by**: All members
- **Purpose**: Represents user information in the system

### FileMetadata.java
- **Defined by**: Member 3
- **Used by**: Member 1 (for storage), Member 3 (for display)
- **Purpose**: Stores metadata about uploaded files

### EncryptedFile.java
- **Defined by**: Member 2
- **Used by**: Member 2 (for encryption), Member 3 (for file handling)
- **Purpose**: Represents an encrypted file with its encrypted key

## Usage Guidelines

1. **Do not modify these models without team consensus**
2. **Add new fields only after discussion**
3. **Keep models simple and focused**
4. **Document any changes in team meetings**

## Adding New Models

If you need a new shared model:
1. Discuss with team members first
2. Create the model in this directory
3. Document who defines it and who uses it
4. Update this README

