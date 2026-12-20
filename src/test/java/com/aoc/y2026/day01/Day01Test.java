package com.aoc.y2026.day01;

import static org.assertj.core.api.Assertions.assertThat;

import com.aoc.Input;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class Day01Test {

  private final Day01 day01 = new Day01();

  @ParameterizedTest
  @CsvSource({"sample,186276", "input,134626765"})
  void testSolvePart1(final String fileName, final int expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final int actual = day01.solvePart1(input);

    // Then
    assertThat(actual).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"sample,193050", "input,220355787"})
  void testSolvePart2(final String fileName, final int expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final int actual = day01.solvePart2(input);

    // Then
    assertThat(actual).isEqualTo(expected);
  }
}
