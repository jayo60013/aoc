package com.aoc.y2015.day05;

import com.aoc.Day;
import java.util.List;
import java.util.regex.Pattern;

public class Day05 implements Day<Integer> {

  @Override
  public Integer solvePart1(final List<String> input) {
    final Pattern threeVowels = Pattern.compile("(?:[^aeiou]*[aeiou]){3}");
    final Pattern repeatedLetter = Pattern.compile("([a-z])\\1");
    final Pattern illegalSequences = Pattern.compile("ab|cd|pq|xy");

    return (int)
        input.stream()
            .filter(string -> threeVowels.matcher(string).find())
            .filter(string -> repeatedLetter.matcher(string).find())
            .filter(string -> !illegalSequences.matcher(string).find())
            .count();
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    final Pattern rule1 = Pattern.compile("([a-z]{2}).*\\1");
    final Pattern rule2 = Pattern.compile("([a-z])[a-z]\\1");

    return (int)
        input.stream()
            .filter(string -> rule1.matcher(string).find())
            .filter(string -> rule2.matcher(string).find())
            .count();
  }
}
