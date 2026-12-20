package com.aoc.y2026.day03;

import com.aoc.Day;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public class Day03 implements Day<Integer> {

  @Override
  public Integer solvePart1(final List<String> input) {
    final Trees trees = parseTrees(input);
    int numberOfSquares = 0;

    for (final Point tl : trees.trees()) {
      for (final Point tr : trees.trees()) {
        if (tr.y() != tl.y() || tr.x() <= tl.x()) {
          continue;
        }

        final int w = tr.x() - tl.x();

        final Point bl = new Point(tl.x(), tl.y() + w);
        final Point br = new Point(tr.x(), tr.y() + w);

        if (trees.trees().contains(bl) && trees.trees().contains(br)) {
          numberOfSquares++;
        }
      }
    }

    return numberOfSquares;
  }

  @Override
  public Integer solvePart2(final List<String> input) {
    final Trees trees = parseTrees(input);
    final Set<List<Point>> seenSquares = new HashSet<>();
    int numberOfSquares = 0;

    for (final Point tree1 : trees.trees()) {
      for (final Point tree2 : trees.trees()) {
        if (tree1 == tree2) continue;

        final int dx = tree2.x() - tree1.x();
        final int dy = tree2.y() - tree1.y();

        final Point tree3a = new Point(tree1.x() - dy, tree1.y() + dx);
        final Point tree4a = new Point(tree2.x() - dy, tree2.y() + dx);

        if (trees.trees().containsAll(List.of(tree3a, tree4a))) {
          final List<Point> square = Stream.of(tree1, tree2, tree3a, tree4a).sorted().toList();
          if (seenSquares.add(square)) {
            numberOfSquares++;
          }
        }

        final Point tree3b = new Point(tree1.x() + dy, tree1.y() - dx);
        final Point tree4b = new Point(tree2.x() + dy, tree2.y() - dx);

        if (trees.trees().containsAll(List.of(tree3b, tree4b))) {
          final List<Point> square = Stream.of(tree1, tree2, tree3b, tree4b).sorted().toList();
          if (seenSquares.add(square)) {
            numberOfSquares++;
          }
        }
      }
    }

    return numberOfSquares;
  }

  private static Trees parseTrees(final List<String> input) {
    final Set<Point> trees = new HashSet<>();
    final int height = input.size();
    final int width = input.getFirst().length();

    for (int y = 0; y < height; y++) {
      final String row = input.get(y);
      for (int x = 0; x < width; x++) {
        if (row.charAt(x) == '#') {
          final Point tree = new Point(x, y);
          trees.add(tree);
        }
      }
    }

    return new Trees(trees, width, height);
  }
}
