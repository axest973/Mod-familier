package fr.familiersmythiques;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.ShelfBlock;
import org.jetbrains.annotations.Nullable;

/** Côté serveur : choix de l'oeuf, apparition du familier, croissance, affection et bonus passifs. */
public final class Gestion {
	private static final int REPOS_TICKS = 60 * 20;
	private static final int REPAS_TICKS = 20 * 20;
	private static final int CARESSE_TICKS = 60 * 20;
	private static final int XP_REPAS = 12;
	private static final int DISTANCE_MAX = 48;
	private static final int PORTEE_PASSIF = 32;
	private static final AttributeModifier BONUS_COEURS = new AttributeModifier(
			FamiliersMythiques.id("ame_soeur"), 4, AttributeModifier.Operation.ADD_VALUE);
	private static final AttributeModifier BONUS_FENRIR = new AttributeModifier(
			FamiliersMythiques.id("crocs"), 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

	private static final Map<UUID, Familier> PRESENTS = new HashMap<>();

	private Gestion() {
	}

	public static void initialiser() {
		ServerPlayerEvents.JOIN.register(joueur -> {
			if (lire(joueur) == null) {
				Reseau.ouvrir(joueur, true);
			}
		});
		ServerPlayerEvents.LEAVE.register(Gestion::retirer);
		ServerLifecycleEvents.SERVER_STOPPED.register(serveur -> PRESENTS.clear());
		ServerTickEvents.END_SERVER_TICK.register(Gestion::tick);

		// L'oeuf n'existe jamais au sol : jeté ou perdu à la mort, il revient dans l'inventaire.
		ServerEntityEvents.ALLOW_LOAD.register((entite, monde, raison, disque) ->
				!(entite instanceof ItemEntity objet && objet.getItem().getItem() instanceof OeufItem));
		// Ni dans un cadre, un porte-armure, une étagère ou un pot décoré.
		UseEntityCallback.EVENT.register((joueur, monde, main, cible, impact) ->
				joueur.getItemInHand(main).getItem() instanceof OeufItem && !(cible instanceof Familier)
						? InteractionResult.FAIL : InteractionResult.PASS);
		UseBlockCallback.EVENT.register((joueur, monde, main, impact) -> {
			Block bloc = monde.getBlockState(impact.getBlockPos()).getBlock();
			return (bloc instanceof ShelfBlock || bloc instanceof DecoratedPotBlock)
					&& joueur.getItemInHand(main).getItem() instanceof OeufItem
					? InteractionResult.FAIL : InteractionResult.PASS;
		});

		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entite, source, montant) -> {
			if (entite instanceof Familier familier) {
				return !(source.getEntity() instanceof Player)
						&& !(source.is(DamageTypes.IN_WALL) && familier.isVehicle());
			}
			if (entite instanceof ServerPlayer joueur && source.is(DamageTypeTags.IS_FALL)) {
				return !passifActif(joueur, Espece.GRIFFON) && !(joueur.getVehicle() instanceof Familier);
			}
			return true;
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entite, source, base, subi, bloque) -> {
			if (entite instanceof ServerPlayer joueur && source.getDirectEntity() instanceof LivingEntity agresseur
					&& !(agresseur instanceof Player) && passifActif(joueur, Espece.BASILIC)) {
				agresseur.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
			}
		});
		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((monde, tueur, victime, source) -> {
			if (!(victime instanceof Enemy)) {
				return;
			}
			int xp = Math.min(60, 4 + Math.round(victime.getMaxHealth() / 5));
			if (tueur instanceof Familier familier && familier.getOwner() instanceof ServerPlayer joueur) {
				gagner(joueur, xp, 1);
			} else if (tueur instanceof ServerPlayer joueur && proche(joueur, PORTEE_PASSIF) != null) {
				gagner(joueur, xp / 2, 1);
			}
		});
	}

	// --- Données -------------------------------------------------------------------------------

	public static @Nullable Donnees lire(Player joueur) {
		return joueur.getAttached(Contenu.DONNEES);
	}

	/** Change les données, puis met la créature présente à jour. */
	public static void modifier(ServerPlayer joueur, Consumer<Donnees.Brouillon> changement) {
		Donnees donnees = lire(joueur);
		if (donnees == null) {
			return;
		}
		Donnees nouvelles = donnees.avec(changement);
		if (nouvelles.equals(donnees)) {
			return;
		}
		joueur.setAttached(Contenu.DONNEES, nouvelles);
		Familier familier = familierDe(joueur);
		if (familier != null) {
			familier.appliquer(nouvelles);
		}
	}

	static void effacer(ServerPlayer joueur) {
		retirer(joueur);
		joueur.removeAttached(Contenu.DONNEES);
	}

	public static @Nullable Familier familierDe(ServerPlayer joueur) {
		Familier familier = PRESENTS.get(joueur.getUUID());
		return familier == null || familier.isRemoved() || !familier.isAlive() ? null : familier;
	}

	private static @Nullable Familier proche(ServerPlayer joueur, double distance) {
		Familier familier = familierDe(joueur);
		return familier != null && familier.level() == joueur.level()
				&& familier.distanceToSqr(joueur) <= distance * distance ? familier : null;
	}

	private static boolean passifActif(ServerPlayer joueur, Espece espece) {
		Donnees donnees = lire(joueur);
		return donnees != null && donnees.espece() == espece && proche(joueur, PORTEE_PASSIF) != null;
	}

	static Affection lirePalier(Familier familier) {
		Donnees donnees = familier.getOwner() instanceof ServerPlayer joueur ? lire(joueur) : null;
		return donnees == null ? Affection.INCONNU : donnees.palier();
	}

	static long maintenant(ServerPlayer joueur) {
		return joueur.level().getGameTime();
	}

	// --- Oeuf ----------------------------------------------------------------------------------

	/** Le choix est définitif : refusé si le joueur a déjà un familier. */
	public static boolean choisir(ServerPlayer joueur, @Nullable Espece espece) {
		if (espece == null || lire(joueur) != null) {
			return false;
		}
		joueur.setAttached(Contenu.DONNEES, Donnees.nouvelles(espece));
		verifierOeuf(joueur);
		prevenir(joueur, "choisi", nom(joueur));
		son(joueur, SoundEvents.PLAYER_LEVELUP, 1.4F);
		return true;
	}

	/** Exactement un oeuf, le bon, dans l'inventaire. */
	static void verifierOeuf(ServerPlayer joueur) {
		if (!joueur.isAlive() || joueur.isSpectator()) {
			return;
		}
		Donnees donnees = lire(joueur);
		OeufItem attendu = donnees == null ? null : Contenu.OEUFS.get(donnees.espece());
		Inventory inventaire = joueur.getInventory();
		boolean trouve = false;
		ItemStack curseur = joueur.containerMenu.getCarried();
		if (curseur.getItem() instanceof OeufItem) {
			if (curseur.is(attendu == null ? net.minecraft.world.item.Items.AIR : attendu)) {
				trouve = true;
			} else {
				joueur.containerMenu.setCarried(ItemStack.EMPTY);
			}
		}
		for (int i = 0; i < inventaire.getContainerSize(); i++) {
			if (!(inventaire.getItem(i).getItem() instanceof OeufItem oeuf)) {
				continue;
			}
			if (oeuf == attendu && !trouve) {
				trouve = true;
			} else {
				inventaire.setItem(i, ItemStack.EMPTY);
			}
		}
		// Inventaire plein : on réessaiera. Les touches marchent même sans l'oeuf.
		if (attendu != null && !trouve && inventaire.getFreeSlot() >= 0) {
			inventaire.add(new ItemStack(attendu));
		}
	}

	public static void utiliserOeuf(ServerPlayer joueur, Espece espece) {
		Donnees donnees = lire(joueur);
		if (donnees == null || donnees.espece() != espece) {
			return;
		}
		if (donnees.eclos()) {
			basculer(joueur);
			return;
		}
		modifier(joueur, b -> {
			b.eclos = true;
			b.invoque = true;
		});
		apparaitre(joueur);
		prevenir(joueur, "eclosion", nom(joueur));
		son(joueur, SoundEvents.TURTLE_EGG_HATCH, 0.8F);
	}

	/** Appelle ou range le familier. */
	public static void basculer(ServerPlayer joueur) {
		Donnees donnees = lire(joueur);
		if (donnees == null) {
			Reseau.ouvrir(joueur, true);
			return;
		}
		if (!donnees.eclos()) {
			utiliserOeuf(joueur, donnees.espece());
			return;
		}
		if (donnees.invoque()) {
			retirer(joueur);
			modifier(joueur, b -> b.invoque = false);
			prevenir(joueur, "range", nom(joueur));
			return;
		}
		long reste = donnees.reposJusqua() - maintenant(joueur);
		if (reste > 0) {
			prevenir(joueur, "repos", nom(joueur), secondes(reste));
			return;
		}
		modifier(joueur, b -> {
			b.invoque = true;
			b.assis = false;
		});
		apparaitre(joueur);
		prevenir(joueur, "appele", nom(joueur));
	}

	public static void basculerAssis(ServerPlayer joueur) {
		modifier(joueur, b -> b.assis = !b.assis);
		Donnees donnees = lire(joueur);
		if (donnees != null) {
			prevenir(joueur, donnees.assis() ? "reste" : "suit", nom(joueur));
		}
	}

	public static void renommer(ServerPlayer joueur, String demande) {
		String propre = ChatFormatting.stripFormatting(demande);
		String nom = propre == null ? "" : propre.strip();
		modifier(joueur, b -> b.nom = nom.length() > 24 ? nom.substring(0, 24) : nom);
	}

	// --- Présence dans le monde ----------------------------------------------------------------

	private static void apparaitre(ServerPlayer joueur) {
		Donnees donnees = lire(joueur);
		if (donnees == null || !donnees.invoque() || !joueur.isAlive() || joueur.isSpectator()) {
			return;
		}
		retirer(joueur);
		donnees = lire(joueur);
		ServerLevel monde = joueur.level();
		Familier familier = Contenu.CREATURES.get(donnees.espece()).create(monde, EntitySpawnReason.MOB_SUMMONED);
		if (familier == null) {
			return;
		}
		familier.setTame(true, false);
		familier.setOwner(joueur);
		familier.appliquer(donnees);
		familier.setHealth(donnees.vie() > 0 ? Math.min(donnees.vie(), familier.getMaxHealth()) : familier.getMaxHealth());
		double angle = Math.toRadians(joueur.getYRot());
		familier.snapTo(joueur.getX() + Math.cos(angle) * 1.8, joueur.getY() + 0.1,
				joueur.getZ() + Math.sin(angle) * 1.8, joueur.getYRot(), 0);
		if (!monde.noCollision(familier)) {
			familier.snapTo(joueur.getX(), joueur.getY(), joueur.getZ(), joueur.getYRot(), 0);
		}
		PRESENTS.put(joueur.getUUID(), familier);
		monde.addFreshEntity(familier);
		particules(familier, ParticleTypes.POOF, 12);
	}

	/** Retire le corps du monde en gardant sa vie en mémoire. */
	private static void retirer(ServerPlayer joueur) {
		Familier familier = PRESENTS.remove(joueur.getUUID());
		if (familier == null || familier.isRemoved()) {
			return;
		}
		float vie = familier.getHealth();
		if (vie > 0) {
			modifier(joueur, b -> b.vie = vie);
		}
		familier.ejectPassengers();
		familier.discard();
	}

	static void familierVaincu(Familier familier) {
		if (!(familier.getOwner() instanceof ServerPlayer joueur) || PRESENTS.get(joueur.getUUID()) != familier) {
			return;
		}
		PRESENTS.remove(joueur.getUUID());
		modifier(joueur, b -> {
			b.invoque = false;
			b.vie = 0;
			b.affection = Math.max(0, b.affection - 10);
			b.reposJusqua = maintenant(joueur) + REPOS_TICKS;
		});
		prevenir(joueur, "vaincu", nom(joueur), REPOS_TICKS / 20);
	}

	private static void tick(MinecraftServer serveur) {
		int temps = serveur.getTickCount();
		for (ServerPlayer joueur : List.copyOf(serveur.getPlayerList().getPlayers())) {
			if (temps % 5 == 0) {
				verifierOeuf(joueur);
			}
			if (temps % 20 == 0) {
				entretenir(joueur, temps / 20);
			}
		}
		// Un corps qui n'est pas celui en cours (commande /summon, reste d'une déconnexion) disparaît.
		if (temps % 100 == 0) {
			for (ServerLevel monde : serveur.getAllLevels()) {
				for (Espece espece : Espece.values()) {
					for (Entity intrus : List.copyOf(monde.getEntities(Contenu.CREATURES.get(espece), f -> !PRESENTS.containsValue(f)))) {
						intrus.discard();
					}
				}
			}
		}
	}

	private static void entretenir(ServerPlayer joueur, int secondes) {
		Donnees donnees = lire(joueur);
		if (donnees == null) {
			return;
		}
		Familier familier = familierDe(joueur);
		boolean absent = familier == null || familier.level() != joueur.level()
				|| !donnees.assis() && familier.distanceToSqr(joueur) > DISTANCE_MAX * DISTANCE_MAX;
		if (donnees.invoque() && absent && joueur.isAlive()) {
			apparaitre(joueur);
			familier = familierDe(joueur);
		}
		if (familier != null) {
			if (secondes % 5 == 0) {
				familier.heal(1);
				if (Math.abs(familier.getHealth() - donnees.vie()) >= 1) {
					float vie = familier.getHealth();
					modifier(joueur, b -> b.vie = vie);
				}
			}
			if (donnees.assis() && secondes % 3 == 0 && presDuNid(familier)) {
				familier.heal(3);
				particules(familier, ParticleTypes.HAPPY_VILLAGER, 4);
				if (secondes % 30 == 0) {
					gagner(joueur, 0, 1);
				}
			}
		}
		passifs(joueur, donnees, joueur.isAlive() && proche(joueur, PORTEE_PASSIF) != null, secondes);
	}

	private static boolean presDuNid(Familier familier) {
		BlockPos centre = familier.blockPosition();
		for (BlockPos position : BlockPos.betweenClosed(centre.offset(-2, -1, -2), centre.offset(2, 1, 2))) {
			if (familier.level().getBlockState(position).is(Contenu.NID)) {
				return true;
			}
		}
		return false;
	}

	/** Envoie le familier se reposer sur ce nid. */
	public static void envoyerAuNid(ServerPlayer joueur, BlockPos nid) {
		Familier familier = familierDe(joueur);
		if (familier == null || familier.level() != joueur.level()) {
			prevenir(joueur, "absent");
			return;
		}
		familier.ejectPassengers();
		familier.getNavigation().stop();
		familier.teleportTo(nid.getX() + 0.5, nid.getY() + 0.3, nid.getZ() + 0.5);
		modifier(joueur, b -> b.assis = true);
		prevenir(joueur, "nid", nom(joueur));
	}

	/** L'éclat d'améthyste offert à l'autel soigne, ou ramène aussitôt un familier vaincu. */
	public static boolean offrande(ServerPlayer joueur) {
		Donnees donnees = lire(joueur);
		if (donnees == null || !donnees.eclos()) {
			return false;
		}
		Familier familier = familierDe(joueur);
		if (familier != null) {
			if (familier.getHealth() >= familier.getMaxHealth()) {
				prevenir(joueur, "pleine_forme", nom(joueur));
				return false;
			}
			familier.setHealth(familier.getMaxHealth());
			particules(familier, ParticleTypes.HEART, 8);
			return true;
		}
		if (donnees.reposJusqua() <= maintenant(joueur) && donnees.vie() <= 0 || donnees.invoque()) {
			return false;
		}
		modifier(joueur, b -> {
			b.reposJusqua = 0;
			b.vie = 0;
			b.invoque = true;
			b.assis = false;
		});
		apparaitre(joueur);
		prevenir(joueur, "ranime", nom(joueur));
		return true;
	}

	// --- Croissance et affection ---------------------------------------------------------------

	/** Vrai si la nourriture a été mangée. */
	public static boolean nourrir(ServerPlayer joueur, Familier familier, ItemStack pile, boolean parler) {
		Donnees donnees = lire(joueur);
		if (donnees == null) {
			return false;
		}
		long temps = maintenant(joueur);
		boolean faim = temps >= donnees.prochainRepas();
		if (!faim && familier.getHealth() >= familier.getMaxHealth()) {
			if (parler) {
				prevenir(joueur, "rassasie", nom(joueur), secondes(donnees.prochainRepas() - temps));
			}
			return false;
		}
		pile.consume(1, parler ? joueur : null);
		familier.heal(5);
		familier.playSound(SoundEvents.GENERIC_EAT.value(), 0.8F, 1.2F);
		particules(familier, ParticleTypes.HAPPY_VILLAGER, 5);
		if (faim) {
			modifier(joueur, b -> b.prochainRepas = temps + REPAS_TICKS);
			gagner(joueur, XP_REPAS, 3);
			if (parler) {
				prevenir(joueur, "nourri", nom(joueur), XP_REPAS);
			}
		}
		return true;
	}

	public static void caresser(ServerPlayer joueur, Familier familier) {
		Donnees donnees = lire(joueur);
		if (donnees == null) {
			return;
		}
		long reste = donnees.prochaineCaresse() - maintenant(joueur);
		if (reste > 0) {
			prevenir(joueur, "caresse_attente", nom(joueur), secondes(reste));
			return;
		}
		modifier(joueur, b -> b.prochaineCaresse = maintenant(joueur) + CARESSE_TICKS);
		particules(familier, ParticleTypes.HEART, 5);
		prevenir(joueur, "caresse", nom(joueur));
		gagner(joueur, 0, 5);
	}

	public static void gagner(ServerPlayer joueur, int xp, int affection) {
		Donnees avant = lire(joueur);
		if (avant == null) {
			return;
		}
		modifier(joueur, b -> {
			b.xp = Math.clamp(b.xp + xp, 0, Stade.ADULTE.xp);
			b.affection = Math.clamp(b.affection + affection, 0, Affection.MAX);
		});
		Donnees apres = lire(joueur);
		Familier familier = familierDe(joueur);
		if (apres.stade().ordinal() > avant.stade().ordinal()) {
			if (familier != null) {
				familier.setHealth(familier.getMaxHealth());
				particules(familier, ParticleTypes.TOTEM_OF_UNDYING, 40);
			}
			annoncer(joueur, apres.stade() == Stade.ADULTE ? "monture" : "grandit", nom(joueur));
			son(joueur, SoundEvents.PLAYER_LEVELUP, 1);
		}
		if (apres.palier().ordinal() > avant.palier().ordinal()) {
			if (familier != null) {
				particules(familier, ParticleTypes.HEART, 12);
			}
			annoncer(joueur, "affection", nom(joueur), Component.translatable(apres.palier().cle("nom")),
					Component.translatable(apres.palier().cle("bonus")));
			son(joueur, SoundEvents.PLAYER_LEVELUP, 1.6F);
		}
	}

	// --- Bonus passifs -------------------------------------------------------------------------

	private static void passifs(ServerPlayer joueur, Donnees donnees, boolean actif, int secondes) {
		Espece espece = donnees.espece();
		bonus(joueur, Attributes.MAX_HEALTH, BONUS_COEURS, actif && donnees.palier() == Affection.AME_SOEUR);
		bonus(joueur, Attributes.ATTACK_DAMAGE, BONUS_FENRIR, actif && espece == Espece.FENRIR);
		if (!actif) {
			return;
		}
		switch (espece) {
			case DRAGON -> effet(joueur, MobEffects.FIRE_RESISTANCE);
			case KELPIE -> {
				effet(joueur, MobEffects.WATER_BREATHING);
				if (joueur.isInWater()) {
					effet(joueur, MobEffects.DOLPHINS_GRACE);
				}
			}
			case PHENIX -> {
				if (secondes % 3 == 0 && joueur.getHealth() < joueur.getMaxHealth() / 2) {
					joueur.heal(1);
				}
			}
			case KITSUNE -> effet(joueur, MobEffects.SPEED);
			case BASILIC -> joueur.removeEffect(MobEffects.POISON);
			case TORTUE -> effet(joueur, MobEffects.RESISTANCE);
			case FENRIR, GRIFFON -> {
				// Attribut ci-dessus, et chute annulée dans ALLOW_DAMAGE.
			}
		}
	}

	private static void effet(ServerPlayer joueur, Holder<MobEffect> effet) {
		joueur.addEffect(new MobEffectInstance(effet, 70, 0, true, false, true));
	}

	private static void bonus(ServerPlayer joueur, Holder<Attribute> attribut, AttributeModifier bonus, boolean actif) {
		AttributeInstance instance = joueur.getAttribute(attribut);
		if (instance == null || instance.hasModifier(bonus.id()) == actif) {
			return;
		}
		if (actif) {
			instance.addTransientModifier(bonus);
		} else {
			instance.removeModifier(bonus.id());
			if (joueur.getHealth() > joueur.getMaxHealth()) {
				joueur.setHealth(joueur.getMaxHealth());
			}
		}
	}

	// --- Messages ------------------------------------------------------------------------------

	static Component nom(ServerPlayer joueur) {
		Donnees donnees = lire(joueur);
		return donnees == null || donnees.nom().isEmpty()
				? Component.translatable(donnees == null ? "" : donnees.espece().cle("nom"))
				: Component.literal(donnees.nom());
	}

	static long secondes(long ticks) {
		return (ticks + 19) / 20;
	}

	public static void prevenir(ServerPlayer joueur, String cle, Object... valeurs) {
		joueur.sendOverlayMessage(Component.translatable("message.familiers_mythiques." + cle, valeurs));
	}

	private static void annoncer(ServerPlayer joueur, String cle, Object... valeurs) {
		joueur.sendSystemMessage(Component.translatable("message.familiers_mythiques." + cle, valeurs)
				.withStyle(ChatFormatting.GOLD));
	}

	private static void son(ServerPlayer joueur, SoundEvent son, float hauteur) {
		joueur.level().playSound(null, joueur.blockPosition(), son, SoundSource.PLAYERS, 0.7F, hauteur);
	}

	static void particules(Entity entite, ParticleOptions type, int nombre) {
		if (entite.level() instanceof ServerLevel monde) {
			monde.sendParticles(type, entite.getX(), entite.getY(0.6), entite.getZ(), nombre,
					entite.getBbWidth() * 0.5, entite.getBbHeight() * 0.35, entite.getBbWidth() * 0.5, 0.05);
		}
	}
}
