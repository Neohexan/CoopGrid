from datetime import datetime, timezone
from uuid import uuid4

from sqlalchemy import Boolean, DateTime, Float, Index, Integer, String, Text
from sqlalchemy.orm import Mapped, mapped_column

from app.core.database import WorkerBase


class WorkerPost(WorkerBase):
    __tablename__ = "worker_posts"

    post_id: Mapped[str] = mapped_column(
        String(64),
        primary_key=True,
        default=lambda: str(uuid4()),
    )
    worker_id: Mapped[str] = mapped_column(String(120), nullable=False, index=True)

    # Common fields
    category: Mapped[str] = mapped_column(String(50), nullable=False, index=True)
    title: Mapped[str] = mapped_column(String(200), nullable=False)
    description: Mapped[str] = mapped_column(Text, nullable=False)
    original_price: Mapped[int | None] = mapped_column(Integer, nullable=True)
    offer_price: Mapped[int] = mapped_column(Integer, nullable=False)
    rate_unit_id: Mapped[str] = mapped_column(String(50), nullable=False)
    availability_id: Mapped[str] = mapped_column(String(50), nullable=False)
    location_text: Mapped[str] = mapped_column(String(255), nullable=False)
    latitude: Mapped[float] = mapped_column(Float, nullable=False)
    longitude: Mapped[float] = mapped_column(Float, nullable=False)
    photo_media_id: Mapped[str | None] = mapped_column(String(120), nullable=True)

    # Skilled Worker fields (when category == "SKILLED_WORKER")
    skill: Mapped[str | None] = mapped_column(String(120), nullable=True, index=True)

    # Machinery Rental fields (when category == "MACHINERY_RENTAL")
    machine_id: Mapped[str | None] = mapped_column(String(100), nullable=True)
    machine_name_snapshot: Mapped[str | None] = mapped_column(String(150), nullable=True)
    operator_included: Mapped[bool | None] = mapped_column(Boolean, nullable=True)
    fuel_included: Mapped[bool | None] = mapped_column(Boolean, nullable=True)

    # Agri Supplies fields (when category == "AGRI_SUPPLIES")
    item_name: Mapped[str | None] = mapped_column(String(150), nullable=True)
    available_quantity: Mapped[float | None] = mapped_column(Float, nullable=True)
    quantity_unit_id: Mapped[str | None] = mapped_column(String(50), nullable=True)
    fulfillment_id: Mapped[str | None] = mapped_column(String(50), nullable=True)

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
        Index("ix_worker_posts_worker_post", "worker_id", "post_id"),
        Index("ix_worker_posts_lat_lon", "latitude", "longitude"),
    )