package com.plociennik.vestal.common.util;

import com.plociennik.vestal.common.VestalException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.File;
import java.nio.file.Path;

import static org.mockito.Mockito.mockStatic;

public class FilesUtilsGetFile {

    @Test
    void whenFileExists_returnsFile() {
        // Arrange
        Path existingFilePath = Path.of("some/existing/file.txt");

        try (MockedStatic<FilesUtils> mockedStatic = mockStatic(FilesUtils.class)) {
            mockedStatic
                    .when(() -> FilesUtils.doesPathExist(existingFilePath.toString()))
                    .thenReturn(true);
            mockedStatic
                    .when(() -> FilesUtils.getFile(existingFilePath))
                    .thenCallRealMethod();

            // Act
            File result = FilesUtils.getFile(existingFilePath);

            // Assert
            Assertions.assertNotNull(result);
            Assertions.assertEquals(existingFilePath.toFile(), result);
        }
    }

    @Test
    void whenFileDoesNotExist_throwsVestalException() {
        // Arrange
        Path path = Path.of("missing/file.txt");

        try (MockedStatic<FilesUtils> mockedStatic = mockStatic(FilesUtils.class)) {
            mockedStatic
                    .when(() -> FilesUtils.doesPathExist(path.toString()))
                    .thenReturn(false);
            mockedStatic
                    .when(() -> FilesUtils.getFile(path))
                    .thenCallRealMethod();

            // Act
            VestalException exception = Assertions.assertThrows(
                    VestalException.class,
                    () -> FilesUtils.getFile(path)
            );

            // Assert
            Assertions.assertEquals("1651_21092026", exception.getErrorID());
            Assertions.assertEquals(
                    "(1651_21092026) The file on the path: [%s] is missing.".formatted(path.toString()),
                    exception.getMessage()
            );
        }
    }
}
