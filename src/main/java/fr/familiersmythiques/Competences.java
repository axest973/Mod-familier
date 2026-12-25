package fr.familiersmythiques;

import java.util.List;
import java.util.function.Predicate;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

/** Une compétence active par espèce : attaque ou boost, plus forte à chaque stade. */
public final class Competences {
	private static final double PORTEE_ORDRE = 20;

	private Competences() {
	}

	public static boolean lancer(ServerPlayer joueur) {
		Donnees donnees = Gestion.lire(joueur);
		Familier familier = Gestion.familierDe(joueur);
		if (donnees == null || !joueur.isAlive()) {
			return false;
		}
		if (familier == null || familier.level() != joueur.level()
				|| familier.distanceToSqr(joueur) > PORTEE_ORDRE * PORTEE_ORDRE) {
			Gestion.prevenir(joueur, "absent");
			return false;
		}
		long reste = donnees.competencePrete() - Gestion.maintenant(joueur);
		if (reste > 0) {
			Gestion.prevenir(joueur, "recharge", Gestion.secondes(reste));
			return false;
		}
		float p = donnees.stade().puissance;
		ServerLevel monde = joueur.level();
		switch (donnees.espece()) {
			case DRAGON -> souffle(monde, joueur, familier, p);
			case FENRIR -> hurlement(joueur, familier, p);
			case GRIFFON -> bourrasque(joueur, familier, p);
			case KELPIE -> vague(joueur, familier, p);
			case PHENIX -> renaissance(joueur, familier, p);
			case KITSUNE -> illusion(joueur, familier, p);
			case BASILIC -> regard(monde, joueur, familier, p);
			case TORTUE -> carapace(joueur, familier, p);
		}
		long prete = Gestion.maintenant(joueur) + donnees.rechargeTicks();
		Gestion.modifier(joueur, b -> b.competencePrete = prete);
		return true;
	}

	/** Attaque : cône de feu dans la direction du regard. */
	private static void souffle(ServerLevel monde, ServerPlayer joueur, Familier familier, float p) {
		double portee = 5 + 2 * p;
		cone(monde, joueur, familier, ParticleTypes.FLAME, portee);
		for (LivingEntity cible : devant(joueur, familier, portee)) {
			blesser(familier, cible, 4 * p);
			cible.igniteForSeconds(3 + p);
		}
		son(familier, SoundEvents.BLAZE_SHOOT, 0.6F);
	}

