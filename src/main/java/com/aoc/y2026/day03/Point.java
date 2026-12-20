package com.aoc.y2026.day03;

import java.util.Comparator;

public record Point(int x, int y) implements Comparable<Point> {

  private static final Comparator<Point> READING_ORDER =
      Comparator.comparingInt(Point::y).thenComparingInt(Point::x);

  @Override
  public int compareTo(final Point other) {
    return READING_ORDER.compare(this, other);
  }
}
