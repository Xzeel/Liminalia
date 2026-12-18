/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.update;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record ReleaseVersion(List<Integer> numbers, List<String> preRelease) implements Comparable<ReleaseVersion> {
    private static final Pattern FORMAT =
            Pattern.compile("[vV]?(\\d{1,9}(?:\\.\\d{1,9})*)(?:-([0-9A-Za-z]+(?:\\.[0-9A-Za-z]+)*))?(?:\\+[0-9A-Za-z.-]+)?");
    private static final Pattern DIGITS = Pattern.compile("\\d+");

    public static Optional<ReleaseVersion> parse(String text) {
        Matcher matcher = FORMAT.matcher(text);
        if (!matcher.matches()) {
            return Optional.empty();
        }
        List<Integer> numbers = Arrays.stream(matcher.group(1).split("\\.")).map(Integer::valueOf).toList();
        String suffix = matcher.group(2);
        List<String> preRelease = suffix == null ? List.of() : List.of(suffix.split("\\."));
        return Optional.of(new ReleaseVersion(numbers, preRelease));
    }

    @Override
    public int compareTo(ReleaseVersion other) {
        int length = Math.max(numbers.size(), other.numbers.size());
        for (int index = 0; index < length; index++) {
            int difference = Integer.compare(part(index), other.part(index));
            if (difference != 0) {
                return difference;
            }
        }
        return comparePreRelease(preRelease, other.preRelease);
    }

    private int part(int index) {
        return index < numbers.size() ? numbers.get(index) : 0;
    }

    private static int comparePreRelease(List<String> left, List<String> right) {
        if (left.isEmpty() || right.isEmpty()) {
            return Boolean.compare(left.isEmpty(), right.isEmpty());
        }
        int shared = Math.min(left.size(), right.size());
        for (int index = 0; index < shared; index++) {
            int difference = compareIdentifier(left.get(index), right.get(index));
            if (difference != 0) {
                return difference;
            }
        }
        return Integer.compare(left.size(), right.size());
    }

    private static int compareIdentifier(String left, String right) {
        boolean leftNumeric = DIGITS.matcher(left).matches();
        boolean rightNumeric = DIGITS.matcher(right).matches();
        if (leftNumeric && rightNumeric) {
            return new BigInteger(left).compareTo(new BigInteger(right));
        }
        if (leftNumeric != rightNumeric) {
            return leftNumeric ? -1 : 1;
        }
        return left.compareTo(right);
    }
}
