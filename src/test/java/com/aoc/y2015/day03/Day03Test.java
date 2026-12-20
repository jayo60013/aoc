package com.aoc.y2015.day03;

import static org.assertj.core.api.Assertions.assertThat;

import com.aoc.Input;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class Day03Test {

  private final Day03 day = new Day03();

  @ParameterizedTest
  @CsvSource({"sample,4", "input,2081"})
  void testSolvePart1(final String fileName, final int expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final int actual = day.solvePart1(input);

    // Then
    assertThat(actual).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"sample,3", "input,2341"})
  void testSolvePart2(final String fileName, final int expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final int actual = day.solvePart2(input);

    // Then
    assertThat(actual).isEqualTo(expected);
  }
}
