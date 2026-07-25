package yc.ycqin.doth.common.entity;

import com.dhanantry.scapeandrunparasites.entity.monster.derived.EntityHeblu;
import net.minecraft.world.World;

import java.lang.reflect.Field;

public class FakeHebluEntity extends EntityHeblu {

    public FakeHebluEntity(World worldIn) {
        super(worldIn);

        this.tasks.taskEntries.clear();
        this.targetTasks.taskEntries.clear();
        this.changeStateTo(true);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.setAttackTarget(null);
        // 不移动
        this.motionX = 0;
        this.motionY = 0;
        this.motionZ = 0;
    }
}
