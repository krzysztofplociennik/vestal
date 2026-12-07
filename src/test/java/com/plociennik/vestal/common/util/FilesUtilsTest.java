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
    // ---------- void write(Path path, byte[] fileContents) ----------
    // ----------------------------------------------------------------

    @Test
    @DisplayName("writes exact bytes to an existing directory")
    void write_existingDirectory(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("out.bin");
        byte[] payload = {1, 2, 3, 4, 5};

        // Act
        FilesUtils.write(target, payload);

        // Assert
        Assertions.assertTrue(Files.isRegularFile(target));
        Assertions.assertArrayEquals(payload, Files.readAllBytes(target));
    }

    @Test
    @DisplayName("empty byte array creates a zero-length file")
    void write_emptyPayload(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("empty.bin");
        byte[] payload = new byte[0];

        // Act
        FilesUtils.write(target, payload);

        // Assert
        Assertions.assertTrue(Files.isRegularFile(target));
        Assertions.assertEquals(0L, Files.size(target));
    }

    @Test
    @DisplayName("binary content (all 256 byte values) is preserved exactly")
    void write_binaryContentPreserved(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("bin.dat");
        byte[] payload = new byte[256];
        for (int i = 0; i < 256; i++) payload[i] = (byte) i;

        // Act
        FilesUtils.write(target, payload);

        // Assert
        Assertions.assertArrayEquals(payload, Files.readAllBytes(target));
    }

    @Test
    @DisplayName("text content is readable back as the same string")
    void write_textRoundTrip(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("note.txt");
        String text = "Hello, World!";
        byte[] payload = text.getBytes();

        // Act
        FilesUtils.write(target, payload);

        // Assert
        Assertions. assertEquals(text, Files.readString(target));
    }

    @Test
    @DisplayName("second write to the same path succeeds")
    void write_secondWriteSucceeds(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("x.txt");

        // Act
        FilesUtils.write(target, "first".getBytes());
        FilesUtils.write(target, "second".getBytes());

        // Assert
        Assertions.assertEquals("second", Files.readString(target));
    }

    @Test
    @DisplayName("writing shorter content over longer must truncate (no stale tail)")
    void write_shorterOverLongerMustTruncate(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("x.txt");

        // Act
        FilesUtils.write(target, "hello world".getBytes());
        FilesUtils.write(target, "hi".getBytes());

        // Assert
        byte[] withStaleTail = "hillo world".getBytes();
        byte[] actual = Files.readAllBytes(target);
        byte[] expected = "hi".getBytes();

        Assertions.assertNotEquals(withStaleTail, actual);
        Assertions.assertArrayEquals(expected, actual);
    }

    @Test
    @DisplayName("creates a single missing parent directory")
    void write_createsMissingDirs_singleLevel(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("sub").resolve("out.bin");
        Assertions.assertFalse(Files.exists(target.getParent()));

        // Act
        FilesUtils.write(target, "data".getBytes());

        // Assert
        Assertions.assertTrue(Files.exists(target.getParent()));
        Assertions.assertTrue(Files.isDirectory(tempDir.resolve("sub")));
        Assertions.assertTrue(Files.isRegularFile(target));
        Assertions.assertEquals("data", Files.readString(target));
    }

    @Test
    @DisplayName("creates multiple missing parent directories (deep path)")
    void write_createsMissingDirs_deepPath(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("a").resolve("b").resolve("c")
                .resolve("d").resolve("out.bin");
        Assertions.assertFalse(Files.exists(tempDir.resolve("a")));
        Assertions.assertFalse(Files.exists(tempDir.resolve("a").resolve("b")));
        Assertions.assertFalse(Files.exists(tempDir.resolve("a").resolve("b").resolve("c")));

        // Act
        FilesUtils.write(target, "deep".getBytes());

        // Assert
        Assertions.assertTrue(Files.isDirectory(tempDir.resolve("a")));
        Assertions.assertTrue(Files.isDirectory(tempDir.resolve("a").resolve("b")));
        Assertions.assertTrue(Files.isDirectory(tempDir.resolve("a").resolve("b").resolve("c")));
        Assertions.assertTrue(Files.isDirectory(target.getParent()));
        Assertions.assertEquals("deep", Files.readString(target));
    }

    @Test
    @DisplayName("does NOT fail when parent directories already exist")
    void write_createsMissingDirs_alreadyExist(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path parent = tempDir.resolve("existing").resolve("dir");
        Files.createDirectories(parent);
        Path target = parent.resolve("out.bin");

        // Act
        FilesUtils.write(target, "ok".getBytes());

        // Assert
        Assertions.assertEquals("ok", Files.readString(target));
    }

    // --------------------------------------------
    // ---------- void delete(Path path) ----------
    // --------------------------------------------

    @Test
    @DisplayName("removes an existing file")
    void delete_existingFile(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("toDelete.txt");
        Files.writeString(target, "bye");
        Assertions.assertTrue(Files.exists(target));

        // Act
        FilesUtils.delete(target);

        // Assert
        Assertions.assertFalse(Files.exists(target));
    }

    @Test
    @DisplayName("removes a file in a nested path")
    void delete_nestedFile(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path nested = tempDir.resolve("a").resolve("b");
        Files.createDirectories(nested);
        Path target = nested.resolve("file.bin");
        Files.writeString(target, "data");

        // Act
        FilesUtils.delete(target);

        // Assert
        Assertions.assertFalse(Files.exists(target));
        Assertions.assertTrue(Files.exists(nested));
    }

    @Test
    @DisplayName("removes an empty directory")
    void delete_emptyDirectory(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path emptyDir = tempDir.resolve("emptyDir");
        Files.createDirectory(emptyDir);

        // Act
        FilesUtils.delete(emptyDir);

        // Assert
        Assertions.assertFalse(Files.exists(emptyDir));
    }

    @Test
    @DisplayName("multiple sequential deletes all succeed")
    void delete_multipleFiles(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path f1 = tempDir.resolve("f1.txt");
        Path f2 = tempDir.resolve("f2.txt");
        Path f3 = tempDir.resolve("f3.txt");
        Files.writeString(f1, "1");
        Files.writeString(f2, "2");
        Files.writeString(f3, "3");

        // Act
        FilesUtils.delete(f1);
        FilesUtils.delete(f2);
        FilesUtils.delete(f3);

        // Assert
        Assertions.assertFalse(Files.exists(f1));
        Assertions.assertFalse(Files.exists(f2));
        Assertions.assertFalse(Files.exists(f3));
    }

    @Test
    @DisplayName("a zero-length (empty) file is deleted successfully")
    void delete_emptyFile(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("zero.bin");
        Files.createFile(target);

        // Act
        FilesUtils.delete(target);

        // Assert
        Assertions.assertFalse(Files.exists(target));
    }


    @Test
    @DisplayName("non-existent path → VestalException 1326_31082026")
    void delete_nonExistentPath(@TempDir Path tempDir) {
        // Arrange
        Path missing = tempDir.resolve("does").resolve("not").resolve("exist.txt");
        Assertions.assertFalse(Files.exists(missing));

        // Act & Assert
        VestalException ex = Assertions.assertThrows(
                VestalException.class,
                () -> FilesUtils.delete(missing));

        Assertions.assertEquals("1326_31082026", ex.getErrorID());
        Assertions.assertTrue(
                ex.getMessage().contains("does/not/exist.txt")
                        || ex.getMessage().contains("does\\not\\exist.txt"),
                "Message should include the path, was: " + ex.getMessage());
    }

    @Test
    @DisplayName("non-empty directory → VestalException 1326_31082026")
    void delete_nonEmptyDirectory(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path dir = tempDir.resolve("dirWithStuff");
        Files.createDirectory(dir);
        Files.writeString(dir.resolve("inner.txt"), "content");

        // Act & Assert
        VestalException ex = Assertions.assertThrows(
                VestalException.class,
                () -> FilesUtils.delete(dir));

        Assertions.assertEquals("1326_31082026", ex.getErrorID());
        Assertions.assertTrue(Files.exists(dir.resolve("inner.txt")));
    }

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