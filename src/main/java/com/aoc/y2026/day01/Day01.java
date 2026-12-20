package com.aoc.y2026.day01;

import com.aoc.Day;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day01 implements Day<Integer> {

  @Override
  public Integer solvePart1(final List<String> input) {
    return input.stream()
        .mapToInt(Integer::parseInt)
        .boxed()
        .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
        .entrySet()
        .stream()
        .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
        .limit(3)
        .map(Map.Entry::getKey)
        .reduce((acc, n) -> acc * n)
        .orElse(-1);
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    return input.stream()
        .mapToInt(Integer::parseInt)
        .boxed()
        .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
        .entrySet()
        .stream()
        .sorted(Map.Entry.comparingByValue())
        .limit(3)
        .map(Map.Entry::getKey)
        .reduce((acc, n) -> acc * n)
        .orElse(-1);
  }
}
