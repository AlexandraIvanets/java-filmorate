# java-filmorate

## Схема базы данных

```mermaid
erDiagram
    ratings ||--o{ films : ""
    films ||--o{ film_genres : ""
    genres ||--o{ film_genres : ""
    films ||--o{ film_likes : ""
    users ||--o{ film_likes : ""
    users ||--o{ friendships : ""
    users ||--o{ friendships : ""

    films {
        integer film_id PK
        varchar name "not null"
        varchar description "not null"
        date release_date "not null"
        integer duration_minutes "not null"
        integer rating_id FK "not null"
    }

    film_genres {
        integer film_id PK, FK "not null"
        integer genre_id PK, FK "not null"
    }

    genres {
        integer genre_id PK
        varchar genre UK "not null"
    }

    ratings {
        integer rating_id PK
        varchar rating UK "not null"
    }

    users {
        integer user_id PK
        varchar email UK "not null"
        varchar login UK "not null"
        varchar name
        date birthday "not null"
    }

    film_likes {
        integer film_id PK, FK "not null"
        integer user_id PK, FK "not null"
    }

    friendships {
        integer requester_id PK, FK "not null"
        integer addressee_id PK, FK "not null"
    }
```
