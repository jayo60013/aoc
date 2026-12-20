package com.aoc.y2026.day06;

import com.aoc.Day;
import com.google.common.graph.Graph;
import com.google.common.graph.GraphBuilder;
import com.google.common.graph.ImmutableGraph;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

public class Day06 implements Day<Integer> {

  @Override
  public Integer solvePart1(final List<String> input) {
    final Graph<Integer> g = parseInput(input);
    final Map<Integer, Set<Integer>> children = new HashMap<>();
    g.nodes()
        .forEach(n -> {
          final Set<Integer> c = new HashSet<>();
          c.add(n);
          children.put(n, c);
        });

    while (true) {
      for (Map.Entry<Integer, Set<Integer>> entry : children.entrySet()) {
        final Set<Integer> moreChildren =
            entry.getValue().stream()
                .flatMap(n -> g.adjacentNodes(n).stream())
                .collect(Collectors.toSet());
        entry.getValue().addAll(moreChildren);
      }

      final int score = isThereAWinner(children);
      if (score > -1) {
        return score;
      }
    }
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    return -1;
  }

  public Point solvePart2(
      final List<String> input,
      final int targetId,
      final Point id1,
      final Point id2,
      final Point id3) {

    final Graph<Integer> g = parseInput(input);
    final Set<Integer> corners =
        g.nodes().stream().filter(n -> g.degree(n) == 2).collect(Collectors.toSet());
    final int A = corners.stream().findAny().orElseThrow();
    final int B = findClosestCorner(g, corners, A);
    final int dA = findDistanceBetweenTwoNotes(g, A, targetId);
    final int dB = findDistanceBetweenTwoNotes(g, B, targetId);

    final Point p1 = getRelativeCoord(g, A, B, 1);
    final Point p2 = getRelativeCoord(g, A, B, 2);
    final Point p3 = getRelativeCoord(g, A, B, 3);
    final Point t = new Point(dA, dB);

    final int w1 = getArea(t, p2, p3);
    final int w2 = getArea(p1, t, p3);
    final int w3 = getArea(p1, p2, t);

    final int x = (w1 * id1.x() + w2 * id2.x() + w3 * id3.x()) / (w1 + w2 + w3);
    final int y = (w1 * id1.y() + w2 * id2.y() + w3 * id3.y()) / (w1 + w2 + w3);
    return new Point(x, y);
  }

  private static int getArea(final Point a, final Point b, final Point c) {
    return (b.x() - a.x()) * (c.y() - a.y()) - (b.y() - a.y()) * (c.x() - a.x());
  }

  private static Point getRelativeCoord(
      final Graph<Integer> g, final int A, final int B, final int start) {
    Integer dA = null;
    Integer dB = null;
    final Set<Integer> visited = new HashSet<>();
    final Queue<Point> queue = new ArrayDeque<>();
    visited.add(start);
    queue.add(new Point(start, 0));

    while (!queue.isEmpty()) {
      final Point p = queue.remove();
      final int currentNode = p.x();
      final int distance = p.y();

      if (currentNode == A && dA == null) dA = distance;
      if (currentNode == B && dB == null) dB = distance;

      if (dA != null && dB != null) return new Point(dA, dB);

      g.adjacentNodes(currentNode).stream()
          .filter(visited::add)
          .map(n -> new Point(n, distance + 1))
          .forEach(queue::add);
    }

    throw new RuntimeException("schuks");
  }

  private static int findDistanceBetweenTwoNotes(
      final Graph<Integer> g, final int start, final int end) {
    final Set<Integer> visited = new HashSet<>();
    final Queue<Point> queue = new ArrayDeque<>();
    visited.add(start);
    queue.add(new Point(start, 0));

    while (!queue.isEmpty()) {
      final Point p = queue.remove();
      final int currentNode = p.x();
      final int distance = p.y();

      if (currentNode == end) return distance;

      g.adjacentNodes(currentNode).stream()
          .filter(visited::add)
          .map(n -> new Point(n, distance + 1))
          .forEach(queue::add);
    }

    throw new RuntimeException("damnit");
  }

  private static int findClosestCorner(
      final Graph<Integer> g, final Set<Integer> corners, final int start) {
    final Set<Integer> visited = new HashSet<>();
    final Queue<Integer> queue = new ArrayDeque<>();
    visited.add(start);
    queue.add(start);

    while (!queue.isEmpty()) {
      final int currentNode = queue.remove();

      if (currentNode != start && corners.contains(currentNode)) return currentNode;

      g.adjacentNodes(currentNode).stream().filter(visited::add).forEach(queue::add);
    }

    return -1;
  }

  private static int isThereAWinner(final Map<Integer, Set<Integer>> children) {
    Integer maxKey = null;
    int max = -1;
    int secondMax = -1;

    for (Map.Entry<Integer, Set<Integer>> entry : children.entrySet()) {
      int size = entry.getValue().size();

      if (size > max) {
        secondMax = max;
        max = size;
        maxKey = entry.getKey();
      } else if (size > secondMax) {
        secondMax = size;
      }
    }

    return max > secondMax ? maxKey : -1;
  }

  private static Graph<Integer> parseInput(final List<String> input) {
    final ImmutableGraph.Builder<Integer> gb = GraphBuilder.undirected().immutable();

    for (final String line : input) {
      final String[] parts = line.split("-");
      final Integer parent = Integer.parseInt(parts[0]);

      if (!parts[1].contains(",")) {
        gb.putEdge(parent, Integer.parseInt(parts[1]));
        continue;
      }

      Arrays.stream(parts[1].split(","))
          .mapToInt(Integer::parseInt)
          .boxed()
          .forEach(child -> gb.putEdge(parent, child));
    }

    return gb.build();
  }

  //  private static int connectionScore(final Graph<Integer> g, final Integer node) {
  //    System.out.printf("NODE: %s\n", node);
  //    final Set<Integer> visited = new HashSet<>();
  //    final Queue<Integer> queue = new ArrayDeque<>();
  //    int total = 0;
  //    queue.add(node);
  //
  //    while (!queue.isEmpty()) {
  //      final Integer current = queue.poll();
  //
  //      if (visited.contains(current)) continue;
  //
  //      total++;
  //      queue.addAll(g.adjacentNodes(current));
  //      visited.add(current);
  //      System.out.printf("queue: %s\n", queue);
  //      System.out.printf("visited: %s\n", visited);
  //    }
  //
  //    return total;
  //  }
}
