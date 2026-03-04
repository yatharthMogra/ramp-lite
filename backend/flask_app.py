from __future__ import annotations

from dataclasses import asdict, dataclass
from datetime import datetime, timezone
from typing import Any
from uuid import uuid4

from flask import Flask, jsonify, request

app = Flask(__name__)


def now_ms() -> int:
    return int(datetime.now(tz=timezone.utc).timestamp() * 1000)


@dataclass
class Budget:
    id: str
    name: str
    owner: str
    totalLimit: float
    spentAmount: float
    remainingAmount: float
    status: str
    archived: bool
    createdAt: int
    updatedAt: int


@dataclass
class Transaction:
    id: str
    budgetId: str
    amount: float
    merchant: str
    category: str
    createdAt: int
    note: str | None


USERS = {"demo@ramppay.com": {"password": "demo123", "id": "user_demo"}}
TOKENS: dict[str, str] = {}
BUDGETS: dict[str, Budget] = {}
TRANSACTIONS: dict[str, list[Transaction]] = {}


def compute_status(total_limit: float, remaining_amount: float) -> str:
    if remaining_amount < 0:
        return "OVER_LIMIT"
    if total_limit <= 0:
        return "WARNING"
    if (remaining_amount / total_limit) < 0.2:
        return "WARNING"
    return "OK"


def auth_user_id() -> str | None:
    header = request.headers.get("Authorization", "")
    if not header.startswith("Bearer "):
        return None
    token = header.replace("Bearer ", "", 1).strip()
    return TOKENS.get(token) or "mobile_local_user"


@app.post("/auth/login")
def login():
    body = request.get_json(silent=True) or {}
    email = (body.get("email") or "").strip().lower()
    password = (body.get("password") or "").strip()
    user = USERS.get(email)
    if user is None or user["password"] != password:
        return jsonify({"error": "Invalid credentials"}), 401

    token = str(uuid4())
    TOKENS[token] = user["id"]
    return jsonify({"id": user["id"], "email": email, "token": token})


@app.get("/budgets")
def get_budgets():
    if auth_user_id() is None:
        return jsonify({"error": "Unauthorized"}), 401
    return jsonify([asdict(b) for b in BUDGETS.values() if not b.archived])


@app.post("/budgets")
def create_budget():
    user_id = auth_user_id()
    if user_id is None:
        return jsonify({"error": "Unauthorized"}), 401

    body = request.get_json(silent=True) or {}
    name = (body.get("name") or "").strip()
    total_limit = float(body.get("totalLimit") or 0.0)
    if not name or total_limit <= 0:
        return jsonify({"error": "name and totalLimit are required"}), 400

    ts = now_ms()
    budget_id = str(uuid4())
    budget = Budget(
        id=budget_id,
        name=name,
        owner=user_id,
        totalLimit=total_limit,
        spentAmount=0.0,
        remainingAmount=total_limit,
        status="OK",
        archived=False,
        createdAt=ts,
        updatedAt=ts,
    )
    BUDGETS[budget_id] = budget
    TRANSACTIONS[budget_id] = []
    return jsonify(asdict(budget)), 201


@app.put("/budgets/<budget_id>")
def update_budget(budget_id: str):
    if auth_user_id() is None:
        return jsonify({"error": "Unauthorized"}), 401
    budget = BUDGETS.get(budget_id)
    if budget is None:
        return jsonify({"error": "Budget not found"}), 404

    body = request.get_json(silent=True) or {}
    name = (body.get("name") or budget.name).strip()
    total_limit = float(body.get("totalLimit") or budget.totalLimit)
    remaining = total_limit - budget.spentAmount
    budget.name = name
    budget.totalLimit = total_limit
    budget.remainingAmount = remaining
    budget.status = compute_status(total_limit, remaining)
    budget.updatedAt = now_ms()
    return jsonify(asdict(budget))


@app.delete("/budgets/<budget_id>")
def archive_budget(budget_id: str):
    if auth_user_id() is None:
        return jsonify({"error": "Unauthorized"}), 401
    budget = BUDGETS.get(budget_id)
    if budget is None:
        return jsonify({"error": "Budget not found"}), 404

    budget.archived = True
    budget.updatedAt = now_ms()
    return "", 204


@app.get("/budgets/<budget_id>/transactions")
def get_transactions(budget_id: str):
    if auth_user_id() is None:
        return jsonify({"error": "Unauthorized"}), 401
    if budget_id not in BUDGETS:
        return jsonify({"error": "Budget not found"}), 404
    return jsonify([asdict(tx) for tx in TRANSACTIONS.get(budget_id, [])])


@app.post("/budgets/<budget_id>/transactions")
def create_transaction(budget_id: str):
    if auth_user_id() is None:
        return jsonify({"error": "Unauthorized"}), 401
    budget = BUDGETS.get(budget_id)
    if budget is None:
        return jsonify({"error": "Budget not found"}), 404

    body = request.get_json(silent=True) or {}
    amount = float(body.get("amount") or 0.0)
    merchant = (body.get("merchant") or "").strip()
    category = (body.get("category") or "").strip() or "General"
    created_at = int(body.get("createdAt") or now_ms())
    note = body.get("note")
    if amount <= 0 or not merchant:
        return jsonify({"error": "amount and merchant are required"}), 400

    tx = Transaction(
        id=str(uuid4()),
        budgetId=budget_id,
        amount=amount,
        merchant=merchant,
        category=category,
        createdAt=created_at,
        note=note,
    )
    TRANSACTIONS.setdefault(budget_id, []).insert(0, tx)

    budget.spentAmount += amount
    budget.remainingAmount = budget.totalLimit - budget.spentAmount
    budget.status = compute_status(budget.totalLimit, budget.remainingAmount)
    budget.updatedAt = now_ms()
    return jsonify(asdict(tx)), 201


@app.get("/health")
def health():
    return jsonify({"ok": True})


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)
