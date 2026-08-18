local metaKey = KEYS[1]
local receiptKey = KEYS[2]
local acceptedVersion = tonumber(ARGV[1])
local processedAt = ARGV[2]
local ttl = tonumber(ARGV[3])

local rawReceipt = redis.call('GET', receiptKey)
if not rawReceipt then
    return 'MISSING'
end

local receipt = cjson.decode(rawReceipt)
receipt.status = 'PERSISTED'
receipt.processedAt = processedAt
receipt.persistedVersion = acceptedVersion
redis.call('SET', receiptKey, cjson.encode(receipt), 'EX', ttl)

local currentPersisted = tonumber(redis.call('HGET', metaKey, 'persistedVersion') or '0')
if acceptedVersion >= currentPersisted then
    redis.call('HSET', metaKey, 'persistedVersion', tostring(acceptedVersion))
end
local sessionVersion = tonumber(redis.call('HGET', metaKey, 'sessionVersion') or '0')
if redis.call('HGET', metaKey, 'status') == 'COMPLETING' and acceptedVersion >= sessionVersion then
    redis.call('HSET', metaKey, 'status', 'COMPLETED')
end
redis.call('EXPIRE', metaKey, ttl)
return 'PERSISTED'
