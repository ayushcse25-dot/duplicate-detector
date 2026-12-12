# Duplicate Detective

Duplicate Detective is a Java Swing desktop application that scans a selected directory and identifies duplicate files using file size grouping and SHA-256 hashing.

## Features

- Browse and select a directory.
- Recursively scan regular files in the selected directory.
- Group files by size before performing hash comparisons.
- Identify matching files using SHA-256 hashes.
- Display duplicate groups, file names, sizes, and file paths.
- Show scan totals, redundant copies, and estimated recoverable storage.
- Perform scanning in a background worker so the Swing interface remains responsive.

## Requirements

- JDK 8 or later
- No external dependencies

## Project structure

```text
src/
├── app/
│   └── Main.java
├── core/
│   ├── DuplicateFinder.java
│   └── FileScanner.java
├── gui/
│   └── MainFrame.java
├── interfaces/
│   └── Scannable.java
└── model/
    ├── DuplicateGroup.java
    └── FileInfo.java
```

## Compile

Run from the project root.

### Windows PowerShell

```powershell
New-Item -ItemType Directory -Force out
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

### macOS / Linux

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

## Run

```bash
java -cp out app.Main
```

The application opens a desktop window. Select a folder, then choose **Scan for Duplicates**.

## How it works

1. The selected directory is traversed recursively.
2. Regular files are grouped by file size.
3. Only groups with more than one file are hash-checked.
4. Files with matching SHA-256 hashes are reported as duplicates.
5. Potential recoverable storage is calculated by counting all but one file in each duplicate group.

## Safety

The current application reports duplicate files but does not delete or modify them. Review file paths before manually removing anything.
