from fastapi import APIRouter, Depends, Header, HTTPException, Query, status
from sqlalchemy.orm import Session

from app.core.database import get_employer_db
from app.employer.crud.employer_crud import (
    create_employer_job,
    get_employer_job_detail,
    get_employer_jobs_meta,
    update_employer_job,
)
from app.employer.models.employer_model import EmployerJob
from app.employer.schemas.employer_schemas import (
    CompanyJobSchema,
    EmployerCategory,
    EmployerJobCreate,
    EmployerJobDetailResponse,
    EmployerJobMetaResponse,
    EmployerJobUpdate,
    FarmerJobSchema,
    HouseholdJobSchema,
    JobPostActionResponse,
    WholesalerJobSchema,
)

# Employer routes ka adda — gateway se verified headers aate hain, seedha kaam shuru!
router = APIRouter(prefix="/employer", tags=["Employer Jobs"])


def _require_employer_context(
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
    # Bina X-User-ID ke andar entry nahi — gateway ne token verify kiya hai ya nahi?
    if not x_user_id or not x_user_id.strip():
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Missing or empty X-User-ID header",
        )

    # Role diya gaya ho toh EMPLOYER/ADMIN ke alawa baaki sab ko side hatao
    if x_user_role and x_user_role.strip().upper() not in {"EMPLOYER", "ADMIN"}:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Only EMPLOYER role is allowed to manage employer job posts",
        )

    return x_user_id.strip()


def _to_employer_job_detail_response(job: EmployerJob) -> EmployerJobDetailResponse:
    # DB ke flat columns ko wapas Kotlin/client ke category DTOs mein pack kar rahe hain
    household = (
        HouseholdJobSchema(
            wage_amount=job.hh_wage_amount or "",
            selected_wage_unit=job.hh_wage_unit or "",
            work_type=job.hh_work_type or "",
            time_slot=job.hh_time_slot or "",
            tools_provided_at_home=job.hh_tools_provided_at_home,
            gender_preference=job.hh_gender_preference,
        )
        if job.category == "HOUSEHOLD"
        else None
    )

    farmer = (
        FarmerJobSchema(
            wage_amount=job.fm_wage_amount or "",
            selected_wage_unit=job.fm_wage_unit or "",
            farm_work_type=job.fm_farm_work_type or "",
            crop_or_land_info=job.fm_crop_or_land_info or "",
            tools_arrangement=job.fm_tools_arrangement or "",
            food_provided=job.fm_food_provided,
        )
        if job.category == "FARMER"
        else None
    )

    company = (
        CompanyJobSchema(
            wage_amount=job.co_wage_amount or "",
            selected_wage_unit=job.co_wage_unit or "",
            role_type=job.co_role_type or "",
            experience_level=job.co_experience_level or "",
            shift_timing=job.co_shift_timing or "",
            custom_shift_note=job.co_custom_shift_note or "",
        )
        if job.category == "COMPANY"
        else None
    )

    wholesaler = (
        WholesalerJobSchema(
            wage_amount=job.ws_wage_amount or "",
            selected_wage_unit=job.ws_wage_unit or "",
            trade_work_type=job.ws_trade_work_type or "",
            goods_type=job.ws_goods_type or "",
            heavy_lifting_required=job.ws_heavy_lifting_required,
        )
        if job.category == "WHOLESALER"
        else None
    )

    return EmployerJobDetailResponse(
        job_id=job.job_id,
        employer_id=job.employer_id,
        category=job.category,  # type: ignore[arg-type]
        job_title=job.job_title,
        description=job.description,
        workers_count=job.workers_count,
        location_text=job.location_text,
        start_date_text=job.start_date_text,
        duration_text=job.duration_text,
        photo_media_id=job.photo_media_id,
        latitude=job.latitude,
        longitude=job.longitude,
        household=household,
        farmer=farmer,
        company=company,
        wholesaler=wholesaler,
        created_at=job.created_at,
        updated_at=job.updated_at,
    )


@router.post(
    "/emp-jobs",
    response_model=JobPostActionResponse,
    status_code=status.HTTP_201_CREATED,
)
def create_job(
    payload: EmployerJobCreate,
    employer_id: str = Depends(_require_employer_context),
    db: Session = Depends(get_employer_db),
):
    # Naya job post chhap do — response mein sirf JobPostResponseDto style halka ack
    try:
        job = create_employer_job(db=db, employer_id=employer_id, payload=payload)
    except ValueError as exc:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail=str(exc))

    return JobPostActionResponse(
        success=True,
        message="Employer job post created successfully",
        job_id=job.job_id,
    )


@router.get("/meta", response_model=list[EmployerJobMetaResponse])
def list_jobs_meta(
    lat: float = Query(..., ge=-90.0, le=90.0),
    lon: float = Query(..., ge=-180.0, le=180.0),
    radius_km: float = Query(default=10.0, gt=0.0),
    category: EmployerCategory | None = Query(default=None),
    only_mine: bool = Query(default=False),
    x_user_id: str | None = Header(
        default=None,
        alias="X-User-ID",
        description="User ID forwarded by Gateway",
    ),
    db: Session = Depends(get_employer_db),
):
    # Feed aur map ke liye light-weight metadata — poora description baad mein khulega
    filter_employer_id = x_user_id.strip() if (only_mine and x_user_id) else None
    try:
        items = get_employer_jobs_meta(
            db=db,
            lat=lat,
            lon=lon,
            radius_km=radius_km,
            category=category,
            employer_id=filter_employer_id,
        )
    except ValueError as exc:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail=str(exc))

    return items


@router.get("/{job_id}", response_model=EmployerJobDetailResponse)
def get_job_detail(
    job_id: str,
    x_user_id: str | None = Header(
        default=None,
        alias="X-User-ID",
        description="User ID forwarded by Gateway",
    ),
    db: Session = Depends(get_employer_db),
):
    # Job detail sabhi authenticated users (workers bhi) dekh sakein, isliye role lock nahi lagaya
    if not x_user_id or not x_user_id.strip():
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Missing or empty X-User-ID header",
        )

    job = get_employer_job_detail(db=db, job_id=job_id)
    if job is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Employer job post not found",
        )
    return _to_employer_job_detail_response(job)


@router.patch("/{job_id}", response_model=JobPostActionResponse)
def edit_job(
    job_id: str,
    payload: EmployerJobUpdate,
    employer_id: str = Depends(_require_employer_context),
    db: Session = Depends(get_employer_db),
):
    # Sirf apni job edit hogi — doosre employer ki listing mein ghusna mana hai!
    try:
        job = update_employer_job(
            db=db,
            job_id=job_id,
            employer_id=employer_id,
            payload=payload,
        )
    except ValueError as exc:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail=str(exc))

    if job is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Employer job post not found or not owned by this employer",
        )

    return JobPostActionResponse(
        success=True,
        message="Employer job post updated successfully",
        job_id=job.job_id,
    )