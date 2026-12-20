package com.aoc.y2026.day06;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.aoc.Input;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

public class Day06Test {

  private final Day06 day = new Day06();

  @ParameterizedTest
  @CsvSource({"sample,6", "input,1461"})
  void testSolvePart1(final String fileName, final int expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final int actual = day.solvePart1(input);

    // Then
    assertThat(actual).isEqualTo(expected);
  }

  @ParameterizedTest
  @MethodSource("part2Args")
  void testSolvePart2(
      final String fileName,
      final int targetPoint,
      final Point id1,
      final Point id2,
      final Point id3,
      final String expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final Point actual = day.solvePart2(input, targetPoint, id1, id2, id3);

    // Then
    assertThat(actual.toString()).isEqualTo(expected);
  }

  private static Stream<Arguments> part2Args() {
    return Stream.of(
        arguments("sample", 7, new Point(11, 20), new Point(10, 22), new Point(12, 20), "12,22"),
        arguments("input", 2026, new Point(47, 30), new Point(29, 59), new Point(56, 35), "34,39"));
  }
}
