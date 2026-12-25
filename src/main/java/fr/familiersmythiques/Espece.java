package fr.familiersmythiques;

import java.util.Locale;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/** Tout l'équilibrage propre à chaque familier est dans ce tableau. Valeurs à l'âge adulte. */
public enum Espece {
	//      milieu          vie dégâts vitesse  largeur hauteur selle  recharge(s) couleur    sons
	DRAGON (Milieu.AIR,      50, 8,    0.28,    1.4F,   1.6F,   1.45F, 15,         0xFFD9482B, "ender_dragon"),
	FENRIR (Milieu.TERRE,    45, 9,    0.38,    1.2F,   1.5F,   1.35F, 40,         0xFF8FB3D9, "fox"),
	GRIFFON(Milieu.AIR,      40, 7,    0.30,    1.3F,   1.6F,   1.45F, 12,         0xFFE0B04A, "phantom"),
	KELPIE (Milieu.EAU,      42, 6,    0.32,    1.3F,   1.6F,   1.40F, 20,         0xFF2FA58F, "horse"),
	PHENIX (Milieu.AIR,      34, 6,    0.27,    1.2F,   1.5F,   1.30F, 60,         0xFFFF9A2E, "parrot"),
	KITSUNE(Milieu.TERRE,    36, 7,    0.36,    1.1F,   1.4F,   1.25F, 45,         0xFFF2F2FF, "fox"),
	BASILIC(Milieu.TERRE,    46, 8,    0.30,    1.3F,   1.2F,   0.95F, 30,         0xFF6FA83A, "spider"),
	TORTUE (Milieu.EAU,      70, 5,    0.24,    1.5F,   1.3F,   1.15F, 50,         0xFF3F5F6B, "turtle");

	public enum Milieu { TERRE, AIR, EAU }

	public final Milieu milieu;
	public final double vie;
	public final double degats;
	public final double vitesse;
	public final float largeur;
	public final float hauteur;
	public final float selle;
	public final int recharge;
	public final int couleur;
	private final String sons;
	public final TagKey<Item> nourriture;

	Espece(Milieu milieu, double vie, double degats, double vitesse, float largeur, float hauteur, float selle,
			int recharge, int couleur, String sons) {
		this.milieu = milieu;
		this.vie = vie;
		this.degats = degats;
		this.vitesse = vitesse;
		this.largeur = largeur;
		this.hauteur = hauteur;
		this.selle = selle;
		this.recharge = recharge;
		this.couleur = couleur;
		this.sons = sons;
		this.nourriture = TagKey.create(Registries.ITEM, FamiliersMythiques.id("nourriture/" + id()));
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	/** Clé de traduction : espece.familiers_mythiques.dragon.nom, .actif, .passif... */
	public String cle(String suffixe) {
		return "espece." + FamiliersMythiques.MOD_ID + "." + id() + "." + suffixe;
	}

	public @Nullable SoundEvent son(String type) {
		String nom = type.equals("ambient") && this == TORTUE ? "ambient_land" : type;
		return BuiltInRegistries.SOUND_EVENT.getValue(
				Identifier.withDefaultNamespace("entity." + this.sons + "." + nom));
	}

	public static @Nullable Espece depuis(String id) {
		for (Espece espece : values()) {
			if (espece.id().equals(id)) {
				return espece;
			}
		}
		return null;
	}
}
