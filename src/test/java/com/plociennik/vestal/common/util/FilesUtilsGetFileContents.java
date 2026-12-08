package com.plociennik.vestal.common.util;

import com.plociennik.vestal.common.VestalException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

public class FilesUtilsGetFileContents {

    private static final String ERROR_ID = "1656_21092026";
    private static final String ERROR_MESSAGE_PART = "Something happened while trying to read file contents.";

    @Test
    void getFileContentsReturnsAllLines(@TempDir Path dir) {
        // Arrange
        File file = writeTempFile(dir, "line one", "line two", "line three");

        // Act
        List<String> result = FilesUtils.getFileContents(file);

        // Assert
        Assertions.assertThat(result).containsExactly("line one", "line two", "line three");
    }

    @Test
    void getFileContentsHandlesEmptyFile(@TempDir Path dir) {
        // Arrange
        File file = writeTempFile(dir);

        // Act
        List<String> result = FilesUtils.getFileContents(file);

        // Assert
        Assertions.assertThat(result).isEmpty();
    }

    @Test
    void getFileContentsPreservesEmptyLines(@TempDir Path dir) {
        // Arrange
        File file = writeTempFile(dir, "first", "", "third");

        // Act
        List<String> result = FilesUtils.getFileContents(file);

        // Assert
        Assertions.assertThat(result).containsExactly("first", "", "third");
    }

    @Test
    void getFileContentsThrowsForDirectory(@TempDir Path dir) {
        // Arrange
        File directory = dir.toFile();

        // Act Assert
        Assertions.assertThatThrownBy(() -> FilesUtils.getFileContents(directory))
                .isInstanceOfSatisfying(VestalException.class, ex ->
                        Assertions.assertThat(ex.getErrorID()).isEqualTo(ERROR_ID))
                .hasMessageContaining(ERROR_MESSAGE_PART);
    }

    @Test
    void getFileContentsThrowsForNullFile() {
        // Arrange Act Assert
        Assertions.assertThatThrownBy(() -> FilesUtils.getFileContents(null))
                .isInstanceOfSatisfying(VestalException.class, ex ->
                        Assertions.assertThat(ex.getErrorID()).isEqualTo(ERROR_ID))
                .hasMessageContaining(ERROR_MESSAGE_PART);
    }

    private File writeTempFile(@TempDir Path dir, String... lines) {
        try {
            Path file = dir.resolve("input.txt");
            java.nio.file.Files.write(file, java.util.Arrays.asList(lines));
            return file.toFile();
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
    }
}
