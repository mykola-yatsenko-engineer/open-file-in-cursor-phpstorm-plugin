package com.air.cursor.opener;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;

public class OpenInCursorAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) {
            return;
        }

        VirtualFile file = e.getData(CommonDataKeys.VIRTUAL_FILE);
        Editor editor = e.getData(CommonDataKeys.EDITOR);

        // Try to get file from editor if not available from event
        if (file == null && editor != null) {
            file = FileEditorManager.getInstance(project).getSelectedFiles()[0];
        }

        // Fallback to currently selected file in project view
        if (file == null) {
            VirtualFile[] selectedFiles = e.getData(CommonDataKeys.VIRTUAL_FILE_ARRAY);
            if (selectedFiles != null && selectedFiles.length > 0) {
                file = selectedFiles[0];
            }
        }

        if (file == null || !file.exists()) {
            Messages.showWarningDialog(
                project,
                "No file selected to open in Cursor.",
                "Cursor Opener"
            );
            return;
        }

        // Get current line number from editor (1-based for user display)
        int lineNumber = -1;
        if (editor != null) {
            lineNumber = editor.getCaretModel().getLogicalPosition().line + 1; // Convert 0-based to 1-based
        }

        Path filePath = Path.of(file.getPath());
        openFileInCursor(project, filePath, lineNumber);
    }

    private void openFileInCursor(Project project, Path filePath, int lineNumber) {
        try {
            // Get the absolute path
            String absolutePath = filePath.toAbsolutePath().toString();
            
            // Detect OS and construct appropriate command
            String os = System.getProperty("os.name").toLowerCase();
            ProcessBuilder processBuilder;

            if (os.contains("mac")) {
                // macOS: prefer cursor command if available (uses --goto for line numbers)
                // Otherwise fall back to open -a Cursor
                // Check if cursor command is available in PATH
                String[] cursorCheckCmd = {"/usr/bin/which", "cursor"};
                boolean cursorAvailable = false;
                try {
                    Process checkProcess = new ProcessBuilder(cursorCheckCmd).start();
                    cursorAvailable = (checkProcess.waitFor() == 0);
                } catch (Exception ignored) {
                    // cursor command not available
                }
                
                if (cursorAvailable) {
                    // Use cursor command with --goto option for line navigation
                    if (lineNumber > 0) {
                        String gotoPath = absolutePath + ":" + lineNumber;
                        processBuilder = new ProcessBuilder("cursor", "--goto", gotoPath);
                    } else {
                        processBuilder = new ProcessBuilder("cursor", absolutePath);
                    }
                } else {
                    // Fallback to open -a Cursor (line numbers may not work perfectly)
                    processBuilder = new ProcessBuilder(
                        "open",
                        "-a",
                        "Cursor",
                        absolutePath
                    );
                }
            } else if (os.contains("win")) {
                // Windows: use cursor command with --goto for line numbers
                String cursorPath = System.getenv("LOCALAPPDATA") + "\\Programs\\cursor\\Cursor.exe";
                if (lineNumber > 0) {
                    String gotoPath = absolutePath.replace("\\", "/") + ":" + lineNumber;
                    // Use direct executable with --goto option
                    processBuilder = new ProcessBuilder(cursorPath, "--goto", gotoPath);
                } else {
                    // No line number, just open the file
                    processBuilder = new ProcessBuilder(cursorPath, absolutePath);
                }
            } else {
                // Linux: use cursor command with --goto for line numbers
                if (lineNumber > 0) {
                    String gotoPath = absolutePath + ":" + lineNumber;
                    processBuilder = new ProcessBuilder("cursor", "--goto", gotoPath);
                } else {
                    processBuilder = new ProcessBuilder("cursor", absolutePath);
                }
            }

            processBuilder.start();
        } catch (IOException ex) {
            Messages.showErrorDialog(
                project,
                "Failed to open file in Cursor: " + ex.getMessage() + 
                "\n\nMake sure Cursor is installed and accessible in your PATH.",
                "Cursor Opener Error"
            );
        }
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        boolean enabled = project != null;
        
        // Check if there's a file available
        VirtualFile file = e.getData(CommonDataKeys.VIRTUAL_FILE);
        if (file == null) {
            Editor editor = e.getData(CommonDataKeys.EDITOR);
            if (editor != null && project != null) {
                VirtualFile[] selectedFiles = FileEditorManager.getInstance(project).getSelectedFiles();
                enabled = enabled && selectedFiles.length > 0;
            }
        }
        
        e.getPresentation().setEnabledAndVisible(enabled);
    }
}

