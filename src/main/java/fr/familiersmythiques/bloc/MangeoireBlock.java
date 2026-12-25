package fr.familiersmythiques.bloc;

import com.mojang.serialization.MapCodec;
import fr.familiersmythiques.Contenu;
import fr.familiersmythiques.Gestion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Garde une pile de nourriture et nourrit seule les familiers proches. Accepte les entonnoirs. */
public class MangeoireBlock extends BaseEntityBlock {
	private static final VoxelShape FORME = Block.box(1, 0, 1, 15, 8, 15);

	public MangeoireBlock(Properties proprietes) {
		super(proprietes);
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return simpleCodec(MangeoireBlock::new);
	}

	@Override
	protected RenderShape getRenderShape(BlockState etat) {
		return RenderShape.MODEL;
	}

	@Override
	protected VoxelShape getShape(BlockState etat, BlockGetter monde, BlockPos position, CollisionContext contexte) {
		return FORME;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos position, BlockState etat) {
		return new MangeoireEntity(position, etat);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level monde, BlockState etat,
			BlockEntityType<T> type) {
		return monde.isClientSide() ? null
				: createTickerHelper(type, Contenu.MANGEOIRE_ENTITE, MangeoireEntity::tick);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack pile, BlockState etat, Level monde, BlockPos position,
			Player joueur, InteractionHand main, BlockHitResult impact) {
		if (!MangeoireEntity.estNourriture(pile)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (joueur instanceof ServerPlayer serveur && monde.getBlockEntity(position) instanceof MangeoireEntity mangeoire) {
			mangeoire.deposer(pile);
			annoncer(serveur, mangeoire);
		}
		return InteractionResult.SUCCESS;
	}

	/** Main vide : montre le contenu. Accroupi : le reprend. */
	@Override
	protected InteractionResult useWithoutItem(BlockState etat, Level monde, BlockPos position, Player joueur,
			BlockHitResult impact) {
		if (joueur instanceof ServerPlayer serveur && monde.getBlockEntity(position) instanceof MangeoireEntity mangeoire) {
			if (joueur.isShiftKeyDown() && !mangeoire.isEmpty()) {
				joueur.getInventory().placeItemBackInInventory(mangeoire.removeItemNoUpdate(0));
				mangeoire.setChanged();
			}
			annoncer(serveur, mangeoire);
		}
		return InteractionResult.SUCCESS;
	}

	private static void annoncer(ServerPlayer joueur, MangeoireEntity mangeoire) {
		ItemStack contenu = mangeoire.getItem(0);
		if (contenu.isEmpty()) {
			Gestion.prevenir(joueur, "mangeoire_vide");
		} else {
			Gestion.prevenir(joueur, "mangeoire", contenu.getCount(), contenu.getHoverName());
		}
	}
}
