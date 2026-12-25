package fr.familiersmythiques.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** Animation commune, volontairement simple : chaque partie est animée si l'espèce la possède. */
public class ModeleFamilier extends EntityModel<EtatFamilier> {
	private final ModelPart racine;
	private final ModelPart tete;
	private final @Nullable ModelPart[] jambes = new ModelPart[4];
	private final @Nullable ModelPart aileGauche;
	private final @Nullable ModelPart aileDroite;
	private final @Nullable ModelPart[] queues = new ModelPart[5];

	public ModeleFamilier(ModelPart racine) {
		super(racine);
		this.racine = racine;
		this.tete = racine.getChild("tete");
		String[] noms = {"jambe_avant_gauche", "jambe_avant_droite", "jambe_arriere_gauche", "jambe_arriere_droite"};
		for (int i = 0; i < noms.length; i++) {
			this.jambes[i] = partie(noms[i]);
		}
		this.aileGauche = partie("aile_gauche");
		this.aileDroite = partie("aile_droite");
		for (int i = 0; i < this.queues.length; i++) {
			this.queues[i] = partie(i == 0 ? "queue" : "queue_" + i);
		}
	}

	private @Nullable ModelPart partie(String nom) {
		return this.racine.hasChild(nom) ? this.racine.getChild(nom) : null;
	}

	@Override
	public void setupAnim(EtatFamilier etat) {
		super.setupAnim(etat);
		this.tete.xRot += etat.xRot * Mth.DEG_TO_RAD * 0.7F + Mth.sin(etat.attaque * Mth.PI) * 0.6F;
		this.tete.yRot += Mth.clamp(etat.yRot, -60, 60) * Mth.DEG_TO_RAD;

		for (int i = 0; i < 4; i++) {
			ModelPart jambe = this.jambes[i];
			if (jambe == null) {
				continue;
			}
			if (etat.enLAir) {
				jambe.xRot += i < 2 ? 0.6F : 0.9F;
			} else if (etat.assis) {
				jambe.xRot += i < 2 ? -0.35F : -1.35F;
			} else {
				float phase = i == 0 || i == 3 ? 0 : Mth.PI;
				jambe.xRot += Mth.cos(etat.walkAnimationPos * 0.6F + phase) * 0.9F * etat.walkAnimationSpeed;
			}
		}
		if (this.aileGauche != null && this.aileDroite != null) {
			// En vol, les ailes battent. Au sol, elles sont repliées le long du corps.
			float battement = etat.enLAir ? Mth.sin(etat.ageInTicks * 0.45F) * 0.55F : 0;
			float replie = etat.enLAir ? 0 : 1.15F;
			float leve = etat.enLAir ? battement : -0.55F + Mth.sin(etat.ageInTicks * 0.08F) * 0.03F;
			this.aileGauche.zRot += leve;
			this.aileDroite.zRot -= leve;
			this.aileGauche.yRot -= replie;
			this.aileDroite.yRot += replie;
		}
		for (int i = 0; i < this.queues.length; i++) {
			if (this.queues[i] != null) {
				this.queues[i].yRot += Mth.sin(etat.ageInTicks * 0.12F + i) * 0.14F;
				this.queues[i].xRot -= Mth.cos(etat.ageInTicks * 0.09F + i) * 0.05F;
			}
		}
		if (etat.assis) {
			this.racine.y += 3;
		}
	}
}
