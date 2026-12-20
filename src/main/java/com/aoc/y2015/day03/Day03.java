package com.aoc.y2015.day03;

import com.aoc.Day;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day03 implements Day<Integer> {

  @Override
  public Integer solvePart1(final List<String> input) {
    final String instructions = input.getFirst();
    final Set<Point> visited = new HashSet<>();
    Point santaPos = new Point(0, 0);
    visited.add(santaPos);

    for (int i = 0; i < instructions.length(); i++) {
      santaPos = santaPos.move(instructions.charAt(i));
      visited.add(santaPos);
    }

    return visited.size();
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    final String instructions = input.getFirst();
    final Set<Point> visited = new HashSet<>();
    final Point[] positions = {new Point(0, 0), new Point(0, 0)};
    visited.add(positions[0]);

    for (int i = 0; i < instructions.length(); i++) {
      final int idx = i % 2;
      positions[idx] = positions[idx].move(instructions.charAt(i));
      visited.add(positions[idx]);
    }

    return visited.size();
  }

  record Point(int x, int y) {
    Point move(final char instruction) {
      return switch (instruction) {
        case '^' -> new Point(x, y + 1);
        case 'v' -> new Point(x, y - 1);
        case '<' -> new Point(x - 1, y);
        case '>' -> new Point(x + 1, y);
        default -> throw new IllegalArgumentException("Illegal instruction: " + instruction);
      };
    }
  }
}
