package party.lemons.biomemakeover.neoforge.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import party.lemons.biomemakeover.Constants;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Soft Curios support through reflection, so Curios stays optional and isn't needed to build.
 */
public final class CuriosTotemCompat
{
    private static boolean initialised = false;
    private static Method getCuriosInventory; // CuriosApi.getCuriosInventory(LivingEntity) -> Optional<ICuriosItemHandler>
    private static Method findFirstCurio;     // ICuriosItemHandler.findFirstCurio(Predicate<ItemStack>) -> Optional<SlotResult>
    private static Method slotResultStack;    // SlotResult.stack() -> ItemStack

    private CuriosTotemCompat() {}

    private static void init()
    {
        initialised = true;
        if(!ModList.get().isLoaded("curios"))
            return;

        try
        {
            Class<?> api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Class<?> handler = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler");
            Class<?> slotResult = Class.forName("top.theillusivec4.curios.api.SlotResult");
            getCuriosInventory = api.getMethod("getCuriosInventory", LivingEntity.class);
            findFirstCurio = handler.getMethod("findFirstCurio", Predicate.class);
            slotResultStack = slotResult.getMethod("stack");
        }
        catch(ReflectiveOperationException | LinkageError e)
        {
            getCuriosInventory = null;
            Constants.LOG.warn("Biome Makeover: couldn't hook into Curios, totems in curio slots won't work", e);
        }
    }

    @SuppressWarnings("unchecked")
    public static ItemStack findTotem(LivingEntity entity, Predicate<ItemStack> filter)
    {
        if(!initialised) init();
        if(getCuriosInventory == null) return ItemStack.EMPTY;

        try
        {
            Optional<Object> inv = (Optional<Object>) getCuriosInventory.invoke(null, entity);
            if(inv.isEmpty()) return ItemStack.EMPTY;

            Optional<Object> result = (Optional<Object>) findFirstCurio.invoke(inv.get(), filter);
            if(result.isEmpty()) return ItemStack.EMPTY;

            return (ItemStack) slotResultStack.invoke(result.get());
        }
        catch(ReflectiveOperationException | RuntimeException e)
        {
            return ItemStack.EMPTY;
        }
    }
}
