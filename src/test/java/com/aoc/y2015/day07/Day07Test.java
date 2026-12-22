package com.aoc.y2015.day07;

import static org.assertj.core.api.Assertions.assertThat;

import com.aoc.Input;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class Day07Test {

  private final Day07 day = new Day07();

  @ParameterizedTest
  @CsvSource({
    "sample,d,72",
    "sample,e,507",
    "sample,f,492",
    "sample,g,114",
    "sample,h,65412",
    "sample,i,65079",
    "sample,x,123",
    "sample,y,456",
    "input,a,16076"
  })
  void testSolvePart1(final String fileName, final String wireToInspect, final int expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final Map<String, Character> actual = day.solvePart1(input);

    // Then
    assertThat((int) actual.get(wireToInspect)).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"input,2797"})
  void testSolvePart2(final String fileName, final int expected) {
    // Given
    final List<String> input = Input.lines(getClass(), fileName);

    // When
    final Map<String, Character> actual = day.solvePart2(input);

    // Then
    assertThat((int) actual.get("a")).isEqualTo(expected);
  }
}
