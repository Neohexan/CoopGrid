from datetime import datetime
from typing import Literal

from pydantic import BaseModel, ConfigDict, Field, model_validator

EmployerCategory = Literal["HOUSEHOLD", "FARMER", "COMPANY", "WHOLESALER"]


class HouseholdJobSchema(BaseModel):
    wage_amount: str = Field(default="", max_length=40)
    selected_wage_unit: str = Field(default="", max_length=50)
    work_type: str = Field(default="", max_length=100)
    time_slot: str = Field(default="", max_length=80)
    tools_provided_at_home: bool | None = None
    gender_preference: str | None = Field(default=None, max_length=40)


class FarmerJobSchema(BaseModel):
    wage_amount: str = Field(default="", max_length=40)
    selected_wage_unit: str = Field(default="", max_length=50)
    farm_work_type: str = Field(default="", max_length=100)
    crop_or_land_info: str = Field(default="", max_length=200)
    tools_arrangement: str = Field(default="", max_length=100)
    food_provided: bool | None = None


class CompanyJobSchema(BaseModel):
    wage_amount: str = Field(default="", max_length=40)
    selected_wage_unit: str = Field(default="", max_length=50)
    role_type: str = Field(default="", max_length=100)
    experience_level: str = Field(default="", max_length=80)
    shift_timing: str = Field(default="", max_length=80)
    custom_shift_note: str = Field(default="", max_length=255)


class WholesalerJobSchema(BaseModel):
    wage_amount: str = Field(default="", max_length=40)
    selected_wage_unit: str = Field(default="", max_length=50)
    trade_work_type: str = Field(default="", max_length=100)
    goods_type: str = Field(default="", max_length=120)
    heavy_lifting_required: bool | None = None


class EmployerJobCreate(BaseModel):
    """Matches Kotlin JobPostDto (+ geo coordinates for nearby search)."""

    category: EmployerCategory
    job_title: str = Field(..., min_length=1, max_length=200)
    description: str = Field(..., min_length=1)
    workers_count: int = Field(default=1, ge=1)
    location_text: str = Field(..., min_length=1, max_length=255)
    start_date_text: str = Field(default="Today", max_length=60)
    duration_text: str = Field(default="1 Day", max_length=60)
    photo_media_id: str | None = Field(default=None, max_length=120)

    # Geo coordinates (gateway/client se nearby filtering ke liye)
    latitude: float = Field(..., ge=-90.0, le=90.0)
    longitude: float = Field(..., ge=-180.0, le=180.0)

    household: HouseholdJobSchema | None = None
    farmer: FarmerJobSchema | None = None
    company: CompanyJobSchema | None = None
    wholesaler: WholesalerJobSchema | None = None

    @model_validator(mode="after")
    def validate_category_payload(self) -> "EmployerJobCreate":
        if self.category == "HOUSEHOLD" and self.household is None:
            raise ValueError("household payload is required when category is HOUSEHOLD")
        if self.category == "FARMER" and self.farmer is None:
            raise ValueError("farmer payload is required when category is FARMER")
        if self.category == "COMPANY" and self.company is None:
            raise ValueError("company payload is required when category is COMPANY")
        if self.category == "WHOLESALER" and self.wholesaler is None:
            raise ValueError("wholesaler payload is required when category is WHOLESALER")
        return self


class EmployerJobUpdate(BaseModel):
    category: EmployerCategory | None = None
    job_title: str | None = Field(default=None, min_length=1, max_length=200)
    description: str | None = Field(default=None, min_length=1)
    workers_count: int | None = Field(default=None, ge=1)
    location_text: str | None = Field(default=None, min_length=1, max_length=255)
    start_date_text: str | None = Field(default=None, max_length=60)
    duration_text: str | None = Field(default=None, max_length=60)
    photo_media_id: str | None = Field(default=None, max_length=120)
    latitude: float | None = Field(default=None, ge=-90.0, le=90.0)
    longitude: float | None = Field(default=None, ge=-180.0, le=180.0)

    household: HouseholdJobSchema | None = None
    farmer: FarmerJobSchema | None = None
    company: CompanyJobSchema | None = None
    wholesaler: WholesalerJobSchema | None = None


class JobPostActionResponse(BaseModel):
    """Matches Kotlin JobPostResponseDto (lightweight action ack)."""

    success: bool = True
    message: str | None = None
    job_id: str | None = None


class EmployerJobMetaResponse(BaseModel):
    """Lightweight card/feed item for nearby listing."""

    job_id: str
    employer_id: str
    category: str
    job_title: str
    workers_count: int
    location_text: str
    start_date_text: str
    duration_text: str
    photo_media_id: str | None = None
    latitude: float
    longitude: float
    distance_km: float


class EmployerJobDetailResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    job_id: str
    employer_id: str
    category: str
    job_title: str
    description: str
    workers_count: int
    location_text: str
    start_date_text: str
    duration_text: str
    photo_media_id: str | None = None
    latitude: float
    longitude: float

    household: HouseholdJobSchema | None = None
    farmer: FarmerJobSchema | None = None
    company: CompanyJobSchema | None = None
    wholesaler: WholesalerJobSchema | None = None

    created_at: datetime
    updated_at: datetime