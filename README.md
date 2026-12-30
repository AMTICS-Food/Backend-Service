# Backend-Service

## API
| Who | Request | Body |
|---|---|---|
| Anyone | POST /api/auth/register | email, password (8+) |
| Anyone | POST /api/auth/register-restaurant | email, password, restaurantName |
| Anyone | GET /api/restaurants | |
| Anyone | GET /api/restaurants/{id}/menu | |
| Logged in | GET /api/auth/me | |
| Admin | GET /api/admin/restaurants/pending | |
| Admin | POST /api/admin/restaurants/{id}/approve | |
| Owner | GET, POST /api/owner/menu | name, pricePaise, available |
| Owner | PUT /api/owner/menu/{itemId} | name, pricePaise, available |
| Owner | GET /api/owner/orders | |
| Owner | POST /api/owner/orders/{id}/ready | |
| Owner | POST /api/owner/pickup | code |
| Student | POST /api/orders | restaurantId, items[{menuItemId, quantity}] |
| Student | POST /api/orders/{id}/pay | paymentId, signature |
| Student | GET /api/orders, /api/orders/{id} | |

Prices are in paise (2000 = Rs 20).