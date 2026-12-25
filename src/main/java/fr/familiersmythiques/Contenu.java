package fr.familiersmythiques;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import fr.familiersmythiques.bloc.AutelBlock;
import fr.familiersmythiques.bloc.MangeoireBlock;
import fr.familiersmythiques.bloc.MangeoireEntity;
import fr.familiersmythiques.bloc.NidBlock;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Enregistrement des oeufs, des créatures, des blocs et des données du joueur. */
public final class Contenu {
	public static final AttachmentType<Donnees> DONNEES = AttachmentRegistry.create(
			FamiliersMythiques.id("familier"), constructeur -> constructeur
					.persistent(Donnees.CODEC)
					.copyOnDeath()
					.syncWith(ByteBufCodecs.fromCodecWithRegistries(Donnees.CODEC), AttachmentSyncPredicate.targetOnly()));

	private static final Map<EntityType<?>, Espece> ESPECES = new HashMap<>();
	public static final Map<Espece, EntityType<Familier>> CREATURES = new EnumMap<>(Espece.class);
	public static final Map<Espece, OeufItem> OEUFS = new EnumMap<>(Espece.class);

	static {
		for (Espece espece : Espece.values()) {
			CREATURES.put(espece, creature(espece));
			OEUFS.put(espece, oeuf(espece));
		}
	}

	public static final Block AUTEL = bloc("autel", AutelBlock::new, BlockBehaviour.Properties.of()
			.strength(3, 6).sound(SoundType.STONE).lightLevel(etat -> 7).noOcclusion());
	public static final Block NID = bloc("nid", NidBlock::new, BlockBehaviour.Properties.of()
			.strength(0.8F).sound(SoundType.GRASS).noOcclusion());
	public static final Block MANGEOIRE = bloc("mangeoire", MangeoireBlock::new, BlockBehaviour.Properties.of()
			.strength(2).sound(SoundType.WOOD).noOcclusion());

	public static final BlockEntityType<MangeoireEntity> MANGEOIRE_ENTITE = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, FamiliersMythiques.id("mangeoire"),
			FabricBlockEntityTypeBuilder.<MangeoireEntity>create(MangeoireEntity::new, MANGEOIRE).build());

	private Contenu() {
	}

	public static void initialiser() {
		CREATURES.forEach((espece, type) ->
				FabricDefaultAttributeRegistry.register(type, Familier.attributs(espece)));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(contenu -> {
			contenu.accept(AUTEL);
			contenu.accept(NID);
			contenu.accept(MANGEOIRE);
		});
	}

	public static Espece especeDe(EntityType<?> type) {
		return ESPECES.getOrDefault(type, Espece.DRAGON);
	}

	private static EntityType<Familier> creature(Espece espece) {
		ResourceKey<EntityType<?>> cle = ResourceKey.create(Registries.ENTITY_TYPE, FamiliersMythiques.id(espece.id()));
		EntityType.Builder<Familier> constructeur = EntityType.Builder.<Familier>of(Familier::new, MobCategory.MISC)
				.sized(espece.largeur, espece.hauteur)
				.passengerAttachments(espece.selle)
				.clientTrackingRange(10)
				.noLootTable();
		if (espece == Espece.DRAGON || espece == Espece.PHENIX) {
			constructeur.fireImmune();
		}
		EntityType<Familier> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, cle, constructeur.build(cle));
		ESPECES.put(type, espece);
		return type;
	}

	private static OeufItem oeuf(Espece espece) {
		ResourceKey<Item> cle = ResourceKey.create(Registries.ITEM, FamiliersMythiques.id("oeuf_" + espece.id()));
		return Registry.register(BuiltInRegistries.ITEM, cle, new OeufItem(espece, new Item.Properties()
				.setId(cle)
				.stacksTo(1)
				.fireResistant()
				.rarity(Rarity.EPIC)
				.component(DataComponents.LORE, new ItemLore(List.of(
						Component.translatable("item.familiers_mythiques.oeuf.lie").withStyle(ChatFormatting.GOLD),
						Component.translatable("item.familiers_mythiques.oeuf.usage").withStyle(ChatFormatting.GRAY))))));
	}

	private static Block bloc(String nom, Function<BlockBehaviour.Properties, Block> fabrique,
			BlockBehaviour.Properties proprietes) {
		ResourceKey<Block> cle = ResourceKey.create(Registries.BLOCK, FamiliersMythiques.id(nom));
		Block bloc = Registry.register(BuiltInRegistries.BLOCK, cle, fabrique.apply(proprietes.setId(cle)));
		ResourceKey<Item> cleItem = ResourceKey.create(Registries.ITEM, FamiliersMythiques.id(nom));
		Registry.register(BuiltInRegistries.ITEM, cleItem,
				new BlockItem(bloc, new Item.Properties().setId(cleItem).useBlockDescriptionPrefix()));
		return bloc;
	}
}
