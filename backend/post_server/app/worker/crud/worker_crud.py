from sqlalchemy.orm import Session

from app.core.geo import filter_nearby_items
from app.worker.models.worker_model import WorkerPost
from app.worker.schemas.schemas_worker import WorkerPostCreate, WorkerPostUpdate


def _apply_category_fields(post: WorkerPost, payload: WorkerPostCreate | WorkerPostUpdate) -> None:
    if payload.skilled_worker_details is not None:
        post.skill = payload.skilled_worker_details.skill

    if payload.machinery_rental_details is not None:
        post.machine_id = payload.machinery_rental_details.machine_id
        post.machine_name_snapshot = payload.machinery_rental_details.machine_name_snapshot
        post.operator_included = payload.machinery_rental_details.operator_included
        post.fuel_included = payload.machinery_rental_details.fuel_included

    if payload.agri_supplies_details is not None:
        post.item_name = payload.agri_supplies_details.item_name
        post.available_quantity = payload.agri_supplies_details.available_quantity
        post.quantity_unit_id = payload.agri_supplies_details.quantity_unit_id
        post.fulfillment_id = payload.agri_supplies_details.fulfillment_id


def create_worker_post(db: Session, worker_id: str, payload: WorkerPostCreate) -> WorkerPost:
    """Create a new worker post linked to worker_id."""
    post = WorkerPost(
        worker_id=worker_id,
        category=payload.category,
        title=payload.title,
        description=payload.description,
        original_price=payload.original_price,
        offer_price=payload.offer_price,
        rate_unit_id=payload.rate_unit_id,
        availability_id=payload.availability_id,
        location_text=payload.location_text,
        latitude=payload.latitude,
        longitude=payload.longitude,
        photo_media_id=payload.photo_media_id,
    )
    _apply_category_fields(post, payload)

    db.add(post)
    db.commit()
    db.refresh(post)
    return post


def get_worker_posts_meta(
    db: Session,
    lat: float,
    lon: float,
    radius_km: float = 10.0,
    category: str | None = None,
    worker_id: str | None = None,
) -> list[dict]:
    """Fetch lightweight metadata for nearby worker posts sorted by distance."""
    query = db.query(WorkerPost)

    if category:
        query = query.filter(WorkerPost.category == category)
    if worker_id:
        query = query.filter(WorkerPost.worker_id == worker_id)

    posts = query.all()
    nearby_pairs = filter_nearby_items(
        items=posts,
        user_lat=lat,
        user_lon=lon,
        radius_km=radius_km,
        get_coords=lambda p: (p.latitude, p.longitude),
    )

    return [
        {
            "post_id": post.post_id,
            "worker_id": post.worker_id,
            "category": post.category,
            "title": post.title,
            "original_price": post.original_price,
            "offer_price": post.offer_price,
            "rate_unit_id": post.rate_unit_id,
            "availability_id": post.availability_id,
            "location_text": post.location_text,
            "latitude": post.latitude,
            "longitude": post.longitude,
            "photo_media_id": post.photo_media_id,
            "distance_km": distance_km,
        }
        for post, distance_km in nearby_pairs
    ]


def get_worker_post_detail(
    db: Session,
    post_id: str,
    worker_id: str | None = None,
) -> WorkerPost | None:
    """Fetch full details of a single worker post."""
    query = db.query(WorkerPost).filter(WorkerPost.post_id == post_id)
    if worker_id:
        query = query.filter(WorkerPost.worker_id == worker_id)
    return query.first()


def update_worker_post(
    db: Session,
    post_id: str,
    worker_id: str,
    payload: WorkerPostUpdate,
) -> WorkerPost | None:
    """Edit an existing worker post owned by worker_id."""
    post = (
        db.query(WorkerPost)
        .filter(WorkerPost.post_id == post_id, WorkerPost.worker_id == worker_id)
        .first()
    )
    if post is None:
        return None

    update_data = payload.model_dump(
        exclude_unset=True,
        exclude={"skilled_worker_details", "machinery_rental_details", "agri_supplies_details"},
    )
    for field, value in update_data.items():
        setattr(post, field, value)

    _apply_category_fields(post, payload)

    db.commit()
    db.refresh(post)
    return post