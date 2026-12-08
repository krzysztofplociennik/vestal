package com.plociennik.vestal.common.util;

import com.plociennik.vestal.common.VestalException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FilesUtilsCreateEmptyDirectory {

    @Test
    @DisplayName("Creates a new empty directory successfully")
    void createEmptyDirectory(@TempDir Path tempDir) {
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
    void whenDirAlreadyExists_throwError(@TempDir Path tempDir) throws IOException {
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
    void whenFileAlreadyExists_throwError(@TempDir Path tempDir) throws IOException {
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

}
