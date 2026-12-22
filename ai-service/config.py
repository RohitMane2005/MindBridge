from pydantic_settings import BaseSettings
from functools import lru_cache


class Settings(BaseSettings):
    """Application configuration loaded from environment variables."""

    # AI APIs
    openai_api_key: str = ""
    anthropic_api_key: str = ""

    # Database
    database_url: str = "postgresql://mindbridge:mindbridge_dev@localhost:5432/mindbridge"

    # Redis
    redis_url: str = "redis://localhost:6379"

    # App
    app_env: str = "development"
    log_level: str = "INFO"

    # LLM Config
    primary_model: str = "gpt-4o"
    fallback_model: str = "claude-sonnet-4-20250514"
    max_tokens: int = 300
    temperature: float = 0.7

    class Config:
        env_file = ".env"
        env_file_encoding = "utf-8"


@lru_cache
def get_settings() -> Settings:
    return Settings()
