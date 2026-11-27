erDiagram
    users ||--o{ listed_items : owns
    users ||--o{ rentals : rents
    listed_items ||--o{ rentals : has

    users {
        INTEGER id PK "AUTOINCREMENT"
        TEXT username UK "NOT NULL"
        TEXT password "NULL allowed"
        TEXT created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    listed_items {
        INTEGER item_id PK "AUTOINCREMENT"
        INTEGER owner_id FK "NOT NULL"
        TEXT item_name "NOT NULL"
        TEXT description "NULL allowed"
        REAL cost_per_day "NOT NULL CHECK greater than 0"
        TEXT status "NOT NULL DEFAULT AVAILABLE"
        TEXT created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    rentals {
        INTEGER rental_id PK "AUTOINCREMENT"
        INTEGER item_id FK "NOT NULL"
        INTEGER renter_id FK "NOT NULL"
        TEXT start_time "NOT NULL"
        TEXT due_date "NOT NULL"
        TEXT returned_at "NULL allowed"
        TEXT status "NOT NULL DEFAULT ACTIVE"
    }