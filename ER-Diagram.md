
```mermaid
erDiagram
    users ||--o{ listed_items : owns
    users ||--o{ rentals : rents
    listed_items ||--o{ rentals : has

    users {
        INTEGER id PK
        TEXT username UK
        TEXT password
        TEXT created_at
    }

    listed_items {
        INTEGER item_id PK
        INTEGER owner_id FK
        TEXT item_name
        TEXT description
        REAL cost_per_day
        TEXT status
        TEXT created_at
    }

    rentals {
        INTEGER rental_id PK
        INTEGER item_id FK
        INTEGER renter_id FK
        TEXT start_time
        TEXT due_date
        TEXT returned_at
        TEXT status
    }
```
