package net.silentchaos512.loginar.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ComponentItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.silentchaos512.loginar.item.container.ContainerItem;
import net.silentchaos512.loginar.item.container.ContainerItemMenu;
import net.silentchaos512.loginar.setup.LsDataComponents;
import net.silentchaos512.loginar.setup.LsMenuTypes;
import org.jetbrains.annotations.Nullable;

public class LunchBoxItem extends ContainerItem {
    public LunchBoxItem(Properties properties) {
        super("lunch_box", properties);
    }

    @Override
    protected MenuType<? extends ContainerItemMenu> getMenuType() {
        return LsMenuTypes.LUNCH_BOX.get();
    }

    @Override
    public int getInventorySize(ItemStack stack) {
        return 9;
    }

    @Override
    public boolean canStore(ItemStack stack) {
        return stack.getFoodProperties(null) != null;
    }

    @Override
    public boolean canPickupItems() {
        return false;
    }

    private int getFoodSlot(ItemStack stack) {
        IItemHandler inventory = getInventory(stack);
        int selected = stack.getOrDefault(LsDataComponents.USE_SLOT, -1);
        if (selected >= 0 && selected < inventory.getSlots() && inventory.getStackInSlot(selected).getFoodProperties(null) != null) {
            return selected;
        }

        // No valid selection yet (not held by a player since last change), fall back to first food
        for (int i = 0; i < inventory.getSlots(); ++i) {
            if (inventory.getStackInSlot(i).getFoodProperties(null) != null) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(entity instanceof Player player)) return;
        // Only tick when held by a player
        if (!isSelected && player.getOffhandItem() != stack) return;

        selectBestFoodForPlayer(stack, player);
        if (player.tickCount % 20 == 0) {
            displaySelectedFood(stack, player);
        }
    }

    private void displaySelectedFood(ItemStack stack, Player player) {
        int foodSlot = stack.getOrDefault(LsDataComponents.USE_SLOT, -1);
        if (foodSlot >= 0 && foodSlot < getInventorySize(stack)) {
            ItemStack food = getInventory(stack).getStackInSlot(foodSlot);
            player.displayClientMessage(Component.translatable("item.loginar.lunch_box.next_food", food.getDisplayName().getString()), true);
        }
    }

    private void selectBestFoodForPlayer(ItemStack stack, Player player) {
        int foodLevel = player.getFoodData().getFoodLevel();
        int neededNutrition = 20 - foodLevel;
        int currentBestNutritionDifference = Integer.MAX_VALUE;
        int currentFoodSlot = stack.getOrDefault(LsDataComponents.USE_SLOT, -1);
        int bestFoodSlot = -1;

        IItemHandler inventory = getInventory(stack);
        for (int i = 0; i < inventory.getSlots(); ++i) {
            ItemStack food = inventory.getStackInSlot(i);
            FoodProperties foodProperties = food.getFoodProperties(player);

            if (foodProperties != null) {
                int nutrition = foodProperties.nutrition();
                int nutritionDifference = Math.abs(nutrition - neededNutrition);
                boolean isBetter = bestFoodSlot < 0 || nutritionDifference < currentBestNutritionDifference;

                if (isBetter) {
                    bestFoodSlot = i;
                    currentBestNutritionDifference = nutritionDifference;
                }
            }
        }

        if (currentFoodSlot != bestFoodSlot) {
            stack.set(LsDataComponents.USE_SLOT, bestFoodSlot);
        }
    }

    @Override
    public @Nullable FoodProperties getFoodProperties(ItemStack stack, @Nullable LivingEntity entity) {
        IItemHandler inventory = getInventory(stack);
        int slot = getFoodSlot(stack);
        if (slot < 0) {
            return super.getFoodProperties(stack, entity);
        }

        ItemStack food = inventory.getStackInSlot(slot);
        if (!food.isEmpty() && food.getFoodProperties(entity) != null) {
            return food.getFoodProperties(entity);
        }
        return super.getFoodProperties(stack, entity);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        FoodProperties foodProperties = getFoodProperties(stack, player);

        if (player.isCrouching() || foodProperties == null) {
            // Open inventory menu
            return super.use(level, player, hand);
        }

        // Eat contained food
        if (player.canEat(foodProperties.canAlwaysEat())) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        } else {
            return InteractionResultHolder.fail(stack);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack stackFinished = super.finishUsingItem(stack, level, entity);
        stackFinished.setCount(1);
        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            int foodSlot = getFoodSlot(stack);
            ComponentItemHandler inventory = getInventory(stack);
            if (foodSlot >= 0 && foodSlot < inventory.getSlots()) {
                inventory.getStackInSlot(foodSlot).shrink(1);
                ItemStack foodStack = inventory.getStackInSlot(foodSlot);
                foodStack.shrink(1);
                inventory.setStackInSlot(foodSlot, foodStack);
                selectBestFoodForPlayer(stack, player);
            }
        }
        return stackFinished;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        if (getFoodSlot(stack) > -1) {
            return UseAnim.EAT;
        }
        return super.getUseAnimation(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        FoodProperties foodProperties = getFoodProperties(stack, entity);
        if (foodProperties != null) {
            return foodProperties.eatDurationTicks();
        }
        return 0;
    }
}
