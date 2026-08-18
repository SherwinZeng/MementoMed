local metaKey = KEYS[1]
local freshKey = KEYS[2]
local itemsKey = KEYS[3]
local issuedKey = KEYS[4]
local deliveryKey = KEYS[5]

local learnerId = ARGV[1]
local afterPosition = tonumber(ARGV[2])
local limit = tonumber(ARGV[3])
local leaseExpiresAt = tonumber(ARGV[4])
local ttl = tonumber(ARGV[5])

if redis.call('EXISTS', metaKey) == 0 then
    return cjson.encode({code = 'CACHE_MISS'})
end
if redis.call('HGET', metaKey, 'learnerId') ~= learnerId then
    return cjson.encode({code = 'NOT_FOUND'})
end

local cached = redis.call('GET', deliveryKey)
if cached then
    local delivery = cjson.decode(cached)
    delivery.sessionVersion = tonumber(redis.call('HGET', metaKey, 'sessionVersion'))
    delivery.persistedVersion = tonumber(redis.call('HGET', metaKey, 'persistedVersion'))
    return cjson.encode(delivery)
end

local itemIds = {}
local nextPosition = nil
for index = 1, limit do
    local itemId = redis.call('LPOP', freshKey)
    if not itemId then
        break
    end
    local rawItem = redis.call('HGET', itemsKey, itemId)
    if rawItem then
        local item = cjson.decode(rawItem)
        table.insert(itemIds, itemId)
        nextPosition = item.position
        redis.call('ZADD', issuedKey, leaseExpiresAt, itemId)
    end
end

local delivery = {
    code = 'OK',
    afterPosition = afterPosition,
    nextPosition = nextPosition,
    hasMore = redis.call('LLEN', freshKey) > 0,
    itemIds = itemIds,
    sessionVersion = tonumber(redis.call('HGET', metaKey, 'sessionVersion')),
    persistedVersion = tonumber(redis.call('HGET', metaKey, 'persistedVersion'))
}
local encoded = cjson.encode(delivery)
redis.call('SET', deliveryKey, encoded, 'EX', ttl)
redis.call('EXPIRE', issuedKey, ttl)
return encoded
