
import json
import os
import random
import ssl
import time
import uuid
import urllib.request

URL = "https://localhost:8088/services/collector/event"
TOKEN = os.environ["SPLUNK_TOKEN"]

SSL_CONTEXT = ssl._create_unverified_context()
EVENTS = []


def log(order, timestamp, level, event, **details):
    EVENTS.append({
        "time": timestamp,
        "index": "orderflow",
        "sourcetype": "_json",
        "event": {
            **order,
            "level": level,
            "event": event,
            **details
        }
    })


def simulate_order(order_id):
    timestamp = time.time() - random.randint(0, 86400)

    order = {
        "service": "orderflow",
        "environment": "production-simulation",
        "traceId": str(uuid.uuid4()),
        "orderId": order_id,
        "customerId": random.randint(1, 50),
        "amount": round(random.uniform(10, 5000), 2),
        "instance": random.choice(["pod-1", "pod-2", "pod-3"]),
        "provider": random.choice(["provider-a", "provider-b"])
    }

    log(order, timestamp, "INFO", "ORDER_RECEIVED")
    scenario = random.random()

    if scenario < 0.06:
        log(order, timestamp + 0.01, "WARN", "DUPLICATE_ORDER")
        return

    if scenario < 0.11:
        log(order, timestamp + 0.05, "ERROR", "DATABASE_UNAVAILABLE")
        return

    log(order, timestamp + 0.05, "INFO", "ORDER_VALIDATED")

    if scenario < 0.18:
        log(order, timestamp + 0.1, "WARN", "PAYMENT_DECLINED")
        return

    duration = random.randint(80, 800)

    if scenario < 0.30:
        duration = random.randint(5000, 9000)

        log(order, timestamp + 5, "ERROR", "PAYMENT_TIMEOUT",
            attempt=1, durationMs=5000)

        log(order, timestamp + 5.1, "WARN", "PAYMENT_RETRY",
            attempt=2)

        if random.random() < 0.25:
            log(order, timestamp + 9, "ERROR", "PAYMENT_FAILED",
                attempt=2)
            return

    log(order, timestamp + duration / 1000, "INFO",
        "PAYMENT_APPROVED", durationMs=duration)

    log(order, timestamp + duration / 1000 + 0.1, "INFO",
        "ORDER_COMPLETED", durationMs=duration + 100)


for order_id in range(2001, 2301):
    simulate_order(order_id)

payload = "\n".join(json.dumps(event) for event in EVENTS)

request = urllib.request.Request(
    URL,
    data=payload.encode("utf-8"),
    headers={
        "Authorization": f"Splunk {TOKEN}",
        "Content-Type": "application/json"
    },
    method="POST"
)

with urllib.request.urlopen(request, context=SSL_CONTEXT) as response:
    print(response.read().decode())

print(f"Sent {len(EVENTS)} events to Splunk.")
