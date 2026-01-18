package entity;

import com.copiousdogs.item.DogCollarItem;
import com.copiousdogs.registry.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Base class for ALL Copious Dogs.
 */
public abstract class AbstractCopiousDogEntity extends WolfEntity {

    protected static final TrackedData<Boolean> FOLLOW_OWNER =
            DataTracker.registerData(AbstractCopiousDogEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    protected FollowOwnerGoal followGoal;
    protected WanderAroundFarGoal wanderGoal;

    protected AbstractCopiousDogEntity(EntityType<? extends WolfEntity> type, World world) {
        super(type, world);
    }

    /* ---------------- Data Tracker ---------------- */

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(FOLLOW_OWNER, true);
    }

    /* ---------------- AI ---------------- */

    @Override
    protected void initGoals() {
        super.initGoals();

        this.followGoal = new FollowOwnerGoal(this, 1.0D, 10.0F, 2.0F);
        this.wanderGoal = new WanderAroundFarGoal(this, 1.0D);

        updateGoals();
    }

    protected void updateGoals() {
        if (followGoal == null || wanderGoal == null) return;

        goalSelector.remove(followGoal);
        goalSelector.remove(wanderGoal);

        if (dataTracker.get(FOLLOW_OWNER)) {
            goalSelector.add(5, followGoal);
        } else {
            goalSelector.add(6, wanderGoal);
        }
    }

    /* ---------------- Breeding ---------------- */

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.isOf(ModItems.DOG_BISCUIT) || stack.isOf(Items.PORKCHOP);
    }

    /* ---------------- Interaction ---------------- */

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        /* CLIENT */
        if (this.getEntityWorld().isClient()) {
            if (stack.isOf(ModItems.DOG_BISCUIT)) return ActionResult.CONSUME;
            if (stack.isOf(Items.STICK)) return ActionResult.CONSUME;
            if (stack.getItem() instanceof DogCollarItem) return ActionResult.CONSUME;
            return ActionResult.PASS;
        }

        /* SERVER */

        // Taming
        if (!this.isTamed() && stack.isOf(ModItems.DOG_BISCUIT)) {
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }

            if (this.random.nextInt(3) == 0) {
                this.setOwner(player);
                this.setSitting(true);
                this.getEntityWorld().sendEntityStatus(this, (byte) 7);
            } else {
                this.getEntityWorld().sendEntityStatus(this, (byte) 6);
            }
            return ActionResult.SUCCESS;
        }

        if (this.isTamed() && this.isOwner(player)) {

            // Stick toggles follow
            if (stack.isOf(Items.STICK)) {
                boolean newState = !dataTracker.get(FOLLOW_OWNER);
                dataTracker.set(FOLLOW_OWNER, newState);
                this.setSitting(false);
                updateGoals();
                return ActionResult.SUCCESS;
            }

            // Collar use (safe, no tint yet)
            if (stack.getItem() instanceof DogCollarItem) {
                if (!player.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
                return ActionResult.SUCCESS;
            }
        }

        return super.interactMob(player, hand);
    }
}
