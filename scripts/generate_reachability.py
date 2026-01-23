from pathlib import Path
from queue import Queue

checkRadius = 20

def distance(dx: int, dy: int) -> int:
    return dx ** 2 + dy ** 2

def direction(dx: int, dy: int) -> str:
    horizontal = {
        -1: "WEST",
        0: "",
        1: "EAST"
    }[dx]

    vertical = {
        -1: "SOUTH",
        0: "",
        1: "NORTH"
    }[dy]

    return f"Direction.{vertical}{horizontal}"

def is_in_quarter(dx: int, dy: int, quarter: str) -> bool:
    """Check if (dx, dy) is in the specified quarter-circle."""
    if quarter == "N":
        # Bounded by y = x and y = -x, y >= 0
        return dy >= 0 and abs(dx) <= dy
    elif quarter == "S":
        # Bounded by y = x and y = -x, y <= 0
        return dy <= 0 and abs(dx) <= -dy
    elif quarter == "E":
        # Bounded by y = x and y = -x, x >= 0
        return dx >= 0 and abs(dy) <= dx
    elif quarter == "W":
        # Bounded by y = x and y = -x, x <= 0
        return dx <= 0 and abs(dy) <= -dx
    elif quarter == "NE":
        # Bounded by x = 0 and y = 0, dx >= 0, dy >= 0
        return dx >= 0 and dy >= 0
    elif quarter == "SE":
        # Bounded by x = 0 and y = 0, dx >= 0, dy <= 0
        return dx >= 0 and dy <= 0
    elif quarter == "NW":
        # Bounded by x = 0 and y = 0, dx <= 0, dy >= 0
        return dx <= 0 and dy >= 0
    elif quarter == "SW":
        # Bounded by x = 0 and y = 0, dx <= 0, dy <= 0
        return dx <= 0 and dy <= 0
    else:
        raise ValueError(f"Invalid quarter: {quarter}")

