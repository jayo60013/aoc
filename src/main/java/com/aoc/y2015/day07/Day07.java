package com.aoc.y2015.day07;

import com.aoc.Day;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day07 implements Day<Map<String, Character>> {

  private static final Pattern ASSIGNMENT_PATTERN =
      Pattern.compile("(?<operand1>[a-z0-9]+) -> (?<output>[a-z0-9]+)");
  private static final Pattern UNARY_OPERATOR_PATTERN =
      Pattern.compile("NOT (?<operand1>[a-z0-9]+) -> (?<output>[a-z0-9]+)");
  private static final Pattern BIFUNCTION_PATTERN =
      Pattern.compile(
          "(?<operand1>[a-z0-9]+) (?<opcode>AND|OR|LSHIFT|RSHIFT) (?<operand2>[a-z0-9]+) -> (?<output>[a-z]+)");

  @Override
  public Map<String, Character> solvePart1(final List<String> input) {
    final List<Instruction> instructions = parseInput(input);
    final Queue<Instruction> tryLater = new ArrayDeque<>();
    final Map<String, Character> variables = new HashMap<>();

    for (final Instruction instruction : instructions) {
      try {
        switch (instruction.opCode) {
          case ASSIGNMENT ->
              variables.put(instruction.output(), getValue(instruction.operand1(), variables));
          case AND ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          & getValue(instruction.operand2(), variables)));
          case OR ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          | getValue(instruction.operand2(), variables)));
          case LSHIFT ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          << getValue(instruction.operand2(), variables)));
          case RSHIFT ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          >>> getValue(instruction.operand2(), variables)));
          case NOT ->
              variables.put(
                  instruction.output(), (char) (~getValue(instruction.operand1(), variables)));
        }
      } catch (VariableUseBeforeAssignment _) {
        tryLater.add(instruction);
      }
    }

    while (!tryLater.isEmpty()) {
      final Instruction instruction = tryLater.poll();
      try {
        switch (instruction.opCode) {
          case ASSIGNMENT ->
              variables.put(instruction.output(), getValue(instruction.operand1(), variables));
          case AND ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          & getValue(instruction.operand2(), variables)));
          case OR ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          | getValue(instruction.operand2(), variables)));
          case LSHIFT ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          << getValue(instruction.operand2(), variables)));
          case RSHIFT ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          >>> getValue(instruction.operand2(), variables)));
          case NOT ->
              variables.put(
                  instruction.output(), (char) (~getValue(instruction.operand1(), variables)));
        }
      } catch (VariableUseBeforeAssignment _) {
        tryLater.add(instruction);
      }
    }
    return variables;
  }

  @Override
  public Map<String, Character> solvePart2(final List<String> input) {
    final List<Instruction> instructions = parseInput(input);
    final Map<String, Character> part1Variables = solvePart1(input);
    final Map<String, Character> variables = new HashMap<>();
    variables.put("b", part1Variables.get("a"));

    final Queue<Instruction> tryLater = new ArrayDeque<>();

    for (final Instruction instruction : instructions) {
      try {
        switch (instruction.opCode) {
          case ASSIGNMENT -> {
            if (!"b".equals(instruction.output()))
              variables.put(instruction.output(), getValue(instruction.operand1(), variables));
          }
          case AND ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          & getValue(instruction.operand2(), variables)));
          case OR ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          | getValue(instruction.operand2(), variables)));
          case LSHIFT ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          << getValue(instruction.operand2(), variables)));
          case RSHIFT ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          >>> getValue(instruction.operand2(), variables)));
          case NOT ->
              variables.put(
                  instruction.output(), (char) (~getValue(instruction.operand1(), variables)));
        }
      } catch (VariableUseBeforeAssignment _) {
        tryLater.add(instruction);
      }
    }

    while (!tryLater.isEmpty()) {
      final Instruction instruction = tryLater.poll();
      try {
        switch (instruction.opCode) {
          case ASSIGNMENT ->
              variables.put(instruction.output(), getValue(instruction.operand1(), variables));
          case AND ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          & getValue(instruction.operand2(), variables)));
          case OR ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          | getValue(instruction.operand2(), variables)));
          case LSHIFT ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          << getValue(instruction.operand2(), variables)));
          case RSHIFT ->
              variables.put(
                  instruction.output(),
                  (char)
                      (getValue(instruction.operand1(), variables)
                          >>> getValue(instruction.operand2(), variables)));
          case NOT ->
              variables.put(
                  instruction.output(), (char) (~getValue(instruction.operand1(), variables)));
        }
      } catch (VariableUseBeforeAssignment _) {
        tryLater.add(instruction);
      }
    }
    return variables;
  }

  private static char getValue(final String operand, final Map<String, Character> variables) {
    try {
      return (char) Integer.parseInt(operand);
    } catch (final RuntimeException _) {
      if (variables.containsKey(operand)) {
        return variables.get(operand);
      }
      throw new VariableUseBeforeAssignment();
    }
  }

  private static List<Instruction> parseInput(final List<String> input) {
    return input.stream()
        .map(line -> {
          Matcher m = ASSIGNMENT_PATTERN.matcher(line);

          if (m.matches()) {
            return new Instruction(OpCode.ASSIGNMENT, m.group("operand1"), null, m.group("output"));
          }

          m = UNARY_OPERATOR_PATTERN.matcher(line);

          if (m.matches()) {
            return new Instruction(OpCode.NOT, m.group("operand1"), null, m.group("output"));
          }

          m = BIFUNCTION_PATTERN.matcher(line);

          if (m.matches()) {
            return new Instruction(
                OpCode.fromString(m.group("opcode")),
                m.group("operand1"),
                m.group("operand2"),
                m.group("output"));
          }

          throw new IllegalArgumentException("Invalid line: " + line);
        })
        .toList();
  }

  enum OpCode {
    ASSIGNMENT("ASSIGNMENT"),
    AND("AND"),
    OR("OR"),
    LSHIFT("LSHIFT"),
    RSHIFT("RSHIFT"),
    NOT("NOT");

    private final String name;

    OpCode(final String name) {
      this.name = name;
    }

    public static OpCode fromString(final String input) {
      return Arrays.stream(values())
          .filter(action -> action.name.equals(input))
          .findFirst()
          .orElseThrow(() -> new IllegalArgumentException("Unknown action: " + input));
    }
  }

  record Instruction(OpCode opCode, String operand1, String operand2, String output) {}

  static class VariableUseBeforeAssignment extends RuntimeException {}
}
