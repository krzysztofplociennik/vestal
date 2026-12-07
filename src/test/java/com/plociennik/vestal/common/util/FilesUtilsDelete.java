package com.plociennik.vestal.common.util;

import com.plociennik.vestal.common.VestalException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FilesUtilsDelete {

    @Test
    @DisplayName("removes an existing file")
    void existingFile(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("toDelete.txt");
        Files.writeString(target, "aaa");
        Assertions.assertTrue(Files.exists(target));

        // Act
        FilesUtils.delete(target);

        // Assert
        Assertions.assertFalse(Files.exists(target));
    }

    @Test
    @DisplayName("removes a file in a nested path")
    void nestedFile(@TempDir Path tempDir) throws IOException {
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
    void emptyDirectory(@TempDir Path tempDir) throws IOException {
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
    void multipleFiles(@TempDir Path tempDir) throws IOException {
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
    void emptyFile(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("zero.bin");
        Files.createFile(target);

        // Act
        FilesUtils.delete(target);

        // Assert
        Assertions.assertFalse(Files.exists(target));
    }


    @Test
    @DisplayName("deleting non-existent path → VestalException 1326_31082026")
    void nonExistentPath(@TempDir Path tempDir) {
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
    @DisplayName("deleting non-empty directory → VestalException 1326_31082026")
    void nonEmptyDirectory(@TempDir Path tempDir) throws IOException {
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

}
