from pathlib import Path
from pydantic_settings import BaseSettings, SettingsConfigDict

# Project root (post_server/)
BASE_DIR = Path(__file__).resolve().parent.parent.parent


class Settings(BaseSettings):
    WORKER_DB_URL: str = f"sqlite:///{BASE_DIR / 'data' / 'workers.db'}"
    EMPLOYER_DB_URL: str = f"sqlite:///{BASE_DIR / 'data' / 'employers.db'}"
    ENABLE_WAL_MODE: bool = True

    model_config = SettingsConfigDict(
        env_file=BASE_DIR / ".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )


settings = Settings()