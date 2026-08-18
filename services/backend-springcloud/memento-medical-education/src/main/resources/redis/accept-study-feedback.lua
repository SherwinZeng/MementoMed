local metaKey = KEYS[1]
local itemsKey = KEYS[2]
local repeatKey = KEYS[3]
local issuedKey = KEYS[4]
local receiptKey = KEYS[5]
local streamKey = KEYS[6]
local freshKey = KEYS[7]

local learnerId = ARGV[1]
local requestHash = ARGV[2]
local baseVersion = tonumber(ARGV[3])
local receivedAt = ARGV[4]
local transitions = cjson.decode(ARGV[5])
local eventPayload = ARGV[6]
local ttl = tonumber(ARGV[7])

if redis.call('EXISTS', metaKey) == 0 then
    return cjson.encode({code = 'CACHE_MISS'})
end
if redis.call('HGET', metaKey, 'learnerId') ~= learnerId then
    return cjson.encode({code = 'NOT_FOUND'})
end

local cachedReceipt = redis.call('GET', receiptKey)
if cachedReceipt then
    local receipt = cjson.decode(cachedReceipt)
    if receipt.requestHash ~= requestHash then
        return cjson.encode({code = 'BATCH_CONFLICT'})
    end
    return cachedReceipt
end

local currentVersion = tonumber(redis.call('HGET', metaKey, 'sessionVersion'))
if currentVersion ~= baseVersion then
    return cjson.encode({code = 'VERSION_CONFLICT', currentVersion = currentVersion})
end

for _, transition in ipairs(transitions) do
    if transition.accepted then
        local rawItem = redis.call('HGET', itemsKey, transition.itemId)
        if not rawItem then
            return cjson.encode({code = 'ITEM_NOT_FOUND', itemId = transition.itemId})
        end
        local item = cjson.decode(rawItem)
        if tonumber(item.presentationCount) ~= tonumber(transition.expectedPresentationCount) then
            return cjson.encode({code = 'ITEM_VERSION_CONFLICT', itemId = transition.itemId})
        end
    end
end

local acceptedCount = 0
local duplicateCount = 0
local graduatedCount = 0
local answerOrdinal = tonumber(redis.call('HGET', metaKey, 'answerOrdinal'))
for _, transition in ipairs(transitions) do
    if transition.accepted then
        local rawItem = redis.call('HGET', itemsKey, transition.itemId)
        local item = cjson.decode(rawItem)
        item.status = transition.status
        item.presentationCount = transition.presentationCount
        item.learningStep = transition.learningStep
        item.attemptId = transition.attemptId
        item.feedback = transition.schedulingFeedback
        item.responseDurationMillis = transition.responseDurationMillis
        item.hintUsed = transition.hintUsed
        item.lastAnsweredAt = transition.answeredAt
        item.completedAt = transition.completedAt
        redis.call('HSET', itemsKey, transition.itemId, cjson.encode(item))
        redis.call('ZREM', issuedKey, transition.itemId)
        answerOrdinal = answerOrdinal + 1
        if transition.graduated then
            redis.call('ZREM', repeatKey, transition.itemId)
            graduatedCount = graduatedCount + 1
        else
            redis.call('ZADD', repeatKey, answerOrdinal + transition.reinsertAfterCards, transition.itemId)
        end
        acceptedCount = acceptedCount + 1
    else
        duplicateCount = duplicateCount + 1
    end
end

local acceptedVersion = currentVersion
if acceptedCount > 0 then
    acceptedVersion = currentVersion + 1
end
local completedCount = tonumber(redis.call('HGET', metaKey, 'completedItemCount')) + graduatedCount
local totalItemCount = tonumber(redis.call('HGET', metaKey, 'totalItemCount'))
local status = completedCount >= totalItemCount and 'COMPLETING' or 'ACTIVE'
redis.call('HSET', metaKey,
    'sessionVersion', tostring(acceptedVersion),
    'answerOrdinal', tostring(answerOrdinal),
    'completedItemCount', tostring(completedCount),
    'status', status)

local streamId = redis.call('XADD', streamKey, '*',
    'sessionId', redis.call('HGET', metaKey, 'sessionId'),
    'acceptedVersion', tostring(acceptedVersion),
    'payload', eventPayload)
local receipt = {
    code = 'OK',
    requestHash = requestHash,
    status = 'SERVER_ACCEPTED',
    attemptCount = #transitions,
    acceptedCount = acceptedCount,
    duplicateCount = duplicateCount,
    retryCount = 0,
    receivedAt = receivedAt,
    acceptedVersion = acceptedVersion,
    persistedVersion = tonumber(redis.call('HGET', metaKey, 'persistedVersion')),
    streamId = streamId
}
local encoded = cjson.encode(receipt)
redis.call('SET', receiptKey, encoded, 'EX', ttl)
redis.call('EXPIRE', metaKey, ttl)
redis.call('EXPIRE', itemsKey, ttl)
redis.call('EXPIRE', repeatKey, ttl)
redis.call('EXPIRE', issuedKey, ttl)
redis.call('EXPIRE', freshKey, ttl)
return encoded
