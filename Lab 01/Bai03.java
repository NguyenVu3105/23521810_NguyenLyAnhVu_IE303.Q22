import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Bai03 {
    static class Point {
        double x;
        double y;

        Point(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    private static double cross(Point a, Point b, Point c) {
        return (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
    }

    private static List<Point> convexHull(List<Point> points) {
        int n = points.size();
        if (n <= 1) return new ArrayList<>(points);

        List<Point> sorted = new ArrayList<>(points);
        sorted.sort(Comparator
                .comparingDouble((Point p) -> p.x)
                .thenComparingDouble(p -> p.y));

        List<Point> lower = new ArrayList<>();
        for (Point p : sorted) {
            while (lower.size() >= 2 && cross(lower.get(lower.size() - 2), lower.get(lower.size() - 1), p) <= 0) {
                lower.remove(lower.size() - 1);
            }
            lower.add(p);
        }

        List<Point> upper = new ArrayList<>();
        for (int i = sorted.size() - 1; i >= 0; i--) {
            Point p = sorted.get(i);
            while (upper.size() >= 2 && cross(upper.get(upper.size() - 2), upper.get(upper.size() - 1), p) <= 0) {
                upper.remove(upper.size() - 1);
            }
            upper.add(p);
        }

        lower.remove(lower.size() - 1);
        upper.remove(upper.size() - 1);
        lower.addAll(upper);
        return lower;
    }

    private static String formatNumber(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    private static List<Point> reorderLikeSample(List<Point> hull) {
        if (hull.size() <= 1) return hull;

        List<Point> clockwise = new ArrayList<>(hull);
        Collections.reverse(clockwise);

        int start = 0;
        for (int i = 1; i < clockwise.size(); i++) {
            Point best = clockwise.get(start);
            Point current = clockwise.get(i);
            if (current.x < best.x || (current.x == best.x && current.y > best.y)) {
                start = i;
            }
        }

        List<Point> ordered = new ArrayList<>();
        for (int i = 0; i < clockwise.size(); i++) {
            ordered.add(clockwise.get((start + i) % clockwise.size()));
        }
        return ordered;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Nhập số lượng trạm: ");
        int n = sc.nextInt();

        List<Point> stations = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            System.out.print("Nhập tọa độ trạm " + (i + 1) + ": ");
            double x = sc.nextDouble();
            double y = sc.nextDouble();
            stations.add(new Point(x, y));
        }

        if (stations.isEmpty()) {
            sc.close();
            return;
        }

        List<Point> hull = convexHull(stations);
        List<Point> result = reorderLikeSample(hull);

        for (Point p : result) {
            System.out.println(formatNumber(p.x) + " " + formatNumber(p.y));
        }

        sc.close();
    }
}
