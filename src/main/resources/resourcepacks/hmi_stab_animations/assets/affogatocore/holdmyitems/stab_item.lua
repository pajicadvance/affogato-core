function update()
    local state = shared.hmiMigration
    local stab = shared.affogatocoreStab
    if state == nil or stab == nil or stab.pose == nil or not stab.isStabItem() then return end
    local attack = nil
    if state._itemSwingSlot == stab.STAB and not context.interact then
        attack = stab.ATTACKS[context.isMain and stab.combo or 1]
    end
    local pose = stab.pose(attack, context.swingProgress)
    matrices.rotateZ(180 + pose.irz, 0, -0.06, 0)
    matrices.rotateX(pose.irx)
    matrices.rotateY(pose.iry, 0, -0.06, 0)
end
