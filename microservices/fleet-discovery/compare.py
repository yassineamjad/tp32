import argparse
import concurrent.futures
import statistics
import time
from urllib.request import urlopen

parser = argparse.ArgumentParser()
parser.add_argument("--port", type=int, default=18021)
parser.add_argument("--client", type=int, required=True)
parser.add_argument("--workers", type=int, nargs="+", default=[10, 50, 100, 500])
parser.add_argument("--requests", type=int, default=500)
args = parser.parse_args()
if not 1 <= args.requests <= 20_000 or any(not 1 <= concurrency <= 500 for concurrency in args.workers):
    parser.error("Demandes 1–20000 et concurrence 1–500.")
url = f"http://127.0.0.1:{args.port}/clients/{args.client}/cars"

def read(_):
    start = time.perf_counter()
    try:
        with urlopen(url, timeout=10) as reply:
            data = reply.read()
            success = reply.status == 200 and b'"carsUnavailable":false' in data
    except OSError:
        success = False
    return (time.perf_counter() - start) * 1000, success

print("workers,requests,success,error,p50_ms,p95_ms,throughput_per_sec")
for workers in args.workers:
    now = time.perf_counter()
    with concurrent.futures.ThreadPoolExecutor(max_workers=workers) as pool:
        results = list(pool.map(read, range(args.requests)))
    elapsed = time.perf_counter() - now
    times = sorted(timing for timing, _ in results)
    ok = sum(success for _, success in results)
    print(f"{workers},{len(results)},{ok},{len(results)-ok},{statistics.median(times):.2f},"
          f"{times[max(0, (95*len(times)+99)//100-1)]:.2f},{len(results)/elapsed:.2f}")
