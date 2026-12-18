from collections.abc import Generator
from pathlib import Path

from sqlalchemy import create_engine, event, text
from sqlalchemy.orm import DeclarativeBase, Session, sessionmaker

from app.core.config import BASE_DIR, settings


class WorkerBase(DeclarativeBase):
    pass


class EmployerBase(DeclarativeBase):
    pass


def _ensure_sqlite_parent_dir(db_url: str) -> None:
    if not db_url.startswith("sqlite:///"):
        return

    raw_path = db_url.removeprefix("sqlite:///")
    db_path = Path(raw_path)
    if not db_path.is_absolute():
        db_path = (BASE_DIR / db_path).resolve()

    db_path.parent.mkdir(parents=True, exist_ok=True)


def _create_sqlite_engine(db_url: str):
    _ensure_sqlite_parent_dir(db_url)

    engine = create_engine(
        db_url,
        connect_args={"check_same_thread": False},
    )

    if settings.ENABLE_WAL_MODE and db_url.startswith("sqlite"):
        @event.listens_for(engine, "connect")
        def set_sqlite_pragma(dbapi_connection, connection_record):
            cursor = dbapi_connection.cursor()
            cursor.execute("PRAGMA journal_mode=WAL;")
            cursor.execute("PRAGMA busy_timeout=5000;")
            cursor.close()

    return engine


worker_engine = _create_sqlite_engine(settings.WORKER_DB_URL)
employer_engine = _create_sqlite_engine(settings.EMPLOYER_DB_URL)

WorkerSessionLocal = sessionmaker(
    bind=worker_engine,
    autoflush=False,
    autocommit=False,
    class_=Session,
)

EmployerSessionLocal = sessionmaker(
    bind=employer_engine,
    autoflush=False,
    autocommit=False,
    class_=Session,
)


def get_worker_db() -> Generator[Session, None, None]:
    db = WorkerSessionLocal()
    try:
        yield db
    finally:
        db.close()


def get_employer_db() -> Generator[Session, None, None]:
    db = EmployerSessionLocal()
    try:
        yield db
    finally:
        db.close()


def init_databases() -> None:
    WorkerBase.metadata.create_all(bind=worker_engine)
    EmployerBase.metadata.create_all(bind=employer_engine)

    # Verify WAL mode if enabled
    if settings.ENABLE_WAL_MODE:
        with worker_engine.connect() as conn:
            conn.execute(text("PRAGMA journal_mode=WAL;"))
            conn.commit()
        with employer_engine.connect() as conn:
            conn.execute(text("PRAGMA journal_mode=WAL;"))
            conn.commit()