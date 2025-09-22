math.randomseed(os.time())

request = function()
  local userId = math.random(1, 100)
  local body   = string.format('{"productId": 123, "userId": %d}', userId)

  return wrk.format("POST", "/api/orders/", {["Content-Type"]="application/json"}, body)
end
