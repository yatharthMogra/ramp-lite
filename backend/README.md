# RampPay Lite Mock Backend (Flask)

## Run

```bash
cd backend
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
python flask_app.py
```

Server starts on `http://localhost:5000`.

## Demo Credentials

- Email: `demo@ramppay.com`
- Password: `demo123`

## Endpoints

- `POST /auth/login`
- `GET /budgets`
- `POST /budgets`
- `PUT /budgets/{id}`
- `DELETE /budgets/{id}`
- `GET /budgets/{id}/transactions`
- `POST /budgets/{id}/transactions`

OpenAPI document: `openapi.yaml`.
