package org.sebsy.cicd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Arrange / Act / Assert, one behaviour per test — the shape the labs extend. */
class VersionTest {

    @Test
    @DisplayName("parse reads MAJOR.MINOR.PATCH")
    void parse_reads_the_three_numbers() {
        Version version = Version.parse("1.4.2");

        assertEquals(1, version.major());
        assertEquals(4, version.minor());
        assertEquals(2, version.patch());
    }

    @Test
    @DisplayName("a feature resets the patch")
    void next_minor_resets_the_patch() {
        Version next = Version.parse("1.4.2").nextMinor();

        assertEquals("1.5.0", next.toString());
    }

    @Test
    @DisplayName("versions compare number by number, not as text")
    void compare_is_numeric() {
        assertTrue(Version.parse("1.10.0").compareTo(Version.parse("1.9.0")) > 0);
    }

    @Test
    @DisplayName("a malformed version is rejected, never guessed")
    void parse_rejects_garbage() {
        assertThrows(IllegalArgumentException.class, () -> Version.parse("1.4"));
    }

    @Test
    @DisplayName("a breaking change resets minor and patch")
    void next_major_resets_minor_and_patch() {
        // Arrange
        Version version = Version.parse("1.4.2");

        // Act
        Version next = version.nextMajor();

        // Assert
        assertEquals("2.0.0", next.toString());
    }

    @Test
    @DisplayName("parse accepts the zero version")
    void parse_accepts_zero_version() {
        // Arrange
        String raw = "0.0.0";

        // Act
        Version version = Version.parse(raw);

        // Assert
        assertEquals(0, version.major());
        assertEquals(0, version.minor());
        assertEquals(0, version.patch());
    }

    @Test
    @DisplayName("major version takes precedence over minor and patch")
    void compare_major_takes_precedence() {
        // Arrange
        Version first = Version.parse("2.0.0");
        Version second = Version.parse("1.99.99");

        // Act
        int result = first.compareTo(second);

        // Assert
        assertTrue(result > 0);
    }

    @Test
    @DisplayName("a fix increments only the patch")
    void next_patch_increments_only_patch() {
        // Arrange
        Version version = Version.parse("1.4.2");

        // Act
        Version next = version.nextPatch();

        // Assert
        assertEquals("1.4.3", next.toString());
    }

    @Test
    void same_version_compares_string_content() {
        String first = new String("1.4.2");
        String second = new String("1.4.2");

        boolean result = Version.sameVersion(first, second);

        assertTrue(result);
    }
}
