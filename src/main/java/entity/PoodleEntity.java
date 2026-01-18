package entity;

import com.copiousdogs.item.DogCollarItem;
import com.copiousdogs.registry.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Poodle entity.
 * Fully dyeable body like sheep.
 * Dye can be removed with shears (no drops, no durability loss).
 */
public class PoodleEntity extends AbstractCopiousDogEntity {

    /* ------------------------------------------------------------
       Color Tracking
       ------------------------------------------------------------ */

    // 0 = undyed, 1–16 = vanilla dye colors
    private static final TrackedData<Integer> COLOR =
            DataTracker.registerData(PoodleEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public PoodleEntity(EntityType<? extends AbstractCopiousDogEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(COLOR, 0);
    }

    /* ------------------------------------------------------------
       Color Access
       ------------------------------------------------------------ */

    public int getColor() {
        return this.dataTracker.get(COLOR);
    }

    public void setColor(int color) {
        this.dataTracker.set(COLOR, color);
    }

    /* ------------------------------------------------------------
       Interaction Logic
       ------------------------------------------------------------ */

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        /* ---------- CLIENT ---------- */
        if (this.getEntityWorld().isClient()) {

            if (stack.getItem() instanceof DyeItem) return ActionResult.CONSUME;
            if (stack.isOf(Items.SHEARS)) return ActionResult.CONSUME;
            if (stack.isOf(ModItems.DOG_BISCUIT)) return ActionResult.CONSUME;
            if (stack.getItem() instanceof DogCollarItem) return ActionResult.CONSUME;

            return ActionResult.PASS;
        }

        /* ---------- SERVER ---------- */

        // DOG BISCUIT TAMING (same as other dogs)
        if (!this.isTamed() && stack.isOf(ModItems.DOG_BISCUIT)) {
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }

            if (this.random.nextInt(3) == 0) {
                this.setOwner(player);
                this.setSitting(true);
                this.getEntityWorld().sendEntityStatus(this, (byte) 7); // hearts
            } else {
                this.getEntityWorld().sendEntityStatus(this, (byte) 6); // smoke
            }

            return ActionResult.SUCCESS;
        }

        // OWNER-ONLY INTERACTIONS
        if (this.isTamed() && this.isOwner(player)) {

            /* ------------------------------------------------------------
               DYE → TINT POODLE BODY
               ------------------------------------------------------------ */
            if (stack.getItem() instanceof DyeItem dye) {
                int newColor = dye.getColor().getIndex();

                if (this.getColor() != newColor) {
                    this.setColor(newColor);

                    if (!player.getAbilities().creativeMode) {
                        stack.decrement(1);
                    }

                    return ActionResult.SUCCESS;
                }
            }

            /* ------------------------------------------------------------
               SHEARS → REMOVE DYE (NO DROPS, NO DAMAGE)
               ------------------------------------------------------------ */
            if (stack.isOf(Items.SHEARS)) {
                if (this.getColor() != 0) {
                    this.setColor(0); // reset to undyed
                    return ActionResult.SUCCESS;
                }
                return ActionResult.PASS;
            }

            /* ------------------------------------------------------------
               COLLAR NAMING
               ------------------------------------------------------------ */
            if (stack.getItem() instanceof DogCollarItem) {
                if (!stack.getName().getString().isEmpty()) {
                    this.setCustomName(stack.getName());
                    this.setCustomNameVisible(true);

                    if (!player.getAbilities().creativeMode) {
                        stack.decrement(1);
                    }

                    return ActionResult.SUCCESS;
                }
            }
        }

        return null;
    }}