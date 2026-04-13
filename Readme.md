# LRU Cache Kata (Java 17)

This kata implements an **LRU (Least Recently Used) cache** with a fixed capacity.

It answers a simple question:

> Given a `key`, can we store/retrieve values efficiently while evicting the **least recently used** entry when the cache is full?

---

## Core Idea

The cache stores key/value pairs up to a fixed **capacity** and enforces:

- **O(1)** average-time `get` and `put`
- **LRU eviction policy**: when capacity is exceeded, the **least recently used** entry is removed
- Recency is updated on:
    - successful **get**
    - any **put** (insert or update)

---

## Implementation Details (based on this code)

### Class
`LruCache(int capacity)`

- `capacity` must be `> 0`
- Internally, the cache uses:
    - a `HashMap<K, Node<K,V>>` for O(1) key lookups
    - a custom **doubly linked list** (head/tail pointers) to track recency order

### Policy
The cache behavior is:

1. **GET**
    - If the key is not found → returns `Optional.empty()`
    - If the key exists → returns `Optional.of(value)` and moves the entry to the **most recently used** position (tail)

2. **PUT**
    - If the key exists → updates the value and moves the entry to the **most recently used** position (tail)
    - If the key is new → inserts it as **most recently used**
    - If insertion causes `size > capacity` → evicts the **least recently used** entry (head)

---

## Function Signatures

- `void put(K key, V value)`
- `Optional<V> get(K key)`

---

## Examples

With `capacity = 2`:

- `put(A, 1)`
- `put(B, 2)`
- `get(A)` → `Optional[1]` (A becomes most recent)
- `put(C, 3)` → evicts **B** (B was least recently used)
- `get(B)` → `Optional.empty`

---

## Test Coverage (included)

The test suite validates:

- **Basic put/get behavior**
- **Eviction when capacity is exceeded**
- **Recency updates on get**
- **Recency updates on put (update existing key)**
- **Capacity = 1 behavior**
- **Cache misses do not affect recency**
- **Constructor validation (capacity <= 0)**
- Table-driven, parameterized scenarios to avoid repetitive test code