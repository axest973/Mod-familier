package fr.familiersmythiques.bloc;

import fr.familiersmythiques.Gestion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Clic droit : le familier vient s'y reposer. Il y guérit vite et gagne de l'affection. */
public class NidBlock extends Block {
	private static final VoxelShape FORME = Block.box(0, 0, 0, 16, 5, 16);

	public NidBlock(Properties proprietes) {
		super(proprietes);
	}

	@Override
	protected VoxelShape getShape(BlockState etat, BlockGetter monde, BlockPos position, CollisionContext contexte) {
		return FORME;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState etat, Level monde, BlockPos position, Player joueur,
			BlockHitResult impact) {
		if (joueur instanceof ServerPlayer serveur) {
			Gestion.envoyerAuNid(serveur, position);
		}
		return InteractionResult.SUCCESS;
	}
}
