from datetime import datetime
from typing import Literal

from pydantic import BaseModel, ConfigDict, Field, model_validator

WorkerCategory = Literal["SKILLED_WORKER", "MACHINERY_RENTAL", "AGRI_SUPPLIES"]


class SkilledWorkerPostSchema(BaseModel):
    skill: str = Field(..., min_length=1, max_length=120)


class MachineryRentalPostSchema(BaseModel):
    machine_id: str = Field(..., min_length=1, max_length=100)
    machine_name_snapshot: str = Field(..., min_length=1, max_length=150)
    operator_included: bool | None = None
    fuel_included: bool | None = None


class AgriSuppliesPostSchema(BaseModel):
    item_name: str = Field(..., min_length=1, max_length=150)
    available_quantity: float = Field(..., gt=0)
    quantity_unit_id: str = Field(..., min_length=1, max_length=50)
    fulfillment_id: str = Field(..., min_length=1, max_length=50)


class WorkerPostBase(BaseModel):
    category: WorkerCategory
    title: str = Field(..., min_length=1, max_length=200)
    description: str = Field(..., min_length=1)
    original_price: int | None = Field(default=None, ge=0)
    offer_price: int = Field(..., ge=0)
    rate_unit_id: str = Field(..., min_length=1, max_length=50)
    availability_id: str = Field(..., min_length=1, max_length=50)
    location_text: str = Field(..., min_length=1, max_length=255)
    latitude: float = Field(..., ge=-90.0, le=90.0)
    longitude: float = Field(..., ge=-180.0, le=180.0)
    photo_media_id: str | None = Field(default=None, max_length=120)

    skilled_worker_details: SkilledWorkerPostSchema | None = None
    machinery_rental_details: MachineryRentalPostSchema | None = None
    agri_supplies_details: AgriSuppliesPostSchema | None = None

    @model_validator(mode="after")
    def validate_category_payload(self) -> "WorkerPostBase":
        if self.category == "SKILLED_WORKER" and self.skilled_worker_details is None:
            raise ValueError("skilled_worker_details is required when category is SKILLED_WORKER")
        if self.category == "MACHINERY_RENTAL" and self.machinery_rental_details is None:
            raise ValueError("machinery_rental_details is required when category is MACHINERY_RENTAL")
        if self.category == "AGRI_SUPPLIES" and self.agri_supplies_details is None:
            raise ValueError("agri_supplies_details is required when category is AGRI_SUPPLIES")
        return self


class WorkerPostCreate(WorkerPostBase):
    """Payload coming from client/gateway (worker_id comes from gateway/auth context)."""


class WorkerPostUpdate(BaseModel):
    category: WorkerCategory | None = None
    title: str | None = Field(default=None, min_length=1, max_length=200)
    description: str | None = Field(default=None, min_length=1)
    original_price: int | None = Field(default=None, ge=0)
    offer_price: int | None = Field(default=None, ge=0)
    rate_unit_id: str | None = Field(default=None, min_length=1, max_length=50)
    availability_id: str | None = Field(default=None, min_length=1, max_length=50)
    location_text: str | None = Field(default=None, min_length=1, max_length=255)
    latitude: float | None = Field(default=None, ge=-90.0, le=90.0)
    longitude: float | None = Field(default=None, ge=-180.0, le=180.0)
    photo_media_id: str | None = Field(default=None, max_length=120)

    skilled_worker_details: SkilledWorkerPostSchema | None = None
    machinery_rental_details: MachineryRentalPostSchema | None = None
    agri_supplies_details: AgriSuppliesPostSchema | None = None

class WorkerPostActionResponse(BaseModel):
    status: str
    message: str
    post_id: str
    

class WorkerPostResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    post_id: str
    worker_id: str
    category: str
    title: str
    description: str
    original_price: int | None = None
    offer_price: int
    rate_unit_id: str
    availability_id: str
    location_text: str
    latitude: float
    longitude: float
    photo_media_id: str | None = None

    skilled_worker_details: SkilledWorkerPostSchema | None = None
    machinery_rental_details: MachineryRentalPostSchema | None = None
    agri_supplies_details: AgriSuppliesPostSchema | None = None

    created_at: datetime
    updated_at: datetime


class WorkerPostNearbyResponse(WorkerPostResponse):
    distance_km: float