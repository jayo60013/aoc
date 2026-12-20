package com.aoc.y2026.day05;

import com.aoc.Day;
import com.google.common.collect.Lists;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Gatherers;
import java.util.stream.IntStream;

public class Day05 implements Day<Integer> {

  @Override
  public Integer solvePart1(final List<String> input) {
    final List<Instruction> buttons = parseInstructions(input.getFirst());

    return IntStream.rangeClosed(1, 3)
        .boxed()
        .flatMap(k -> Lists.cartesianProduct(Collections.nCopies(k, buttons)).stream())
        .map(Day05::executeButtonSequence)
        .distinct()
        .mapToInt(Integer::intValue)
        .sum();
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    final List<Instruction> buttons = parseInstructions(input.getFirst());
    final Set<Integer> visited = new HashSet<>();
    final Queue<Integer> queue = new ArrayDeque<>();
    queue.add(0);
    visited.add(0);

    while (!queue.isEmpty()) {
      final Integer screen = queue.poll();

      for (final Instruction instruction : buttons) {
        final int screenValue = executeButtonPress(instruction, Integer.toString(screen));

        if (screenValue > 9_999) continue;

        if (visited.add(screenValue)) queue.add(screenValue);
      }
    }

    return visited.stream().mapToInt(Integer::intValue).sum();
  }

  private static int executeButtonPress(final Instruction instruction, final String screen) {
    final String endScreen =
        switch (instruction.instructionType()) {
          case APPEND ->
              "0".equals(screen)
                  ? instruction.operand1().toString()
                  : screen + instruction.operand1();
          case MULTIPLY -> Integer.toString(Integer.parseInt(screen) * instruction.operand1());
          case DIVIDE -> Integer.toString(Integer.parseInt(screen) / instruction.operand1());
          case REPLACE ->
              screen.replace(
                  Integer.toString(instruction.operand1()),
                  Integer.toString(instruction.operand2()));
          case OCT -> Integer.toOctalString(Integer.parseInt(screen));
          case BKSP -> screen.length() == 1 ? "0" : screen.substring(0, screen.length() - 1);
        };
    return Integer.parseInt(endScreen);
  }

  private static int executeButtonSequence(final List<Instruction> instructions) {
    return instructions.stream()
        .gather(
            Gatherers.fold(
                () -> "0",
                (screen, instruction) -> Integer.toString(executeButtonPress(instruction, screen))))
        .mapToInt(Integer::parseInt)
        .findFirst()
        .orElseThrow();
  }

  private static List<Instruction> parseInstructions(final String input) {
    return Pattern.compile("\\[(.*?)\\]")
        .matcher(input)
        .results()
        .map(matchResult -> {
          final String instr = matchResult.group(1);

          if ("bksp".equals(instr)) return new Instruction(InstructionType.BKSP, null, null);
          if ("oct".equals(instr)) return new Instruction(InstructionType.OCT, null, null);

          if (instr.contains("/"))
            return new Instruction(
                InstructionType.DIVIDE, Integer.parseInt(instr.substring(1)), null);

          if (instr.contains("*"))
            return new Instruction(
                InstructionType.MULTIPLY, Integer.parseInt(instr.substring(1)), null);

          if (!instr.contains("->"))
            return new Instruction(InstructionType.APPEND, Integer.parseInt(instr), null);

          final int operand1 = Integer.parseInt(instr.substring(0, instr.indexOf("-")));
          final int operand2 = Integer.parseInt(instr.substring(instr.indexOf(">") + 1));
          return new Instruction(InstructionType.REPLACE, operand1, operand2);
        })
        .toList();
  }
}
