from datetime import datetime, timezone
from uuid import uuid4

from sqlalchemy import Boolean, DateTime, Float, Index, Integer, String, Text
from sqlalchemy.orm import Mapped, mapped_column

from app.core.database import EmployerBase


class EmployerJob(EmployerBase):
    __tablename__ = "employer_jobs"

    # Primary anchor & ownership
    job_id: Mapped[str] = mapped_column(
        String(64),
        primary_key=True,
        default=lambda: str(uuid4()),
    )
    employer_id: Mapped[str] = mapped_column(String(120), nullable=False, index=True)

    # Common fields (JobPostDto)
    category: Mapped[str] = mapped_column(String(40), nullable=False, index=True)
    job_title: Mapped[str] = mapped_column(String(200), nullable=False)
    description: Mapped[str] = mapped_column(Text, nullable=False)
    workers_count: Mapped[int] = mapped_column(Integer, nullable=False, default=1)
    location_text: Mapped[str] = mapped_column(String(255), nullable=False)
    start_date_text: Mapped[str] = mapped_column(String(60), nullable=False, default="Today")
    duration_text: Mapped[str] = mapped_column(String(60), nullable=False, default="1 Day")
    photo_media_id: Mapped[str | None] = mapped_column(String(120), nullable=True)

    # Geo coordinates for nearby job search
    latitude: Mapped[float] = mapped_column(Float, nullable=False)
    longitude: Mapped[float] = mapped_column(Float, nullable=False)

    # HouseholdJobDto (when category == "HOUSEHOLD")
    hh_wage_amount: Mapped[str | None] = mapped_column(String(40), nullable=True)
    hh_wage_unit: Mapped[str | None] = mapped_column(String(50), nullable=True)
    hh_work_type: Mapped[str | None] = mapped_column(String(100), nullable=True)
    hh_time_slot: Mapped[str | None] = mapped_column(String(80), nullable=True)
    hh_tools_provided_at_home: Mapped[bool | None] = mapped_column(Boolean, nullable=True)
    hh_gender_preference: Mapped[str | None] = mapped_column(String(40), nullable=True)

    # FarmerJobDto (when category == "FARMER")
    fm_wage_amount: Mapped[str | None] = mapped_column(String(40), nullable=True)
    fm_wage_unit: Mapped[str | None] = mapped_column(String(50), nullable=True)
    fm_farm_work_type: Mapped[str | None] = mapped_column(String(100), nullable=True)
    fm_crop_or_land_info: Mapped[str | None] = mapped_column(String(200), nullable=True)
    fm_tools_arrangement: Mapped[str | None] = mapped_column(String(100), nullable=True)
    fm_food_provided: Mapped[bool | None] = mapped_column(Boolean, nullable=True)

    # CompanyJobDto (when category == "COMPANY")
    co_wage_amount: Mapped[str | None] = mapped_column(String(40), nullable=True)
    co_wage_unit: Mapped[str | None] = mapped_column(String(50), nullable=True)
    co_role_type: Mapped[str | None] = mapped_column(String(100), nullable=True)
    co_experience_level: Mapped[str | None] = mapped_column(String(80), nullable=True)
    co_shift_timing: Mapped[str | None] = mapped_column(String(80), nullable=True)
    co_custom_shift_note: Mapped[str | None] = mapped_column(String(255), nullable=True)

    # WholesalerJobDto (when category == "WHOLESALER")
    ws_wage_amount: Mapped[str | None] = mapped_column(String(40), nullable=True)
    ws_wage_unit: Mapped[str | None] = mapped_column(String(50), nullable=True)
    ws_trade_work_type: Mapped[str | None] = mapped_column(String(100), nullable=True)
    ws_goods_type: Mapped[str | None] = mapped_column(String(120), nullable=True)
    ws_heavy_lifting_required: Mapped[bool | None] = mapped_column(Boolean, nullable=True)

    # Timestamps
    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        default=lambda: datetime.now(timezone.utc),
        nullable=False,
    )
    updated_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        default=lambda: datetime.now(timezone.utc),
        onupdate=lambda: datetime.now(timezone.utc),
        nullable=False,
    )

    __table_args__ = (
        Index("ix_employer_jobs_employer_job", "employer_id", "job_id"),
        Index("ix_employer_jobs_lat_lon", "latitude", "longitude"),
    )