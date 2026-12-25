package fr.familiersmythiques;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Oeuf lié au joueur. Il éclot au premier clic droit, puis sert à appeler ou ranger le familier. */
public class OeufItem extends Item {
	public final Espece espece;

	public OeufItem(Espece espece, Properties proprietes) {
		super(proprietes);
		this.espece = espece;
	}

	@Override
	public InteractionResult use(Level monde, Player joueur, InteractionHand main) {
		if (joueur instanceof ServerPlayer serveur) {
			Gestion.utiliserOeuf(serveur, this.espece);
		}
		return InteractionResult.SUCCESS;
	}

	/** Refusé par les sacs et les boîtes de shulker. */
	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}
}
