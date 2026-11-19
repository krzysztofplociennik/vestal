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
    void whenPathExists_returnsFile() {
        Path path = Path.of("some/existing/file.txt");

        try (MockedStatic<FilesUtils> mockedStatic = mockStatic(FilesUtils.class)) {
            mockedStatic
                    .when(() -> FilesUtils.doesPathExist(path.toString()))
                    .thenReturn(true);
            mockedStatic
                    .when(() -> FilesUtils.getFile(path))
                    .thenCallRealMethod();

            File result = FilesUtils.getFile(path);

            Assertions.assertNotNull(result);
            Assertions.assertEquals(path.toFile(), result);
        }
    }

    @Test
    void whenPathDoesNotExist_throwsVestalException() {
        Path path = Path.of("missing/file.txt");

        try (MockedStatic<FilesUtils> mockedStatic = mockStatic(FilesUtils.class)) {
            mockedStatic
                    .when(() -> FilesUtils.doesPathExist(path.toString()))
                    .thenReturn(false);
            mockedStatic
                    .when(() -> FilesUtils.getFile(path))
                    .thenCallRealMethod();

            VestalException exception = Assertions.assertThrows(
                    VestalException.class,
                    () -> FilesUtils.getFile(path)
            );

            Assertions.assertEquals("1651_21092026", exception.getErrorID());
            Assertions.assertEquals(
                    "(1651_21092026) The file on the path: [%s] is missing.".formatted(path.toString()),
                    exception.getMessage()
            );
        }
    }
}
