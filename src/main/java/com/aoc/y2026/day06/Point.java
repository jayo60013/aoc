package com.aoc.y2026.day06;

public record Point(int x, int y) {

  @Override
  public String toString() {
    return "%d,%d".formatted(x, y);
  }
}
