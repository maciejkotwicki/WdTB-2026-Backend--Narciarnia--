# Schemat bazy danych

Plik generują reguły projektu (panel Maven → Lifecycle → verify). Nie edytujcie go ręcznie.

Tabele: 6 · kolumny: 41 · relacje: 4 × @ManyToOne, 4 × @OneToMany, 1 × @OneToOne, 0 × @ManyToMany

| Tabela | Encja | Kolumny | Klucze obce |
|---|---|---|---|
| customer | Customer | 7 | user_account_id |
| equipment | Equipment | 12 | category_id |
| equipment_category | EquipmentCategory | 5 | — |
| reservation | Reservation | 7 | customer_id |
| reservation_item | ReservationItem | 5 | equipment_id, reservation_id |
| user_account | UserAccount | 5 | — |

```mermaid
erDiagram
    customer {
        Long id PK
        boolean active
        LocalDateTime created_at
        LocalDate date_of_birth
        String full_name
        String phone_number
        Long user_account_id FK
    }
    equipment {
        Long id PK
        boolean active
        String brand
        Long category_id FK
        EquipmentCondition condition
        BigDecimal daily_price
        Integer max_height_cm
        Integer min_height_cm
        String name
        String recommended_level
        String serial_number
        String size_label
    }
    equipment_category {
        Long id PK
        boolean active
        String description
        String name
        int sort_order
    }
    reservation {
        Long id PK
        LocalDateTime created_at
        Long customer_id FK
        LocalDate end_date
        String notes
        LocalDate start_date
        ReservationStatus status
    }
    reservation_item {
        Long id PK
        LocalDateTime created_at
        BigDecimal daily_price
        Long equipment_id FK
        Long reservation_id FK
    }
    user_account {
        Long id PK
        LocalDateTime created_at
        String display_name
        String email
        AccountRole role
    }
    customer ||--o{ reservation : "customer_id"
    equipment ||--o{ reservation_item : "equipment_id"
    equipment_category ||--o{ equipment : "category_id"
    reservation ||--o{ reservation_item : "reservation_id"
    user_account ||--o| customer : "user_account_id"
```
