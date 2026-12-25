package fr.familiersmythiques;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * La créature n'est qu'un corps temporaire : jamais sauvegardée avec le monde, elle est recréée
 * par {@link Gestion} à partir des {@link Donnees} du joueur.
 */
public class Familier extends TamableAnimal {
	private static final EntityDataAccessor<Integer> STADE =
			SynchedEntityData.defineId(Familier.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> PALIER =
			SynchedEntityData.defineId(Familier.class, EntityDataSerializers.INT);

	/** Vrai pendant que le cavalier vole. Calculé par le client qui dirige la monture. */
	private boolean enVol;

	public Familier(EntityType<? extends Familier> type, Level monde) {
		super(type, monde);
	}

	public static AttributeSupplier.Builder attributs(Espece espece) {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, espece.vie)
				.add(Attributes.ATTACK_DAMAGE, espece.degats)
				.add(Attributes.MOVEMENT_SPEED, espece.vitesse)
				.add(Attributes.FOLLOW_RANGE, 24)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.3)
				.add(Attributes.JUMP_STRENGTH, 0.7)
				.add(Attributes.STEP_HEIGHT, 1.1);
	}

	/** Déduit du type et non d'un champ : la classe mère s'en sert avant la fin du constructeur. */
	public Espece espece() {
		return Contenu.especeDe(this.getType());
	}

	public Stade stade() {
		return Stade.values()[Mth.clamp(this.entityData.get(STADE), 0, Stade.values().length - 1)];
	}

	private Affection palier() {
		return Affection.values()[Mth.clamp(this.entityData.get(PALIER), 0, Affection.values().length - 1)];
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder constructeur) {
		super.defineSynchedData(constructeur);
		constructeur.define(STADE, 0);
		constructeur.define(PALIER, 0);
	}

	/** Met la taille, la vie, les dégâts et le nom en accord avec la progression. */
	public void appliquer(Donnees donnees) {
		Stade stade = donnees.stade();
		Affection palier = donnees.palier();
		Espece espece = espece();
		this.entityData.set(STADE, stade.ordinal());
		this.entityData.set(PALIER, palier.ordinal());
		this.getAttribute(Attributes.SCALE).setBaseValue(stade.taille);
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(
				Math.round(espece.vie * stade.force * palier.multiplicateurVie()));
		this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(
				espece.degats * stade.force * palier.multiplicateurDegats());
		if (this.getHealth() > this.getMaxHealth()) {
			this.setHealth(this.getMaxHealth());
		}
		this.setOrderedToSit(donnees.assis());
		this.setCustomName(donnees.nom().isEmpty() ? null : net.minecraft.network.chat.Component.literal(donnees.nom()));
		if (!donnees.combat()) {
			this.setTarget(null);
		}
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
		this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.15, 7, 3));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
		this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
	}

	/** Jamais un joueur, un animal apprivoisé ou un creeper, et rien du tout en mode paisible. */
	@Override
	public void setTarget(@Nullable LivingEntity cible) {
		if (cible != null) {
			Donnees donnees = this.getOwner() instanceof ServerPlayer joueur ? Gestion.lire(joueur) : null;
			if (donnees == null || !donnees.combat() || cible instanceof Player || cible instanceof Creeper
					|| cible instanceof TamableAnimal animal && animal.isTame()) {
				cible = null;
			}
		}
		super.setTarget(cible);
	}

	@Override
	public InteractionResult mobInteract(Player joueur, InteractionHand main) {
		if (main != InteractionHand.MAIN_HAND || !this.isOwnedBy(joueur)) {
			return InteractionResult.PASS;
		}
		if (joueur instanceof ServerPlayer serveur) {
			ItemStack pile = joueur.getItemInHand(main);
			if (pile.is(espece().nourriture)) {
				Gestion.nourrir(serveur, this, pile, true);
			} else if (joueur.isShiftKeyDown()) {
				Gestion.caresser(serveur, this);
			} else if (this.stade() == Stade.ADULTE) {
				Gestion.modifier(serveur, b -> b.assis = false);
				serveur.startRiding(this);
			} else {
				Gestion.basculerAssis(serveur);
			}
		}
		return InteractionResult.SUCCESS;
	}

	// --- Monture -------------------------------------------------------------------------------

	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		return this.getFirstPassenger() instanceof Player joueur && this.isOwnedBy(joueur)
				? joueur : super.getControllingPassenger();
	}

	private boolean dansSonElement() {
		return this.enVol || espece().milieu == Espece.Milieu.EAU && this.isInWater();
	}

	@Override
	protected void tickRidden(Player cavalier, Vec3 commande) {
		super.tickRidden(cavalier, commande);
		this.setRot(cavalier.getYRot(), cavalier.getXRot() * 0.5F);
		this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
		boolean saut = cavalier.isJumping();
		boolean ailes = espece().milieu == Espece.Milieu.AIR;
		if (this.onGround()) {
			this.enVol = false;
			if (saut) {
				this.enVol = ailes;
				this.jumpFromGround();
			}
		} else if (ailes && !this.isInWater() && (saut || this.fallDistance > 1)) {
			this.enVol = true;
		} else if (this.isInWater()) {
			this.enVol = false;
			if (saut && !dansSonElement()) {
				this.setDeltaMovement(this.getDeltaMovement().add(0, 0.06, 0));
			}
		}
	}

	@Override
	protected Vec3 getRiddenInput(Player cavalier, Vec3 commande) {
		float cote = cavalier.xxa * 0.6F;
		float avant = cavalier.zza;
		if (!dansSonElement()) {
			return new Vec3(cote, 0, avant < 0 ? avant * 0.4F : avant);
		}
		// En vol et dans l'eau, on avance là où regarde le joueur. Saut pour monter.
		float angle = cavalier.getXRot() * Mth.DEG_TO_RAD;
		float recul = avant < 0 ? 0.5F : 1;
		double y = -Mth.sin(angle) * avant * recul + (cavalier.isJumping() ? 0.6 : 0);
		return new Vec3(cote, y, Mth.cos(angle) * avant * recul);
	}

	@Override
	protected float getRiddenSpeed(Player cavalier) {
		return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * palier().multiplicateurVitesse();
	}

	@Override
	public void travel(Vec3 commande) {
		if (this.getControllingPassenger() == null) {
			this.enVol = false;
		}
		if (dansSonElement() && this.getControllingPassenger() != null) {
			float vitesse = (float) espece().vitesse * palier().multiplicateurVitesse();
			this.travelFlying(commande, vitesse * 0.6F, 0.05F, vitesse * 0.3F);
			this.resetFallDistance();
		} else {
			super.travel(commande);
		}
	}

	/** Sinon le serveur expulse le cavalier d'une monture qui plane. */
	@Override
	public boolean isFlyingVehicle() {
		return espece().milieu == Espece.Milieu.AIR || super.isFlyingVehicle();
	}

	@Override
	protected void removePassenger(Entity passager) {
		super.removePassenger(passager);
		if (passager instanceof ServerPlayer joueur && joueur.isAlive() && !this.onGround() && !this.isInWater()) {
			joueur.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, true, false, true));
		}
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplicateur, DamageSource source) {
		return false;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return espece().milieu == Espece.Milieu.EAU || super.canBreatheUnderwater();
	}

	// --- Cycle de vie --------------------------------------------------------------------------

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (!this.level().isClientSide()) {
			Gestion.familierVaincu(this);
		}
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	/** Sinon Minecraft l'enregistrerait avec un joueur qui se déconnecte en selle. */
	@Override
	public boolean saveAsPassenger(ValueOutput sortie) {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	protected boolean shouldDropExperience() {
		return false;
	}

	@Override
	public boolean isFood(ItemStack pile) {
		return false;
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel monde, AgeableMob autre) {
		return null;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return espece().son("ambient");
	}

	@Override
	protected @Nullable SoundEvent getHurtSound(DamageSource source) {
		return espece().son("hurt");
	}

	@Override
	protected @Nullable SoundEvent getDeathSound() {
		return espece().son("death");
	}

	@Override
	protected float getSoundVolume() {
		return 0.35F;
	}

	/** Les petits ont une voix plus aiguë. */
	@Override
	public float getVoicePitch() {
		return 1.6F - 0.5F * (float) stade().taille + (this.random.nextFloat() - 0.5F) * 0.15F;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 400;
	}
}
