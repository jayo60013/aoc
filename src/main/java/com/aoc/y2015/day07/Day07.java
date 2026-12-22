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
    return evaluate(parseInput(input), Map.of());
  }

  @Override
  public Map<String, Character> solvePart2(final List<String> input) {
    final List<Instruction> instructions = parseInput(input);
    final Map<String, Character> part1 = evaluate(instructions, Map.of());

    return evaluate(instructions, Map.of("b", part1.get("a")));
  }

  private static Map<String, Character> evaluate(
      final List<Instruction> pending, final Map<String, Character> overrides) {
    final Queue<Instruction> instructions = new ArrayDeque<>(pending);
    final Map<String, Character> variables = new HashMap<>(overrides);

    while (!instructions.isEmpty()) {
      final Instruction instruction = instructions.poll();

      if (overrides.containsKey(instruction.output())) continue;

      try {
        variables.put(instruction.output(), executeInstruction(instruction, variables));
      } catch (VariableUseBeforeAssignment _) {
        instructions.add(instruction);
      }
    }
    return variables;
  }

  private static char executeInstruction(
      final Instruction instruction, final Map<String, Character> variables) {
    return switch (instruction.opCode()) {
      case ASSIGNMENT -> getValue(instruction.operand1(), variables);
      case AND ->
          (char)
              (getValue(instruction.operand1(), variables)
                  & getValue(instruction.operand2(), variables));
      case OR ->
          (char)
              (getValue(instruction.operand1(), variables)
                  | getValue(instruction.operand2(), variables));
      case LSHIFT ->
          (char)
              (getValue(instruction.operand1(), variables)
                  << getValue(instruction.operand2(), variables));
      case RSHIFT ->
          (char)
              (getValue(instruction.operand1(), variables)
                  >>> getValue(instruction.operand2(), variables));
      case NOT -> (char) (~getValue(instruction.operand1(), variables));
    };
  }

  private static char getValue(final String operand, final Map<String, Character> variables) {
    try {
      return (char) Integer.parseInt(operand);
    } catch (final NumberFormatException _) {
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
