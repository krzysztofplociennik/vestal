package com.plociennik.vestal.common.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class FilesUtilsCollectFrom {

    @Test
    @DisplayName("empty directory -> empty list")
    void emptyDirectory(@TempDir Path tempDir) {
        // Arrange Act
        List<Path> paths = FilesUtils.collectFrom(tempDir);

        // Assert
        Assertions.assertTrue(paths.isEmpty());
    }

    @Test
    @DisplayName("single file at root is collected")
    void singleFileAtRoot(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file = tempDir.resolve("a.txt");
        Files.writeString(file, "hi");

        // Act
        List<Path> paths = FilesUtils.collectFrom(tempDir);

        // Assert
        Assertions.assertEquals(List.of(file), paths);
    }

    @Test
    @DisplayName("nested files are all collected (order-independent)")
    void nestedFiles(@TempDir Path firstLevelDir) throws IOException {
        // Arrange
        Path secondLevelDir = firstLevelDir.resolve("second_level");
        Path thirdLevelDir = secondLevelDir.resolve("third_level");
        Path firstLevelFile = firstLevelDir.resolve("first_level_file.txt");
        Path secondLevelFile = secondLevelDir.resolve("second_level_file.txt");
        Path thirdLevelFile = thirdLevelDir.resolve("third_level_file.txt");

        Files.createDirectories(secondLevelDir);
        Files.createDirectories(thirdLevelDir);

        Files.writeString(firstLevelFile, "f");
        Files.writeString(secondLevelFile, "s");
        Files.writeString(thirdLevelFile, "t");

        // Act
        List<Path> result = FilesUtils.collectFrom(firstLevelDir);

        // Assert
        Set<String> expected = Set.of(
                "first_level_file.txt",
                "second_level/second_level_file.txt",
                "second_level/third_level/third_level_file.txt"
        );
        Set<String> actual = relativize(result, firstLevelDir);
        Assertions.assertEquals(expected, actual);
        Assertions.assertEquals(3, result.size());
    }

    // ---------- .git handling ----------

    @Nested
    @DisplayName(".git directory handling")
    class GitHandling {

        @Test
        @DisplayName(".git at root is skipped entirely (its contents are not collected)")
        void gitAtRootIsSkipped(@TempDir Path tempDir) throws IOException {
            // Arrange
            Path girDir1 = tempDir.resolve(".git");
            Path gitFile1 = girDir1.resolve("config.ini");
            Path gitDir2 = girDir1.resolve("objects");
            Path gitFile2 = gitDir2.resolve("pack.dat");
            Path rootFile = tempDir.resolve("root.txt");

            Files.createDirectories(tempDir);
            Files.createDirectories(girDir1);
            Files.createDirectories(gitDir2);

            Files.writeString(gitFile2, "pack");
            Files.writeString(gitFile1, "config");
            Files.writeString(rootFile, "root");

            // Act
            List<Path> collectedPaths = FilesUtils.collectFrom(tempDir);

            // Assert
            Set<String> expected = Set.of("root.txt");
            Set<String> actual = relativize(collectedPaths, tempDir);
            Assertions.assertEquals(expected, actual);
        }

        @Test
        @DisplayName(".git nested inside another directory is also skipped")
        void nestedGitIsSkipped(@TempDir Path tempDir) throws IOException {
            // Arrange
            Path projectDir = tempDir.resolve("project");
            Path gitDir = projectDir.resolve(".git");
            Path gitFile1 = gitDir.resolve("HEAD");
            Path projectFile = projectDir.resolve("src.txt");

            Files.createDirectories(gitDir);

            Files.writeString(gitFile1, "ref: refs/heads/main");
            Files.writeString(projectFile, "keep");

            // Act
            List<Path> collectedPaths = FilesUtils.collectFrom(tempDir);

            // Assert
            Set<String> expected = Set.of("project/src.txt");
            Set<String> actual = relativize(collectedPaths, tempDir);
            Assertions.assertEquals(expected, actual);
        }

        @Test
        @DisplayName("a FILE named '.git' is NOT skipped (only directories are)")
        void collectFrom_fileNamedGitIsKept(@TempDir Path tempDir) throws IOException {
            // Arrange
            Path dotGitFile = tempDir.resolve(".git");
            Files.writeString(dotGitFile, "I am a file");

            // Act
            List<Path> actual = FilesUtils.collectFrom(tempDir);

            // Assert
            List<Path> expected = List.of(dotGitFile);
            Assertions.assertEquals(expected, actual);
        }

        @Test
        @DisplayName("lookalikes like '.github', 'my.git', '.git2' are NOT skipped")
        void collectFrom_similarNamesAreNotSkipped(@TempDir Path tempDir) throws IOException {
            // Arrange
            Path lookalikeDir1 = tempDir.resolve(".github");
            Path lookalikeDir2 = tempDir.resolve("my.git");
            Path lookalikeDir3 = tempDir.resolve(".git2");
            Path file1 = lookalikeDir1.resolve("f1");
            Path file2 = lookalikeDir2.resolve("f2");
            Path file3 = lookalikeDir3.resolve("f3");

            Files.createDirectories(lookalikeDir1);
            Files.createDirectories(lookalikeDir2);
            Files.createDirectories(lookalikeDir3);

            Files.writeString(file1, "1");
            Files.writeString(file2, "2");
            Files.writeString(file3, "3");

            // Act
            List<Path> collectedPaths = FilesUtils.collectFrom(tempDir);

            // Assert
            Set<String> expected = Set.of(".github/f1", "my.git/f2", ".git2/f3");
            Set<String> actual = relativize(collectedPaths, tempDir);
            Assertions.assertEquals(expected, actual);
        }
    }

    private static Set<String> relativize(List<Path> files, Path root) {
        return files.stream()
                .map(p -> root.relativize(p).toString().replace('\\', '/'))
                .collect(Collectors.toSet());
    }
}
