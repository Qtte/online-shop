local currentStock = redis.call('GET', KEYS[1])
if (not currentStock) then
    return -1
end

local stock = tonumber(currentStock)
local quantity = tonumber(ARGV[1])

if (not stock) or (not quantity) or stock < quantity then
    return 0
end

redis.call('DECRBY', KEYS[1], quantity)
return 1
