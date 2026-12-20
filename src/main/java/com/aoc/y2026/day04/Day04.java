package com.aoc.y2026.day04;

import com.aoc.Day;
import java.util.List;
import java.util.stream.IntStream;

public class Day04 implements Day<Integer> {

  @Override
  public Integer solvePart1(final List<String> input) {
    return input.stream().mapToInt(Day04::countInstructions).sum();
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    final String barcode = String.join("", input);
    return countInstructions(barcode);
  }

  private static int countInstructions(final String barcode) {
    return IntStream.range(1, barcode.length())
        .filter(step -> isValidPattern(barcode, step))
        .findFirst()
        .orElse(barcode.length());
  }

  private static boolean isValidPattern(final String barcode, final int step) {
    final char[] pattern = new char[step];

    for (int i = 0; i < barcode.length(); i++) {
      final char ch = barcode.charAt(i);

      if (ch == '?') continue;

      final int idx = i % step;
      if (pattern[idx] != '\0' && pattern[idx] != ch) {
        return false;
      }

      pattern[idx] = ch;
    }

    return true;
  }
}
