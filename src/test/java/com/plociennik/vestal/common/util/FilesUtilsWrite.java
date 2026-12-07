package com.plociennik.vestal.common.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FilesUtilsWrite {

    @Test
    @DisplayName("writes exact bytes to an existing directory")
    void existingDirectory(@TempDir Path tempDir) throws IOException {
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
    void emptyPayload(@TempDir Path tempDir) throws IOException {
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
    void binaryContentPreserved(@TempDir Path tempDir) throws IOException {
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
    void textRoundTrip(@TempDir Path tempDir) throws IOException {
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
    void secondWriteSucceeds(@TempDir Path tempDir) throws IOException {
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
    void shorterOverLongerMustTruncate(@TempDir Path tempDir) throws IOException {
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
    void createsMissingDirs_singleLevel(@TempDir Path tempDir) throws IOException {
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
    void createsMissingDirs_deepPath(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path target = tempDir.resolve("a").resolve("b").resolve("c").resolve("d").resolve("out.bin");
        Assertions.assertFalse(Files.exists(tempDir.resolve("a")));
        Assertions.assertFalse(Files.exists(tempDir.resolve("a").resolve("b")));
        Assertions.assertFalse(Files.exists(tempDir.resolve("a").resolve("b").resolve("c")));
        Assertions.assertFalse(Files.exists(tempDir.resolve("a").resolve("b").resolve("c").resolve("d")));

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
    void createsMissingDirs_alreadyExist(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path parent = tempDir.resolve("existing").resolve("dir");
        Files.createDirectories(parent);
        Path target = parent.resolve("out.bin");

        // Act
        FilesUtils.write(target, "ok".getBytes());

        // Assert
        Assertions.assertEquals("ok", Files.readString(target));
    }
}
