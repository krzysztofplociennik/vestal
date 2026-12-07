package com.plociennik.vestal.common.util;

import com.plociennik.vestal.common.VestalException;
import com.plociennik.vestal.config.AppConfig;
import com.plociennik.vestal.config.AppConfigManager;
import com.plociennik.vestal.config.OperatingSystem;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

class FilesUtilsTest {

    // ----------------------------------------------------------------
    // ---------- String getOperatingSystemFolderSeparator() ----------
    // ----------------------------------------------------------------

    @Test
    @DisplayName("LINUX → '/'")
    void getOperatingSystemFolderSeparator_linux() {
        // Arrange
        try (MockedStatic<AppConfigManager> mockedManager = Mockito.mockStatic(AppConfigManager.class)) {
            AppConfigManager mockInstance = Mockito.mock(AppConfigManager.class);
            mockedManager.when(AppConfigManager::getInstance).thenReturn(mockInstance);

            var config = Mockito.mock(AppConfig.class);
            config.operatingSystem = OperatingSystem.LINUX;
            Mockito.when(mockInstance.getCurrentConfig()).thenReturn(config);

            // Act
            String result = FilesUtils.getOperatingSystemFolderSeparator();

            // Assert
            Assertions.assertEquals("/", result);
        }
    }

    @Test
    @DisplayName("WINDOWS → '\\'")
    void getOperatingSystemFolderSeparator_windows() {
        // Arrange
        try (MockedStatic<AppConfigManager> mockedManager = Mockito.mockStatic(AppConfigManager.class)) {
            AppConfigManager mockInstance = Mockito.mock(AppConfigManager.class);
            mockedManager.when(AppConfigManager::getInstance).thenReturn(mockInstance);

            var config = Mockito.mock(AppConfig.class);
            config.operatingSystem = OperatingSystem.WINDOWS;
            Mockito.when(mockInstance.getCurrentConfig()).thenReturn(config);

            // Act
            String result = FilesUtils.getOperatingSystemFolderSeparator();

            // Assert
            Assertions.assertEquals("\\", result);
        }
    }

    @Test
    @DisplayName("LINUX separator matches File.separator on a Linux host (integration sanity)")
    void getOperatingSystemFolderSeparator_matchesPlatformWhenLinux() {
        // Arrange
        String osName = System.getProperty("os.name", "").toLowerCase();
        if (!osName.contains("linux")) {
            Assumptions.abort("Only meaningful on a Linux host");
        }

        try (MockedStatic<AppConfigManager> mockedManager = Mockito.mockStatic(AppConfigManager.class)) {
            AppConfigManager mockInstance = Mockito.mock(AppConfigManager.class);
            mockedManager.when(AppConfigManager::getInstance).thenReturn(mockInstance);

            var config = Mockito.mock(AppConfig.class);
            config.operatingSystem = OperatingSystem.LINUX;
            Mockito.when(mockInstance.getCurrentConfig()).thenReturn(config);

            // Act
            String result = FilesUtils.getOperatingSystemFolderSeparator();

            // Assert
            Assertions.assertEquals(java.io.File.separator, result);
        }
    }

    // -------------------------------------------------------------------------
    // ---------- void createEmptyDirectory(String path, String name) ----------
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Creates a new empty directory successfully")
    void createEmptyDirectory_success(@TempDir Path tempDir) {
        // Arrange
        String path = tempDir.toString();
        String name = "newFolder";

        // Act
        FilesUtils.createEmptyDirectory(path, name);

        // Assert
        Path folder = tempDir.resolve(name);
        Assertions.assertTrue(Files.exists(folder));
        Assertions.assertTrue(Files.isDirectory(folder));
        Assertions.assertEquals(0, FilesUtils.collectFrom(folder).size());
    }

    @Test
    @DisplayName("Throws VestalException if directory already exists")
    void createEmptyDirectory_dirAlreadyExists(@TempDir Path tempDir) throws IOException {
        // Arrange
        String name = "existingFolder";
        Files.createDirectories(tempDir.resolve(name));

        // Act & Assert
        VestalException ex = Assertions.assertThrows(
                VestalException.class,
                () -> FilesUtils.createEmptyDirectory(tempDir.toString(), name)
        );
        Assertions.assertEquals("1354_09092026", ex.getErrorID());
    }

    @Test
    @DisplayName("Throws VestalException if a file already exists at the target path")
    void createEmptyDirectory_fileAlreadyExists(@TempDir Path tempDir) throws IOException {
        // Arrange
        String filename = "someFile.txt";
        Files.writeString(tempDir.resolve(filename), "content");

        // Act & Assert
        VestalException ex = Assertions.assertThrows(
                VestalException.class,
                () -> FilesUtils.createEmptyDirectory(tempDir.toString(), filename)
        );

        Assertions.assertEquals("1354_09092026", ex.getErrorID());
    }

    // ---------------------------------------
    // ---------- paste_method_here ----------
    // ---------------------------------------

    @Test
    void getFile() {
    }

    @Test
    void getFileContents() {
    }
}