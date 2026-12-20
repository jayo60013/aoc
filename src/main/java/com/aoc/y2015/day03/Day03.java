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
      santaPos = getNewPosition(santaPos, instructions.charAt(i));
      visited.add(santaPos);
    }

    return visited.size();
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    final String instructions = input.getFirst();
    final Set<Point> visited = new HashSet<>();
    Point santaPos = new Point(0, 0);
    Point roboSantaPos = new Point(0, 0);
    visited.add(santaPos);

    for (int i = 0; i < instructions.length(); i++) {
      if (i % 2 == 0) {
        santaPos = getNewPosition(santaPos, instructions.charAt(i));
        visited.add(santaPos);
      } else {
        roboSantaPos = getNewPosition(roboSantaPos, instructions.charAt(i));
        visited.add(roboSantaPos);
      }
    }

    return visited.size();
  }

  private static Point getNewPosition(final Point p, final char instruction) {
    return switch (instruction) {
      case '^' -> new Point(p.x(), p.y() + 1);
      case 'v' -> new Point(p.x(), p.y() - 1);
      case '<' -> new Point(p.x() - 1, p.y());
      case '>' -> new Point(p.x() + 1, p.y());
      default -> throw new IllegalArgumentException("Illegal instruction: " + instruction);
    };
  }

  record Point(int x, int y) {}
}
