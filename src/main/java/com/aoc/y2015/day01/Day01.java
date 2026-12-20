package com.aoc.y2015.day01;

import com.aoc.Day;
import java.util.List;

public class Day01 implements Day<Integer> {

  @Override
  public Integer solvePart1(final List<String> input) {
    final String instructions = input.getFirst();
    int floor = 0;

    for (int i = 0; i < instructions.length(); i++) {
      final char instruction = instructions.charAt(i);

      switch (instruction) {
        case '(' -> floor++;
        case ')' -> floor--;
        default -> throw new IllegalArgumentException("Unexpected instruction: " + instruction);
      }
    }

    return floor;
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    final String instructions = input.getFirst();
    int floor = 0;

    for (int i = 0; i < instructions.length(); i++) {
      final char instruction = instructions.charAt(i);

      switch (instruction) {
        case '(' -> floor++;
        case ')' -> floor--;
        default -> throw new IllegalArgumentException("Unexpected instruction: " + instruction);
      }

      if (floor == -1) return i + 1;
    }

    throw new IllegalArgumentException("Santa never enters the basement");
  }
}
