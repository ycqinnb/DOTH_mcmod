package yc.ycqin.doth.common.entity;

import com.dhanantry.scapeandrunparasites.entity.monster.derived.EntityKirin;
import net.minecraft.world.World;

public class FakeKirinEntity extends EntityKirin {
    public FakeKirinEntity(World worldIn) {
        super(worldIn);
        // 清空AI任务，避免自动行为
        this.tasks.taskEntries.clear();
        this.targetTasks.taskEntries.clear();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.setAttackTarget(null);
        // 保持静止，不移动
        this.motionX = 0;
        this.motionY = 0;
        this.motionZ = 0;
    }
}
