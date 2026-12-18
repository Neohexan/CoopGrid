from fastapi import APIRouter, Depends, Header, HTTPException, Query, status
from sqlalchemy.orm import Session

from app.core.database import get_worker_db
from app.worker.crud.worker_crud import (
    create_worker_post,
    get_worker_post_detail,
    get_worker_posts_meta,
    update_worker_post,
)
from app.worker.models.worker_model import WorkerPost
from app.worker.schemas.schemas_worker import (
    AgriSuppliesPostSchema,
    MachineryRentalPostSchema,
    SkilledWorkerPostSchema,
    WorkerCategory,
    WorkerPostActionResponse,
    WorkerPostCreate,
    WorkerPostNearbyResponse,
    WorkerPostResponse,
    WorkerPostUpdate,
)

# Worker routes yahin jama honge — gateway se aane wali requests ka adda
router = APIRouter(prefix="/workers", tags=["Worker Posts"])


def _require_worker_context(
    x_user_id: str | None = Header(
        default=None,
        alias="X-User-ID",
        description="User ID forwarded by Gateway",
    ),
    x_user_role: str | None = Header(
        default=None,
        alias="X-User-Role",
        description="User Role forwarded by Gateway",
    ),
) -> str:
    # Gateway token verify karke X-User-ID bhejta hai; bina ID ke andar aane ki ijazat nahi
    if not x_user_id or not x_user_id.strip():
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Missing or empty X-User-ID header",
        )

    # Agar role bheja gaya hai aur WORKER nahi hai toh rok do
    if x_user_role and x_user_role.strip().upper() not in {"WORKER", "ADMIN"}:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Only WORKER role is allowed to access worker post actions",
        )

    return x_user_id.strip()


def _to_worker_post_response(post: WorkerPost) -> WorkerPostResponse:
    # DB ke flat columns ko wapas client ke nested DTOs mein pack kar rahe hain
    skilled_details = (
        SkilledWorkerPostSchema(skill=post.skill)
        if post.skill is not None
        else None
    )

    machinery_details = (
        MachineryRentalPostSchema(
            machine_id=post.machine_id,
            machine_name_snapshot=post.machine_name_snapshot,
            operator_included=post.operator_included,
            fuel_included=post.fuel_included,
        )
        if post.machine_id is not None and post.machine_name_snapshot is not None
        else None
    )

    agri_details = (
        AgriSuppliesPostSchema(
            item_name=post.item_name,
            available_quantity=post.available_quantity,
            quantity_unit_id=post.quantity_unit_id,
            fulfillment_id=post.fulfillment_id,
        )
        if (
            post.item_name is not None
            and post.available_quantity is not None
            and post.quantity_unit_id is not None
            and post.fulfillment_id is not None
        )
        else None
    )

    return WorkerPostResponse(
        post_id=post.post_id,
        worker_id=post.worker_id,
        category=post.category,  # type: ignore[arg-type]
        title=post.title,
        description=post.description,
        original_price=post.original_price,
        offer_price=post.offer_price,
        rate_unit_id=post.rate_unit_id,
        availability_id=post.availability_id,
        location_text=post.location_text,
        latitude=post.latitude,
        longitude=post.longitude,
        photo_media_id=post.photo_media_id,
        skilled_worker_details=skilled_details,
        machinery_rental_details=machinery_details,
        agri_supplies_details=agri_details,
        created_at=post.created_at,
        updated_at=post.updated_at,
    )


@router.post(
    "/worker-posts",
    response_model=WorkerPostActionResponse,
    status_code=status.HTTP_201_CREATED,
)
def create_post(
    payload: WorkerPostCreate,
    worker_id: str = Depends(_require_worker_context),
    db: Session = Depends(get_worker_db),
):
    # Naya post banao aur poora maal wapas bhejne ke bajay sirf status + post_id do
    try:
        post = create_worker_post(db=db, worker_id=worker_id, payload=payload)
    except ValueError as exc:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail=str(exc))

    return WorkerPostActionResponse(
        status="success",
        message="Worker post created successfully",
        post_id=post.post_id,
    )


@router.get("/meta", response_model=list[WorkerPostNearbyResponse])
def list_posts_meta(
    lat: float = Query(..., ge=-90.0, le=90.0),
    lon: float = Query(..., ge=-180.0, le=180.0),
    radius_km: float = Query(default=10.0, gt=0.0),
    category: WorkerCategory | None = Query(default=None),
    only_mine: bool = Query(default=False),
    x_user_id: str | None = Header(
        default=None,
        alias="X-User-ID",
        description="User ID forwarded by Gateway",
    ),
    db: Session = Depends(get_worker_db),
):
    # Aas-paas ke posts ka halka-phulka meta data — feed scroll aur map pin ke liye best
    filter_worker_id = x_user_id.strip() if (only_mine and x_user_id) else None
    try:
        items = get_worker_posts_meta(
            db=db,
            lat=lat,
            lon=lon,
            radius_km=radius_km,
            category=category,
            worker_id=filter_worker_id,
        )
    except ValueError as exc:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail=str(exc))

    return items


@router.get("/{post_id}", response_model=WorkerPostResponse)
def get_post_detail(
    post_id: str,
    worker_id: str = Depends(_require_worker_context),
    db: Session = Depends(get_worker_db),
):
    # User jab card kholega tab poori kundli (full details) yahin se milegi
    post = get_worker_post_detail(db=db, post_id=post_id, worker_id=worker_id)
    if post is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Worker post not found",
        )
    return _to_worker_post_response(post)


@router.patch("/{post_id}", response_model=WorkerPostActionResponse)
def edit_post(
    post_id: str,
    payload: WorkerPostUpdate,
    worker_id: str = Depends(_require_worker_context),
    db: Session = Depends(get_worker_db),
):
    # Apna post hi edit hoga — kisi aur ke post par haath saaf nahi karne denge!
    try:
        post = update_worker_post(
            db=db,
            post_id=post_id,
            worker_id=worker_id,
            payload=payload,
        )
    except ValueError as exc:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail=str(exc))

    if post is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Worker post not found or not owned by this worker",
        )

    return WorkerPostActionResponse(
        status="success",
        message="Worker post updated successfully",
        post_id=post.post_id,
    )