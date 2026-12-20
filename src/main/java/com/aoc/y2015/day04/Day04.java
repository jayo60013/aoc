package com.aoc.y2015.day04;

import com.aoc.Day;
import com.google.common.hash.Hashing;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Day04 implements Day<Integer> {

  @Override
  public Integer solvePart1(final List<String> input) {
    return solveAdventCoin(input.getFirst(), 5);
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    return solveAdventCoin(input.getFirst(), 6);
  }

  private static int solveAdventCoin(final String secretKey, final int leadingZeros) {
    final String targetPrefix = "0".repeat(leadingZeros);

    for (int n = 0; n < Integer.MAX_VALUE; n++) {
      final String x = secretKey + n;
      final String hash = Hashing.md5().hashString(x, StandardCharsets.UTF_8).toString();
      if (hash.startsWith(targetPrefix)) return n;
    }

    throw new IllegalStateException("No matching AdventCoin found");
  }
}
