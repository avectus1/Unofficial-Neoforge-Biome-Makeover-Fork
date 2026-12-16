package party.lemons.biomemakeover.mixin.forge.bm;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import party.lemons.biomemakeover.neoforge.compat.CuriosTotemCompat;
import party.lemons.taniwha.item.totem.TotemItem;

/**
 * Taniwha only looks for TotemItems (like the Enchanted Totem) in the hands.
 * If nothing in the hands saved the entity, also check Curios slots (e.g. the charm slot).
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityCuriosTotemMixin
{
    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"), cancellable = true)
    private void biomemakeover$curiosTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir)
    {
        if(cir.getReturnValueZ() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;

        LivingEntity self = (LivingEntity) (Object) this;
        ItemStack curio = CuriosTotemCompat.findTotem(self, stack -> stack.getItem() instanceof TotemItem totem && totem.canActivate(self));
        if(curio.isEmpty())
            return;

        ItemStack used = curio.copy();
        curio.shrink(1);
        ((TotemItem) used.getItem()).activateTotem(self, used);
        cir.setReturnValue(true);
    }
}
