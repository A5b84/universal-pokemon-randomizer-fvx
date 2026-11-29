package filefunctions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

public class FileNameFunctionsTest {

    @ParameterizedTest
    @MethodSource("getTestRemoveExtensionArguments")
    public void testRemoveExtension(String path, String expected) {
        assertEquals(expected, FileNameFunctions.removeExtension(path));
    }

    private static Stream<Arguments> getTestRemoveExtensionArguments() {
        return Stream.of(
                Arguments.of("a/b/c.nds", "a/b/c"),
                Arguments.of("a/b/c.tar.gz", "a/b/c"),
                Arguments.of("a/b/c", "a/b/c"),
                Arguments.of("a/b.txt/c", "a/b.txt/c"),
                Arguments.of("a\\b.txt\\c", "a\\b.txt\\c")
        );
    }
}
