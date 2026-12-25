package fr.familiersmythiques.mixin;

import fr.familiersmythiques.OeufItem;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {
	@Shadow
	@Final
	public Container container;

	/** L'oeuf est lié au joueur : aucun coffre ni établi ne l'accepte. */
	@Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
	private void familiers$oeufLie(ItemStack pile, CallbackInfoReturnable<Boolean> cir) {
		if (pile.getItem() instanceof OeufItem && !(this.container instanceof Inventory)) {
			cir.setReturnValue(false);
		}
	}
}
