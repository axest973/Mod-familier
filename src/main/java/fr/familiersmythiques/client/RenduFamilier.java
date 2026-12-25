package fr.familiersmythiques.client;

import java.util.EnumMap;
import java.util.Map;

import fr.familiersmythiques.Espece;
import fr.familiersmythiques.FamiliersMythiques;
import fr.familiersmythiques.Familier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class RenduFamilier extends MobRenderer<Familier, EtatFamilier, ModeleFamilier> {
	static final Map<Espece, ModelLayerLocation> COUCHES = new EnumMap<>(Espece.class);

	static {
		for (Espece espece : Espece.values()) {
			COUCHES.put(espece, new ModelLayerLocation(FamiliersMythiques.id(espece.id()), "main"));
		}
	}

	private final Identifier texture;

	public RenduFamilier(EntityRendererProvider.Context contexte, Espece espece) {
		super(contexte, new ModeleFamilier(contexte.bakeLayer(COUCHES.get(espece))), espece.largeur * 0.5F);
		this.texture = FamiliersMythiques.id("textures/entity/" + espece.id() + ".png");
	}

	@Override
	public EtatFamilier createRenderState() {
		return new EtatFamilier();
	}

	@Override
	public void extractRenderState(Familier familier, EtatFamilier etat, float partiel) {
		super.extractRenderState(familier, etat, partiel);
		etat.assis = familier.isInSittingPose();
		etat.enLAir = !familier.onGround() && !familier.isInWater() && familier.isVehicle();
		etat.attaque = familier.getAttackAnim(partiel);
	}

	@Override
	public Identifier getTextureLocation(EtatFamilier etat) {
		return this.texture;
	}
}
