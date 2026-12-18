import math
from typing import Callable, TypeVar

EARTH_RADIUS_KM = 6371.0
T = TypeVar("T")


def validate_coordinates(latitude: float, longitude: float) -> None:
    """Validate latitude (-90 to 90) and longitude (-180 to 180)."""
    if not (-90.0 <= latitude <= 90.0):
        raise ValueError(f"Invalid latitude: {latitude}. Must be between -90 and 90.")
    if not (-180.0 <= longitude <= 180.0):
        raise ValueError(f"Invalid longitude: {longitude}. Must be between -180 and 180.")


def haversine_distance_km(
    lat1: float,
    lon1: float,
    lat2: float,
    lon2: float,
) -> float:
    """Calculate great-circle distance between two points in kilometers."""
    validate_coordinates(lat1, lon1)
    validate_coordinates(lat2, lon2)

    phi1 = math.radians(lat1)
    phi2 = math.radians(lat2)
    delta_phi = math.radians(lat2 - lat1)
    delta_lambda = math.radians(lon2 - lon1)

    a = (
        math.sin(delta_phi / 2.0) ** 2
        + math.cos(phi1) * math.cos(phi2) * (math.sin(delta_lambda / 2.0) ** 2)
    )
    # Clamp value to [0.0, 1.0] to guard against floating-point rounding issues
    a = min(1.0, max(0.0, a))

    c = 2.0 * math.atan2(math.sqrt(a), math.sqrt(1.0 - a))
    return round(EARTH_RADIUS_KM * c, 3)


def filter_nearby_items(
    items: list[T],
    user_lat: float,
    user_lon: float,
    radius_km: float,
    get_coords: Callable[[T], tuple[float, float]],
) -> list[tuple[T, float]]:
    """
    Filter items within `radius_km` of (user_lat, user_lon).
    Returns a list of `(item, distance_km)` sorted nearest-first.
    """
    validate_coordinates(user_lat, user_lon)
    if radius_km <= 0:
        raise ValueError("radius_km must be greater than 0.")

    nearby: list[tuple[T, float]] = []
    for item in items:
        item_lat, item_lon = get_coords(item)
        distance = haversine_distance_km(user_lat, user_lon, item_lat, item_lon)
        if distance <= radius_km:
            nearby.append((item, distance))

    nearby.sort(key=lambda pair: pair[1])
    return nearby