def generate_quarter_reachability(quarter: str) -> str:
    directions = [(-1, 0), (1, 0), (0, -1), (0, 1), (-1, -1), (-1, 1), (1, -1), (1, 1)]
    offsets = {}

    # Start with points within radius 2 that are in the quarter
    queue = Queue()
    for dx, dy in directions:
        if is_in_quarter(dx, dy, quarter):
            queue.put((dx, dy, 0, direction(dx, dy)))

    # BFS to explore points in the quarter-circle
    while not queue.empty():
        (dx, dy, previous_id, direction_from_previous) = queue.get()

        if (dx, dy) in offsets:
            continue

        # Skip if not in quarter-circle
        if not is_in_quarter(dx, dy, quarter):
            continue

        id = len(offsets) + 1
        neighbors_before = []
        outer_ring = False

        for direction_dx, direction_dy in directions:
            new_dx, new_dy = dx + direction_dx, dy + direction_dy

            # Skip if new point is not in the quarter-circle
            if not is_in_quarter(new_dx, new_dy, quarter):
                continue

            new_distance = distance(new_dx, new_dy)

            if new_distance < distance(dx, dy):
                if new_dx != 0 or new_dy != 0:
                    neighbors_before.append(offsets[(new_dx, new_dy)]["id"])
            elif new_distance <= checkRadius:
                queue.put((new_dx, new_dy, id, direction(direction_dx, direction_dy)))
            else:
                outer_ring = True

        offsets[(dx, dy)] = {
            "id": id,
            "previous_id": previous_id,
            "direction_from_previous": direction_from_previous,
            "outer_ring": outer_ring,
            "neighbors_before": neighbors_before,
            "neighbors_after": [],
        }

    # Generate neighbors_after
    for dx, dy in offsets:
        neighbors_after = offsets[(dx, dy)]["neighbors_after"]

        for direction_dx, direction_dy in directions:
            new_dx, new_dy = dx + direction_dx, dy + direction_dy

            # Skip if new point is not in the quarter-circle
            if not is_in_quarter(new_dx, new_dy, quarter):
                continue

            new_distance = distance(new_dx, new_dy)

            if new_distance >= distance(dx, dy) and new_distance <= checkRadius:
                neighbors_after.append(offsets[(new_dx, new_dy)]["id"])

    # Sort by distance
    offsets_by_distance = list(sorted(
        offsets.keys(),
        key=lambda item: distance(item[0], item[1])
    ))

    # Generate Java code for this quarter
    content = ""

    # Initialize points within radius 2
    for dx, dy in offsets_by_distance:
        data = offsets[(dx, dy)]
        id = data["id"]

        if distance(dx, dy) > 2:
            continue

        content += f"""
        MapLocation location{id} = rc.adjacentLocation({data['direction_from_previous']});
        boolean canVisit{id} = (Vision.hasSeenLocation(location{id}) && Vision.isPassableWithDig(location{id})) || rc.canMove({direction(dx, dy)});
        boolean steppable{id} = (Vision.hasSeenLocation(location{id}) && Vision.isPassableWithDig(location{id}));
        """.rstrip() + "\n"

    # Initialize points beyond radius 2
    for dx, dy in offsets_by_distance:
        data = offsets[(dx, dy)]
        id = data["id"]

        if distance(dx, dy) <= 2:
            continue

        content += f"""
        MapLocation location{id} = location{data['previous_id']}.add({data['direction_from_previous']});
        boolean canVisit{id} = false;
        boolean steppable{id} = (Vision.hasSeenLocation(location{id}) && Vision.isPassableWithDig(location{id}));
        """.rstrip() + "\n"

    # Bellman-Ford updates
    hasDone = [False]*30

    for i, (side, ordered_offsets) in enumerate([
        ("before", offsets_by_distance),
        ("after", reversed(offsets_by_distance)),
        ("before", offsets_by_distance)
    ]):
        for dx, dy in ordered_offsets:
            data = offsets[(dx, dy)]
            id = data["id"]
            neighbors = data[f"neighbors_{side}"]

            if distance(dx, dy) <= 2:
                continue

            if len(neighbors) == 0:
                continue
            if hasDone[id]:

                content += f"canVisit{id} = canVisit{id} || (steppable{id} && ("
                content += " || ".join([f"canVisit{neighbor}" for neighbor in neighbors])
                content += "));\n"

            else:

                hasDone[id] = True
                content += f"canVisit{id} = (steppable{id} && ("
                content += " || ".join([f"canVisit{neighbor}" for neighbor in neighbors])
                content += "));\n"


    # Update reachability for all points
    all_ids = [data["id"] for data in offsets.values()]

    for id in all_ids:
        content += f"""
        if (steppable{id}) {{
            if (canVisit{id})
                Vision.isReachable[location{id}.x] |= 1L<<location{id}.y;
            else
                Vision.isReachable[location{id}.x] &= ~(1L<<location{id}.y);
        }}
        """

    return content

def main() -> None:
    quarters = ["N", "E", "S", "W", "NE", "SE", "NW", "SW"]

    # Generate switch cases for each quarter
    switch_cases = ""
    for quarter in quarters:
        switch_cases += f"""
        case {quarter.upper()}:
            checkReachability{quarter.upper()}();
            break;
        """

    # Generate individual methods for each quarter
    quarter_methods = ""
    for quarter in quarters:
        quarter_code = generate_quarter_reachability(quarter)
        quarter_methods += f"""
    private static void checkReachability{quarter.upper()}() throws GameActionException {{
{quarter_code}
    }}
    """

    # Combine everything into the final Java class
    content = f"""
package thank_you_camel_case;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.GameConstants;
import battlecode.common.MapLocation;

// Generated by scripts/generate_bellman_ford.py
public class Reachability extends Globals {{
    // Individual quarter-circle reachability methods
{quarter_methods}

    // Main method that dispatches to the appropriate quarter-circle method
    public static void checkReachability(String direction) throws GameActionException {{
        switch (direction) {{
{switch_cases}
            default:
                throw new IllegalArgumentException("Invalid direction: " + direction);
        }}
    }}
}}
    """.strip()

    output_file = Path(__file__).parent / f"Reachability.java"
    with output_file.open("w+", encoding="utf-8") as file:
        file.write(content.strip() + "\n")

if __name__ == "__main__":
    main()