	/** Boost : force et vitesse pour le duo, faiblesse pour les monstres. */
	private static void hurlement(ServerPlayer joueur, Familier familier, float p) {
		int duree = Math.round(160 * p);
		for (LivingEntity allie : List.of(joueur, familier)) {
			allie.addEffect(new MobEffectInstance(MobEffects.STRENGTH, duree));
			allie.addEffect(new MobEffectInstance(MobEffects.SPEED, duree));
		}
		for (LivingEntity cible : autour(joueur, familier, 6 + 2 * p)) {
			cible.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duree));
			cible.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, duree));
		}
		Gestion.particules(familier, ParticleTypes.SNOWFLAKE, 40);
		son(familier, SoundEvents.RAVAGER_ROAR, 1.3F);
	}

	/** Attaque et déplacement : repousse les monstres et propulse le joueur vers le haut. */
	private static void bourrasque(ServerPlayer joueur, Familier familier, float p) {
		for (LivingEntity cible : autour(joueur, familier, 4 + p)) {
			blesser(familier, cible, 2 * p);
			repousser(joueur, cible, 0.8 + 0.4 * p, 0.45);
		}
		LivingEntity lance = joueur.getVehicle() == familier ? familier : joueur;
		Vec3 regard = joueur.getLookAngle();
		lance.setDeltaMovement(regard.x * 0.6, 0.75 + 0.15 * p, regard.z * 0.6);
		lance.needsSync = true;
		joueur.connection.send(new ClientboundSetEntityMotionPacket(lance));
		Gestion.particules(joueur, ParticleTypes.CLOUD, 40);
		son(familier, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F);
	}

	/** Attaque : vague qui blesse, repousse, et éteint le joueur. */
	private static void vague(ServerPlayer joueur, Familier familier, float p) {
		joueur.clearFire();
		for (LivingEntity cible : autour(joueur, familier, 4 + 1.5 * p)) {
			blesser(familier, cible, 4 * p);
			cible.clearFire();
			repousser(joueur, cible, 0.9, 0.3);
			cible.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
		}
		Gestion.particules(joueur, ParticleTypes.SPLASH, 120);
		Gestion.particules(familier, ParticleTypes.SPLASH, 80);
		son(familier, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0.8F);
	}

	/** Boost : soigne le duo et brûle les monstres proches. */
	private static void renaissance(ServerPlayer joueur, Familier familier, float p) {
		joueur.heal(5 * p);
		familier.heal(8 * p);
		for (LivingEntity cible : autour(joueur, familier, 5)) {
			blesser(familier, cible, 2 * p);
			cible.igniteForSeconds(4);
		}
		Gestion.particules(joueur, ParticleTypes.FLAME, 50);
		Gestion.particules(joueur, ParticleTypes.HEART, 6);
		son(familier, SoundEvents.FIRECHARGE_USE, 1.2F);
	}

	/** Boost : invisibilité, et les monstres perdent ta trace. */
	private static void illusion(ServerPlayer joueur, Familier familier, float p) {
		joueur.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, Math.round(120 * p), 0, false, false, true));
		for (LivingEntity cible : autour(joueur, familier, 16)) {
			if (cible instanceof Mob monstre) {
				monstre.setTarget(null);
				monstre.getNavigation().stop();
			}
		}
		Gestion.particules(joueur, ParticleTypes.SOUL_FIRE_FLAME, 40);
		son(familier, SoundEvents.ILLUSIONER_CAST_SPELL, 1.2F);
	}

	/** Attaque : pétrifie et empoisonne ce qui se trouve devant. */
	private static void regard(ServerLevel monde, ServerPlayer joueur, Familier familier, float p) {
		double portee = 6 + 2 * p;
		int duree = Math.round(60 * p);
		cone(monde, joueur, familier, ParticleTypes.WITCH, portee);
		for (LivingEntity cible : devant(joueur, familier, portee)) {
			cible.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, duree, 9));
			cible.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duree, 9));
			cible.addEffect(new MobEffectInstance(MobEffects.POISON, duree + 40, 1));
			blesser(familier, cible, p);
		}
		son(familier, SoundEvents.SPIDER_AMBIENT, 0.5F);
	}

	/** Boost : grosse protection temporaire pour le duo. */
	private static void carapace(ServerPlayer joueur, Familier familier, float p) {
		int duree = Math.round(160 * p);
		for (LivingEntity allie : List.of(joueur, familier)) {
			allie.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, duree, 1));
			allie.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, duree, Math.round(p)));
		}
		Gestion.particules(joueur, ParticleTypes.ENCHANT, 60);
		son(familier, SoundEvents.ANVIL_LAND, 0.7F);
	}

	// --- Outils --------------------------------------------------------------------------------

	/** Jamais un joueur, un animal ou un villageois : seulement les monstres et ceux qui attaquent le duo. */
	private static Predicate<LivingEntity> ennemi(ServerPlayer joueur, Familier familier) {
		return cible -> cible.isAlive() && !(cible instanceof Familier) && cible instanceof Mob mob
				&& (cible instanceof Enemy || mob.getTarget() == joueur || mob.getTarget() == familier
						|| familier.getTarget() == cible);
	}

	private static List<LivingEntity> autour(ServerPlayer joueur, Familier familier, double rayon) {
		Predicate<LivingEntity> ennemi = ennemi(joueur, familier);
		return joueur.level().getEntitiesOfClass(LivingEntity.class, joueur.getBoundingBox().inflate(rayon),
				cible -> ennemi.test(cible) && cible.distanceToSqr(joueur) <= rayon * rayon);
	}

	private static List<LivingEntity> devant(ServerPlayer joueur, Familier familier, double portee) {
		Predicate<LivingEntity> ennemi = ennemi(joueur, familier);
		Vec3 origine = origine(joueur, familier);
		Vec3 regard = joueur.getLookAngle();
		return joueur.level().getEntitiesOfClass(LivingEntity.class,
				joueur.getBoundingBox().inflate(portee + 3), cible -> {
					Vec3 vers = cible.getBoundingBox().getCenter().subtract(origine);
					double distance = vers.length();
					return ennemi.test(cible) && distance <= portee + 1
							&& (distance < 1.5 || vers.scale(1 / distance).dot(regard) > 0.75)
							&& joueur.hasLineOfSight(cible);
				});
	}

	/** Près des yeux du joueur, pour que la visée soit juste même si le familier est derrière. */
	private static Vec3 origine(ServerPlayer joueur, Familier familier) {
		return joueur.getEyePosition().add(0, -0.3, 0);
	}

	private static void cone(ServerLevel monde, ServerPlayer joueur, Familier familier, ParticleOptions type, double portee) {
		Vec3 origine = origine(joueur, familier);
		Vec3 regard = joueur.getLookAngle();
		for (double d = 1; d <= portee; d += 0.4) {
			Vec3 point = origine.add(regard.scale(d));
			double ouverture = d * 0.18;
			monde.sendParticles(type, point.x, point.y, point.z, 5, ouverture, ouverture, ouverture, 0.01);
		}
	}

	private static void blesser(Familier familier, LivingEntity cible, float degats) {
		if (cible.level() instanceof ServerLevel monde) {
			float bonus = (float) Gestion.lirePalier(familier).multiplicateurDegats();
			cible.hurtServer(monde, familier.damageSources().mobAttack(familier), degats * bonus);
		}
	}

	private static void repousser(ServerPlayer joueur, LivingEntity cible, double force, double hauteur) {
		Vec3 sens = cible.position().subtract(joueur.position()).multiply(1, 0, 1);
		sens = sens.lengthSqr() < 0.01 ? joueur.getLookAngle() : sens.normalize();
		cible.push(sens.x * force, hauteur, sens.z * force);
		cible.needsSync = true;
	}

	private static void son(Familier familier, SoundEvent son, float hauteur) {
		familier.level().playSound(null, familier.blockPosition(), son, SoundSource.PLAYERS, 0.9F, hauteur);
	}
}
