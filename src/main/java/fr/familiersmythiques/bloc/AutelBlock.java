package fr.familiersmythiques.bloc;

import fr.familiersmythiques.Gestion;
import fr.familiersmythiques.Reseau;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Ouvre la fiche du familier. Un éclat d'améthyste le soigne ou le ramène aussitôt. */
public class AutelBlock extends Block {
	private static final VoxelShape FORME = Shapes.or(
			Block.box(1, 0, 1, 15, 3, 15), Block.box(4, 3, 4, 12, 11, 12), Block.box(1, 11, 1, 15, 14, 15));

	public AutelBlock(Properties proprietes) {
		super(proprietes);
	}

	@Override
	protected VoxelShape getShape(BlockState etat, BlockGetter monde, BlockPos position, CollisionContext contexte) {
		return FORME;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack pile, BlockState etat, Level monde, BlockPos position,
			Player joueur, InteractionHand main, BlockHitResult impact) {
		if (!pile.is(Items.AMETHYST_SHARD)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (joueur instanceof ServerPlayer serveur && Gestion.offrande(serveur)) {
			pile.consume(1, joueur);
			monde.playSound(null, position, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5F, 0.8F);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState etat, Level monde, BlockPos position, Player joueur,
			BlockHitResult impact) {
		if (joueur instanceof ServerPlayer serveur) {
			Reseau.ouvrir(serveur, Gestion.lire(serveur) == null);
		}
		return InteractionResult.SUCCESS;
	}
}
