from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.core.database import init_databases
from app.health import router as health_router
from app.worker.models.worker_model import WorkerPost  # noqa: F401
from app.worker.routers.routers_worker import router as worker_router
from app.employer.routers.employer_routers import router as employer_router

@asynccontextmanager
async def lifespan(app: FastAPI):
    # Abhi models import nahi hue hain; jaise hi models banenge,
    # unhe yahin ya database.py mein import karke tables create honge.
    init_databases()
    print("✅ All Multi-DBs (employer.db, worker.db) initialized with WAL mode.")
    yield
    print("🛑 Profile Server shutting down.")


app = FastAPI(
    title="Job Post Geo Server",
    version="0.1.0",
    lifespan=lifespan,
)

app.include_router(health_router)
app.include_router(worker_router)
app.include_router(employer_router)


@app.get("/")
def root():
    return {"message": "Post server is running", "health": "/health"}