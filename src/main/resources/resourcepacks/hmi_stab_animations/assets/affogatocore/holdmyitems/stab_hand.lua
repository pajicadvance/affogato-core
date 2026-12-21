local STAB = "affogatocore_stab"
local HOOKED_KEYS = { _handSwingKind = "other", _itemSwingSlot = "swing_other" }
local COMBO_RESET = 1.0

local stab = shared.affogatocoreStab or {}
shared.affogatocoreStab = stab
stab.combo = stab.combo or 1
stab.STAB = STAB

local function P(x, y, z, rx, ry, rz, irx, iry, irz)
    return { x = x, y = y, z = z, rx = rx, ry = ry, rz = rz, irx = irx, iry = iry or 0, irz = irz or 0 }
end

stab.HOLD = P(0, 0.1, 0, 40, 0, 10, -10)
stab.ATTACKS = {
    { windup = P(0, 0.2, 0.1, 60, 5, 5, -10), strike = P(0, 0.1, -0.2, 40, -35, 0, 0) },
    { windup = P(0.35, 0.1, 0.05, 25, -90, 0, 0, 180, 90), strike = P(0.15, 0.05, -0.1, 25, -70, 0, 0, 180, 90) },
    { windup = P(0.1, -0.15, -0.05, 75, -45, 70, 0, 0, 70), strike = P(0.05, 0, -0.3, 75, -50, 70, 0, 0, 70) }
}


function stab.isStabItem()
    return not item.isEmpty() and (item.isIn("c:tools/knife") or item.isOf("enderscape:dagger"))
end

local function lerp(a, b, t)
    local out = {}
    for k, v in pairs(a) do out[k] = v + (b[k] - v) * t end
    return out
end

function stab.pose(attack, p)
    local hold = stab.HOLD
    if attack == nil or p <= 0 or p >= 1 then return hold end
    if p < 0.15 then return lerp(hold, attack.windup, easings.easeOutQuad(p / 0.15)) end
    if p < 0.4 then return lerp(attack.windup, attack.strike, easings.easeOutCubic((p - 0.15) / 0.25)) end
    if p < 0.55 then return attack.strike end
    return lerp(attack.strike, hold, easings.easeInOutSine((p - 0.55) / 0.45))
end

local function hook(state)
    if rawget(state, "_affogatocoreStabHook") then return end
    local values = {}
    for key in pairs(HOOKED_KEYS) do
        values[key] = rawget(state, key)
        rawset(state, key, nil)
    end
    local meta = getmetatable(state) or {}
    local index = meta.__index
    local newindex = meta.__newindex
    meta.__index = function(t, key)
        if HOOKED_KEYS[key] then return values[key] end
        if type(index) == "function" then return index(t, key) end
        if type(index) == "table" then return index[key] end
        return nil
    end
    meta.__newindex = function(t, key, value)
        if HOOKED_KEYS[key] then
            if value == HOOKED_KEYS[key] and stab.isStabItem() then value = STAB end
            values[key] = value
        elseif type(newindex) == "function" then
            newindex(t, key, value)
        else
            rawset(t, key, value)
        end
    end
    setmetatable(state, meta)
    rawset(state, "_affogatocoreStabHook", true)
end

local prevSwing = nil
local sinceSwing = 99

local function trackCombo()
    if not context.isMain then return end
    sinceSwing = sinceSwing + context.deltaTime
    if prevSwing ~= nil and context.swingMHand ~= prevSwing then
        if sinceSwing > COMBO_RESET then stab.combo = 1 else stab.combo = stab.combo % 3 + 1 end
        sinceSwing = 0
    end
    prevSwing = context.swingMHand
end

function update()
    local state = shared.hmiMigration
    if state == nil then return end
    hook(state)
    trackCombo()
    if not stab.isStabItem() then return end
    local attack = nil
    if state._handSwingKind == STAB then attack = stab.ATTACKS[context.isMain and stab.combo or 1] end
    local pose = stab.pose(attack, context.swingProgress)
    local side = context.isLeft and -1 or 1
    matrices.moveX(side * pose.x)
    matrices.moveY(pose.y)
    matrices.moveZ(pose.z)
    matrices.rotateX(pose.rx, -0.3 * side, -0.4, 0)
    matrices.rotateY(side * pose.ry, -0.3 * side, -0.4, 0)
    matrices.rotateZ(side * pose.rz, -0.3 * side, -0.4, 0)
end
