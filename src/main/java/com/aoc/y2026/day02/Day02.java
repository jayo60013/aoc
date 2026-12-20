package com.aoc.y2026.day02;

import com.aoc.Day;
import java.util.List;

public class Day02 implements Day<Integer> {

  private static final String WAYPOINTS = "roygbv";

  @Override
  public Integer solvePart1(final List<String> input) {
    final String program = input.getFirst();
    int total = 0;

    for (int i = 0; i < program.length(); i++) {
      while (WAYPOINTS.charAt(++total % 6) != program.charAt(i)) {}
    }

    return total;
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    final String program = input.getFirst();
    final int[] remaining = new int[6];

    program.chars().map(WAYPOINTS::indexOf).forEach(i -> remaining[i]++);

    int total = 0;

    for (int i = 0; i < program.length(); i++) {
      int n = total % 6;

      while (remaining[n] == 0) {
        n = (n + 5) % 6;
      }

      remaining[n]--;

      while (++total % 6 != n) {}
    }

    return total;
  }
}
