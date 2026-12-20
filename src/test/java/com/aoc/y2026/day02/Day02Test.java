package com.aoc.y2026.day02;

import static org.assertj.core.api.Assertions.assertThat;

import com.aoc.Input;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class Day02Test {

  private final Day02 day = new Day02();

  @ParameterizedTest
  @CsvSource({"p1s1,11", "p1s2,30", "p1s3,35", "input,3411"})
  void testSolvePart1(final String fileName, final int expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final int actual = day.solvePart1(input);

    // Then
    assertThat(actual).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"p2s1,33", "p2s2,55", "p2s3,103", "input,5623"})
  void testSolvePart2(final String fileName, final int expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final int actual = day.solvePart2(input);

    // Then
    assertThat(actual).isEqualTo(expected);
  }
}
