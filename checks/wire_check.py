import json
import platform
import statistics
import time
from urllib.error import HTTPError
from urllib.request import urlopen


def get(query):
    with urlopen('http://127.0.0.1:8765/stories' + query, timeout=5) as response:
        return [story['id'] for story in json.load(response)]


assert get('') + get('?before=13') + get('?before=7') == list(range(18, 0, -1))
assert get('?before=1') == [] and get('?after=11') == list(range(12, 18))
for query in ('?before=-1', '?before=a', '?after=2&before=7'):
    try:
        get(query)
        raise AssertionError(query)
    except HTTPError as error:
        assert error.code == 400
values = []
for _ in range(50):
    start = time.perf_counter_ns()
    get('')
    values.append((time.perf_counter_ns() - start) / 1e6)
print(platform.platform(), platform.python_version(), 'median ms', statistics.median(values),
      'p95 ms', sorted(values)[47])
