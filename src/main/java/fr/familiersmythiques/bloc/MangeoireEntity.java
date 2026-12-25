package fr.familiersmythiques.bloc;

import fr.familiersmythiques.Contenu;
import fr.familiersmythiques.Espece;
import fr.familiersmythiques.Familier;
import fr.familiersmythiques.Gestion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

public class MangeoireEntity extends BlockEntity implements Container {
	private static final int RAYON = 8;
	private final NonNullList<ItemStack> objets = NonNullList.withSize(1, ItemStack.EMPTY);

	public MangeoireEntity(BlockPos position, BlockState etat) {
		super(Contenu.MANGEOIRE_ENTITE, position, etat);
	}

	public static void tick(Level monde, BlockPos position, BlockState etat, MangeoireEntity mangeoire) {
		if (monde.getGameTime() % 40 != 0 || mangeoire.isEmpty()) {
			return;
		}
		ItemStack pile = mangeoire.getItem(0);
		for (Familier familier : monde.getEntitiesOfClass(Familier.class, new AABB(position).inflate(RAYON))) {
			if (!pile.isEmpty() && pile.is(familier.espece().nourriture)
					&& familier.getOwner() instanceof ServerPlayer joueur
					&& Gestion.nourrir(joueur, familier, pile, false)) {
				mangeoire.setChanged();
			}
		}
	}

	public static boolean estNourriture(ItemStack pile) {
		for (Espece espece : Espece.values()) {
			if (pile.is(espece.nourriture)) {
				return true;
			}
		}
		return false;
	}

	public void deposer(ItemStack pile) {
		ItemStack contenu = getItem(0);
		if (contenu.isEmpty()) {
			setItem(0, pile.split(pile.getMaxStackSize()));
		} else if (ItemStack.isSameItemSameComponents(contenu, pile)) {
			int place = Math.min(pile.getCount(), contenu.getMaxStackSize() - contenu.getCount());
			contenu.grow(place);
			pile.shrink(place);
			setChanged();
		}
	}

	@Override
	protected void loadAdditional(ValueInput entree) {
		super.loadAdditional(entree);
		this.objets.clear();
		ContainerHelper.loadAllItems(entree, this.objets);
	}

	@Override
	protected void saveAdditional(ValueOutput sortie) {
		super.saveAdditional(sortie);
		ContainerHelper.saveAllItems(sortie, this.objets);
	}

	@Override
	public int getContainerSize() {
		return 1;
	}

	@Override
	public boolean isEmpty() {
		return this.objets.get(0).isEmpty();
	}

	@Override
	public ItemStack getItem(int emplacement) {
		return this.objets.get(emplacement);
	}

	@Override
	public ItemStack removeItem(int emplacement, int nombre) {
		ItemStack retire = ContainerHelper.removeItem(this.objets, emplacement, nombre);
		setChanged();
		return retire;
	}

	@Override
	public ItemStack removeItemNoUpdate(int emplacement) {
		return ContainerHelper.takeItem(this.objets, emplacement);
	}

	@Override
	public void setItem(int emplacement, ItemStack pile) {
		this.objets.set(emplacement, pile);
		setChanged();
	}

	@Override
	public boolean canPlaceItem(int emplacement, ItemStack pile) {
		return estNourriture(pile);
	}

	@Override
	public boolean stillValid(Player joueur) {
		return Container.stillValidBlockEntity(this, joueur);
	}

	@Override
	public void clearContent() {
		this.objets.clear();
	}
}
