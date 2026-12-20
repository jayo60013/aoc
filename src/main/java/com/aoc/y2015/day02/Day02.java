package com.aoc.y2015.day02;

import com.aoc.Day;
import com.google.common.primitives.Ints;
import java.util.List;

public class Day02 implements Day<Integer> {

  @Override
  public Integer solvePart1(final List<String> input) {
    return input.stream().map(Dimension::parse).mapToInt(Dimension::getWrappingPaper).sum();
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    return input.stream().map(Dimension::parse).mapToInt(Dimension::getRibbonLength).sum();
  }

  record Dimension(int l, int w, int h) {
    int getWrappingPaper() {
      // surface area + area of smallest face
      return 2 * l * w + 2 * w * h + 2 * h * l + Ints.min(l * w, w * h, h * l);
    }

    int getRibbonLength() {
      // perimeter of every face - perimeter of biggest face + volume for the bow
      return (2 * l + 2 * w + 2 * h) - Ints.max(l, w, h) * 2 + (l * w * h);
    }

    static Dimension parse(final String input) {
      final String[] parts = input.split("x");

      return new Dimension(
          Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    }
  }
}
