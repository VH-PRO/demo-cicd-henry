package org.sebsy.cicd;

import java.util.Objects;

/**
 * A semantic version, as the course defines it: MAJOR.MINOR.PATCH.
 *
 * <p>This is the class the labs grow. It has no dependency and no I/O, so a unit test runs in
 * milliseconds and a coverage threshold means something.
 */
public record Version(int major, int minor, int patch) implements Comparable<Version> {

    public Version {
        if (major < 0 || minor < 0 || patch < 0) {
            throw new IllegalArgumentException(
                    "a version number is never negative: " + major + "." + minor + "." + patch);
        }
    }

    /** Parses {@code 1.4.2}. Anything else is rejected rather than guessed. */
    public static Version parse(String raw) {
        Objects.requireNonNull(raw, "raw");
        String[] parts = raw.strip().split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("expected MAJOR.MINOR.PATCH, got: " + raw);
        }
        try {
            return new Version(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("expected MAJOR.MINOR.PATCH, got: " + raw, e);
        }
    }

    /** Increments the patch version. */
    public Version nextPatch() {
        return new Version(major, minor, patch + 1);
    }

    /** Increments the minor version and resets the patch. */
    public Version nextMinor() {
        return new Version(major, minor + 1, 0);
    }

    /** Increments the major version and resets the minor and patch. */
    public Version nextMajor() {
        return new Version(major + 1, 0, 0);
    }

    @Override
    public int compareTo(Version other) {
        int m = Integer.compare(major, other.major);
        if (m != 0) {
            return m;
        }
        int n = Integer.compare(minor, other.minor);
        return n != 0 ? n : Integer.compare(patch, other.patch);
    }

    @Override
    public String toString() {
        return major + "." + minor + "." + patch;
    }

    public static boolean sameVersion(String first, String second) {
        return Objects.equals(first, second);
    }

    public boolean isStable() {
        return major > 0;
    }
}
