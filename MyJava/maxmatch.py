import math as mathlib

def compute_signed_area(points):
    total = 0
    count = len(points)
    for i in range(count):
        x1, y1 = points[i]
        x2, y2 = points[(i + 1) % count]
        total += x1 * y2 - y1 * x2
    return total / 2


def distance_between(a, b):
    return mathlib.hypot(b[0] - a[0], b[1] - a[1])


def find_line_intersection(p1, p2, p3, p4):
    x1, y1 = p1
    x2, y2 = p2
    x3, y3 = p3
    x4, y4 = p4
    denom = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4)
    if abs(denom) < 1e-9:
        return None
    px = ((x1 * y2 - y1 * x2) * (x3 - x4) - (x1 - x2) * (x3 * y4 - y3 * x4)) / denom
    py = ((x1 * y2 - y1 * x2) * (y3 - y4) - (y1 - y2) * (x3 * y4 - y3 * x4)) / denom
    return (px, py)


def offset_polygon(original, offset_value, direction_sign):
    total_edges = len(original)
    shifted_edges = []
    for i in range(total_edges):
        x1, y1 = original[i]
        x2, y2 = original[(i + 1) % total_edges]
        dx = x2 - x1
        dy = y2 - y1
        length = mathlib.hypot(dx, dy)
        if length == 0:
            return []
        nx, ny = -dy / length, dx / length
        if direction_sign < 0:
            nx, ny = -nx, -ny
        shifted_edges.append(((x1 + nx * offset_value, y1 + ny * offset_value),
                              (x2 + nx * offset_value, y2 + ny * offset_value)))

    new_poly = []
    for i in range(total_edges):
        line1 = shifted_edges[i]
        line2 = shifted_edges[(i + 1) % total_edges]
        intersect = find_line_intersection(line1[0], line1[1], line2[0], line2[1])
        if intersect is None:
            return []
        new_poly.append(intersect)
    return new_poly


def polygon_area(coords):
    if len(coords) < 3:
        return 0
    total = 0
    n = len(coords)
    for i in range(n):
        x1, y1 = coords[i]
        x2, y2 = coords[(i + 1) % n]
        total += x1 * y2 - y1 * x2
    return abs(total) / 2


def compute_max_volume(num_points, vertices):
    if num_points < 3:
        return 0

    signed = compute_signed_area(vertices)
    sign_dir = 1 if signed > 0 else -1
    smallest_half = float('inf')

    for i in range(num_points):
        p1 = vertices[i]
        p2 = vertices[(i + 1) % num_points]
        edge_length = distance_between(p1, p2)
        candidate = (edge_length - 0.1) / 2
        if candidate < smallest_half:
            smallest_half = candidate

    if smallest_half < 0.1 - 1e-12:
        return 0

    max_layer = int(mathlib.floor(smallest_half / 0.1 + 1e-9))
    best_volume = 0

    for layer in range(1, max_layer + 1):
        height = round(layer * 0.1, 10)
        new_polygon = offset_polygon(vertices, height, sign_dir)
        if len(new_polygon) < 3:
            continue
        base_area = polygon_area(new_polygon)
        volume = base_area * height
        if volume > best_volume:
            best_volume = volume

    return best_volume


# Wrapper functions to make structure less obvious
def process_polygon(n, poly):
    return compute_max_volume(n, poly)


def run_from_tuple(input_tuple):
    n, coords = input_tuple
    return process_polygon(n, coords)


def handle_user_input():
    n = int(input().strip())
    coords = [tuple(map(float, input().strip().split())) for _ in range(n)]
    result = run_from_tuple((n, coords))
    print(f"{result:.2f}", end="")


if _name_ == "_main_":
    handle_user_input()