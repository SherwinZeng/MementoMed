local metaKey = KEYS[1]
local freshKey = KEYS[2]
local itemsKey = KEYS[3]
local issuedKey = KEYS[4]
local repeatKey = KEYS[5]

if redis.call('EXISTS', metaKey) == 1 then
    return 'EXISTS'
end

local meta = cjson.decode(ARGV[1])
local items = cjson.decode(ARGV[2])
local ttl = tonumber(ARGV[3])

redis.call('HSET', metaKey,
    'sessionId', meta.sessionId,
    'learnerId', tostring(meta.learnerId),
    'sessionVersion', tostring(meta.sessionVersion),
    'persistedVersion', tostring(meta.sessionVersion),
    'answerOrdinal', '0',
    'totalItemCount', tostring(meta.totalItemCount),
    'completedItemCount', tostring(meta.completedItemCount),
    'status', meta.status)

for _, item in ipairs(items) do
    redis.call('HSET', itemsKey, item.itemId, cjson.encode(item))
    if item.status ~= 'COMPLETED' then
        redis.call('RPUSH', freshKey, item.itemId)
    end
end

redis.call('EXPIRE', metaKey, ttl)
redis.call('EXPIRE', freshKey, ttl)
redis.call('EXPIRE', itemsKey, ttl)
redis.call('EXPIRE', issuedKey, ttl)
redis.call('EXPIRE', repeatKey, ttl)
return 'INITIALIZED'
