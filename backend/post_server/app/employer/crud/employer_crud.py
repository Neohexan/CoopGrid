from sqlalchemy.orm import Session

from app.core.geo import filter_nearby_items
from app.employer.models.employer_model import EmployerJob
from app.employer.schemas.employer_schemas import EmployerJobCreate, EmployerJobUpdate


def _apply_category_fields(
    job: EmployerJob,
    payload: EmployerJobCreate | EmployerJobUpdate,
) -> None:
    if payload.household is not None:
        job.hh_wage_amount = payload.household.wage_amount
        job.hh_wage_unit = payload.household.selected_wage_unit
        job.hh_work_type = payload.household.work_type
        job.hh_time_slot = payload.household.time_slot
        job.hh_tools_provided_at_home = payload.household.tools_provided_at_home
        job.hh_gender_preference = payload.household.gender_preference

    if payload.farmer is not None:
        job.fm_wage_amount = payload.farmer.wage_amount
        job.fm_wage_unit = payload.farmer.selected_wage_unit
        job.fm_farm_work_type = payload.farmer.farm_work_type
        job.fm_crop_or_land_info = payload.farmer.crop_or_land_info
        job.fm_tools_arrangement = payload.farmer.tools_arrangement
        job.fm_food_provided = payload.farmer.food_provided

    if payload.company is not None:
        job.co_wage_amount = payload.company.wage_amount
        job.co_wage_unit = payload.company.selected_wage_unit
        job.co_role_type = payload.company.role_type
        job.co_experience_level = payload.company.experience_level
        job.co_shift_timing = payload.company.shift_timing
        job.co_custom_shift_note = payload.company.custom_shift_note

    if payload.wholesaler is not None:
        job.ws_wage_amount = payload.wholesaler.wage_amount
        job.ws_wage_unit = payload.wholesaler.selected_wage_unit
        job.ws_trade_work_type = payload.wholesaler.trade_work_type
        job.ws_goods_type = payload.wholesaler.goods_type
        job.ws_heavy_lifting_required = payload.wholesaler.heavy_lifting_required


def create_employer_job(
    db: Session,
    employer_id: str,
    payload: EmployerJobCreate,
) -> EmployerJob:
    """Create a new employer job post owned by employer_id."""
    job = EmployerJob(
        employer_id=employer_id,
        category=payload.category,
        job_title=payload.job_title,
        description=payload.description,
        workers_count=payload.workers_count,
        location_text=payload.location_text,
        start_date_text=payload.start_date_text,
        duration_text=payload.duration_text,
        photo_media_id=payload.photo_media_id,
        latitude=payload.latitude,
        longitude=payload.longitude,
    )
    _apply_category_fields(job, payload)

    db.add(job)
    db.commit()
    db.refresh(job)
    return job


def get_employer_jobs_meta(
    db: Session,
    lat: float,
    lon: float,
    radius_km: float = 10.0,
    category: str | None = None,
    employer_id: str | None = None,
) -> list[dict]:
    """Fetch lightweight metadata for nearby employer jobs sorted nearest-first."""
    query = db.query(EmployerJob)

    if category:
        query = query.filter(EmployerJob.category == category)
    if employer_id:
        query = query.filter(EmployerJob.employer_id == employer_id)

    jobs = query.all()
    nearby_pairs = filter_nearby_items(
        items=jobs,
        user_lat=lat,
        user_lon=lon,
        radius_km=radius_km,
        get_coords=lambda j: (j.latitude, j.longitude),
    )

    return [
        {
            "job_id": job.job_id,
            "employer_id": job.employer_id,
            "category": job.category,
            "job_title": job.job_title,
            "workers_count": job.workers_count,
            "location_text": job.location_text,
            "start_date_text": job.start_date_text,
            "duration_text": job.duration_text,
            "photo_media_id": job.photo_media_id,
            "latitude": job.latitude,
            "longitude": job.longitude,
            "distance_km": distance_km,
        }
        for job, distance_km in nearby_pairs
    ]


def get_employer_job_detail(
    db: Session,
    job_id: str,
    employer_id: str | None = None,
) -> EmployerJob | None:
    """Fetch full details of a single employer job post."""
    query = db.query(EmployerJob).filter(EmployerJob.job_id == job_id)
    if employer_id:
        query = query.filter(EmployerJob.employer_id == employer_id)
    return query.first()


def update_employer_job(
    db: Session,
    job_id: str,
    employer_id: str,
    payload: EmployerJobUpdate,
) -> EmployerJob | None:
    """Update an existing employer job post owned by employer_id."""
    job = (
        db.query(EmployerJob)
        .filter(EmployerJob.job_id == job_id, EmployerJob.employer_id == employer_id)
        .first()
    )
    if job is None:
        return None

    update_data = payload.model_dump(
        exclude_unset=True,
        exclude={"household", "farmer", "company", "wholesaler"},
    )
    for field, value in update_data.items():
        setattr(job, field, value)

    _apply_category_fields(job, payload)

    db.commit()
    db.refresh(job)
    return job