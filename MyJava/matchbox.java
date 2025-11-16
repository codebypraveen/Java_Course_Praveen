import java.util.*;
import java.lang.Math;

public class PolygonVolume {

    static double computeSignedArea(List<double[]> points) {
        double total = 0;
        int count = points.size();
        for (int i = 0; i < count; i++) {
            double[] p1 = points.get(i);
            double[] p2 = points.get((i + 1) % count);
            total += p1[0] * p2[1] - p1[1] * p2[0];
        }
        return total / 2.0;
    }

    static double distanceBetween(double[] a, double[] b) {
        return Math.hypot(b[0] - a[0], b[1] - a[1]);
    }

    static double[] findLineIntersection(double[] p1, double[] p2, double[] p3, double[] p4) {
        double x1 = p1[0], y1 = p1[1];
        double x2 = p2[0], y2 = p2[1];
        double x3 = p3[0], y3 = p3[1];
        double x4 = p4[0], y4 = p4[1];

        double denom = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);
        if (Math.abs(denom) < 1e-9)
            return null;

        double px = ((x1 * y2 - y1 * x2) * (x3 - x4)
                   - (x1 - x2) * (x3 * y4 - y3 * x4)) / denom;
        double py = ((x1 * y2 - y1 * x2) * (y3 - y4)
                   - (y1 - y2) * (x3 * y4 - y3 * x4)) / denom;

        return new double[]{px, py};
    }

    static List<double[]> offsetPolygon(List<double[]> original, double offsetValue, int directionSign) {
        int totalEdges = original.size();
        List<double[][]> shiftedEdges = new ArrayList<>();

        for (int i = 0; i < totalEdges; i++) {
            double[] p1 = original.get(i);
            double[] p2 = original.get((i + 1) % totalEdges);
            double dx = p2[0] - p1[0];
            double dy = p2[1] - p1[1];
            double length = Math.hypot(dx, dy);

            if (length == 0) return new ArrayList<>();

            double nx = -dy / length;
            double ny = dx / length;
            if (directionSign < 0) {
                nx = -nx;
                ny = -ny;
            }

            double[] newP1 = {p1[0] + nx * offsetValue, p1[1] + ny * offsetValue};
            double[] newP2 = {p2[0] + nx * offsetValue, p2[1] + ny * offsetValue};
            shiftedEdges.add(new double[][]{newP1, newP2});
        }

        List<double[]> newPoly = new ArrayList<>();
        for (int i = 0; i < totalEdges; i++) {
            double[][] line1 = shiftedEdges.get(i);
            double[][] line2 = shiftedEdges.get((i + 1) % totalEdges);
            double[] intersect = findLineIntersection(line1[0], line1[1], line2[0], line2[1]);
            if (intersect == null)
                return new ArrayList<>();
            newPoly.add(intersect);
        }

        return newPoly;
    }

    static double polygonArea(List<double[]> coords) {
        if (coords.size() < 3)
            return 0;

        double total = 0;
        int n = coords.size();
        for (int i = 0; i < n; i++) {
            double[] p1 = coords.get(i);
            double[] p2 = coords.get((i + 1) % n);
            total += p1[0] * p2[1] - p1[1] * p2[0];
        }
        return Math.abs(total) / 2.0;
    }

    static double computeMaxVolume(int numPoints, List<double[]> vertices) {
        if (numPoints < 3)
            return 0;

        double signed = computeSignedArea(vertices);
        int signDir = (signed > 0) ? 1 : -1;
        double smallestHalf = Double.POSITIVE_INFINITY;

        for (int i = 0; i < numPoints; i++) {
            double[] p1 = vertices.get(i);
            double[] p2 = vertices.get((i + 1) % numPoints);
            double edgeLength = distanceBetween(p1, p2);
            double candidate = (edgeLength - 0.1) / 2.0;
            if (candidate < smallestHalf)
                smallestHalf = candidate;
        }

        if (smallestHalf < 0.1 - 1e-12)
            return 0;

        int maxLayer = (int) Math.floor(smallestHalf / 0.1 + 1e-9);
        double bestVolume = 0;

        for (int layer = 1; layer <= maxLayer; layer++) {
            double height = Math.round(layer * 0.1 * 1e10) / 1e10;
            List<double[]> newPolygon = offsetPolygon(vertices, height, signDir);
            if (newPolygon.size() < 3)
                continue;
            double baseArea = polygonArea(newPolygon);
            double volume = baseArea * height;
            if (volume > bestVolume)
                bestVolume = volume;
        }

        return bestVolume;
    }

    static double processPolygon(int n, List<double[]> poly) {
        return computeMaxVolume(n, poly);
    }

    static double runFromTuple(int n, List<double[]> coords) {
        return processPolygon(n, coords);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = Integer.parseInt(sc.nextLine().trim());
        List<double[]> coords = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String[] parts = sc.nextLine().trim().split(" ");
            coords.add(new double[]{
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1])
            });
        }
        double result = runFromTuple(n, coords);
        System.out.printf("%.2f", result);
        sc.close();
    }
}
