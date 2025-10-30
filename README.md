# Cursor Opener - PHPStorm Plugin

A PHPStorm plugin that adds a hotkey to quickly open the current file in Cursor editor.

## Features

- **Quick Access**: Open any file in Cursor with a single hotkey
- **Line Navigation**: Automatically opens the file at the same line where your cursor is positioned in PHPStorm
- **Context Aware**: Works from the editor, project view, or any file context
- **Cross-Platform**: Supports macOS, Windows, and Linux
- **Default Hotkey**: `Ctrl+Shift+P` (Windows/Linux) or `Cmd+Shift+P` (macOS)

## Prerequisites

Before building, ensure you have:

- **Java JDK 17 or later** installed
  - Check with: `java -version`
  - On macOS with Homebrew: `brew install openjdk@17`
  - Or download from [Adoptium](https://adoptium.net/)
- **Gradle** (optional - the wrapper will download it automatically)
  - On macOS with Homebrew: `brew install gradle` (optional)
  - The `gradlew` wrapper will handle Gradle automatically

## Installation

### Building from Source

1. **Navigate to the project directory:**

```bash
cd /Users/apple/Documents/work/air/php-storm-extension
```

2. **Make the Gradle wrapper executable** (first time only):

```bash
chmod +x gradlew
```

3. **Build the plugin:**

```bash
./gradlew buildPlugin
```

This will:

- Download Gradle automatically (if needed) on first run
- Download required IntelliJ dependencies
- Compile the Java source code
- Create a distributable ZIP file at `build/distributions/cursor-opener-1.0.0.zip`

4. **Install in PHPStorm:**
   - Open PHPStorm
   - Go to `File` → `Settings` (or `PHPStorm` → `Preferences` on macOS)
   - Navigate to `Plugins`
   - Click the gear icon → `Install Plugin from Disk...`
   - Select `build/distributions/cursor-opener-1.0.0.zip`
   - Click `OK` and restart PHPStorm when prompted

### Development Setup

1. **Install JDK 17 or later** (see Prerequisites above)

2. **Build the plugin:**

```bash
./gradlew buildPlugin
```

3. **Run the plugin in a sandbox IDE** (for testing):

```bash
./gradlew runIde
```

This launches a new instance of PHPStorm with your plugin loaded for testing.

### Build Commands

- **Build plugin ZIP**: `./gradlew buildPlugin`
- **Run tests**: `./gradlew test`
- **Clean build**: `./gradlew clean`
- **Run in sandbox**: `./gradlew runIde`
- **Build without tests**: `./gradlew buildPlugin -x test`

## Usage

1. **From Editor**:

   - Open any file in PHPStorm and position your cursor on a specific line
   - Press `Ctrl+Shift+P` (Windows/Linux) or `Cmd+Shift+P` (macOS)
   - The file will open in Cursor at the same line number

2. **From Context Menu**:

   - Right-click on any file in the project view or editor
   - Select `Open in Cursor`

3. **From Project View**:
   - Select any file in the project tree
   - Press the hotkey or use the context menu

## Configuration

The hotkey can be customized in PHPStorm:

1. Go to `File` → `Settings` → `Keymap`
2. Search for "Open in Cursor"
3. Right-click and choose `Add Keyboard Shortcut` to set your preferred key combination

## Requirements

- PHPStorm 2024.1 or later
- Cursor editor installed on your system
- macOS: Cursor should be in `/Applications/` or accessible via `open -a Cursor`
- Windows: Cursor should be installed in `%LOCALAPPDATA%\Programs\cursor\`
- Linux: `cursor` command should be available in PATH

## Troubleshooting

### "Failed to open file in Cursor" Error

1. **macOS**: Make sure Cursor is installed in `/Applications/` or accessible via Spotlight
2. **Windows**: Ensure Cursor is installed in the default location or add it to your PATH
3. **Linux**: Make sure the `cursor` command is available. You may need to create a symlink:
   ```bash
   sudo ln -s /path/to/cursor /usr/local/bin/cursor
   ```

### Hotkey Not Working

1. Check if the hotkey conflicts with another action in `Settings` → `Keymap`
2. Try using the context menu instead to verify the plugin is working
3. Restart PHPStorm after installation

## Development

### Project Structure

```
php-storm-extension/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/air/cursor/opener/
│       │       └── OpenInCursorAction.java
│       └── resources/
│           └── META-INF/
│               └── plugin.xml
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

### Building

```bash
# Build plugin
./gradlew buildPlugin

# Run plugin in sandbox IDE
./gradlew runIde

# Run tests
./gradlew test
```

## License

MIT License

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.
