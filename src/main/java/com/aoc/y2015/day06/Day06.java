package com.aoc.y2015.day06;

import com.aoc.Day;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;

public class Day06 implements Day<Integer> {

  private static final int GRID_SIZE = 1_000;
  private static final int TOTAL_LIGHTS = GRID_SIZE * GRID_SIZE;
  private static final Pattern LINE =
      Pattern.compile(
          "(?<action>turn on|turn off|toggle) (?<x1>\\d+),(?<y1>\\d+) through (?<x2>\\d+),(?<y2>\\d+)");

  @Override
  public Integer solvePart1(final List<String> input) {
    final List<Instruction> instructions = parseInput(input);
    final boolean[] lights = new boolean[TOTAL_LIGHTS];

    for (final Instruction instruction : instructions) {
      for (int y = instruction.from().y(); y <= instruction.to().y(); y++) {
        for (int x = instruction.from().x(); x <= instruction.to().x(); x++) {
          final int i = y * GRID_SIZE + x;
          switch (instruction.action()) {
            case TURN_ON -> lights[i] = true;
            case TURN_OFF -> lights[i] = false;
            case TOGGLE -> lights[i] = !lights[i];
          }
        }
      }
    }

    return (int) IntStream.range(0, lights.length).filter(i -> lights[i]).count();
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    final List<Instruction> instructions = parseInput(input);
    final int[] lights = new int[TOTAL_LIGHTS];

    for (final Instruction instruction : instructions) {
      for (int y = instruction.from().y(); y <= instruction.to().y(); y++) {
        for (int x = instruction.from().x(); x <= instruction.to().x(); x++) {
          final int i = y * GRID_SIZE + x;
          switch (instruction.action()) {
            case TURN_ON -> lights[i]++;
            case TURN_OFF -> lights[i] = Math.max(lights[i] - 1, 0);
            case TOGGLE -> lights[i] += 2;
          }
        }
      }
    }

    return Arrays.stream(lights).sum();
  }

  private static List<Instruction> parseInput(final List<String> input) {
    return input.stream()
        .map(line -> {
          final Matcher m = LINE.matcher(line);
          if (!m.matches()) {
            throw new IllegalArgumentException("Invalid line: " + line);
          }

          return new Instruction(
              Action.fromString(m.group("action")),
              new Point(Integer.parseInt(m.group("x1")), Integer.parseInt(m.group("y1"))),
              new Point(Integer.parseInt(m.group("x2")), Integer.parseInt(m.group("y2"))));
        })
        .toList();
  }

  @RequiredArgsConstructor
  enum Action {
    TURN_ON("turn on"),
    TURN_OFF("turn off"),
    TOGGLE("toggle");

    private final String command;

    public static Action fromString(final String input) {
      return Arrays.stream(values())
          .filter(action -> action.command.equals(input))
          .findFirst()
          .orElseThrow(() -> new IllegalArgumentException("Unknown action: " + input));
    }
  }

  record Point(int x, int y) {}

  record Instruction(Action action, Point from, Point to) {}
}
