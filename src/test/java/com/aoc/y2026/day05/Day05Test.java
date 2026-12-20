package com.aoc.y2026.day05;

import static org.assertj.core.api.Assertions.assertThat;

import com.aoc.Input;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class Day05Test {

  private final Day05 day = new Day05();

  @ParameterizedTest
  @CsvSource({"sample,4268", "input,17847"})
  void testSolvePart1(final String fileName, final int expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final int actual = day.solvePart1(input);

    // Then
    assertThat(actual).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"sample,35332647", "input,44938430"})
  void testSolvePart2(final String fileName, final int expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final int actual = day.solvePart2(input);

    // Then
    assertThat(actual).isEqualTo(expected);
  }
}
