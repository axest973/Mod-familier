package fr.familiersmythiques.client;

import fr.familiersmythiques.Espece;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Fichier généré par tools/generer_ressources.py : ne pas modifier à la main. */
final class Formes {
	private Formes() {
	}

	static LayerDefinition creer(Espece espece) {
		return switch (espece) {
			case DRAGON -> dragon();
			case FENRIR -> fenrir();
			case GRIFFON -> griffon();
			case KELPIE -> kelpie();
			case PHENIX -> phenix();
			case KITSUNE -> kitsune();
			case BASILIC -> basilic();
			case TORTUE -> tortue();
		};
	}

	private static LayerDefinition dragon() {
		MeshDefinition maillage = new MeshDefinition();
		PartDefinition racine = maillage.getRoot();
		racine.addOrReplaceChild("corps", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, -5.0F, -9.0F, 10.0F, 10.0F, 18.0F)
				.texOffs(56, 0).addBox(-4.0F, 5.0F, -8.0F, 8.0F, 1.0F, 16.0F)
				.texOffs(100, 86).addBox(-1.0F, -7.0F, -6.0F, 2.0F, 2.0F, 3.0F)
				.texOffs(110, 86).addBox(-1.0F, -7.0F, 0.0F, 2.0F, 2.0F, 3.0F)
				.texOffs(0, 93).addBox(-1.0F, -7.0F, 5.0F, 2.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("cou", CubeListBuilder.create()
				.texOffs(32, 28).addBox(-3.0F, -3.0F, -8.0F, 6.0F, 6.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 6.0F, -8.0F, -0.5F, 0.0F, 0.0F));
		racine.addOrReplaceChild("tete", CubeListBuilder.create()
				.texOffs(62, 28).addBox(-4.0F, -5.0F, -6.0F, 8.0F, 7.0F, 8.0F)
				.texOffs(92, 74).addBox(-3.0F, -2.0F, -12.0F, 6.0F, 4.0F, 6.0F)
				.texOffs(116, 74).addBox(-4.0F, -9.0F, 0.0F, 2.0F, 5.0F, 2.0F)
				.texOffs(0, 86).addBox(2.0F, -9.0F, 0.0F, 2.0F, 5.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 1.0F, -14.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition queue = racine.addOrReplaceChild("queue", CubeListBuilder.create()
				.texOffs(0, 28).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 10.0F),
				PartPose.offsetAndRotation(0.0F, 6.0F, 8.0F, -0.15F, 0.0F, 0.0F));
		queue.addOrReplaceChild("queue2", CubeListBuilder.create()
				.texOffs(56, 59).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 10.0F)
				.texOffs(80, 86).addBox(-3.0F, -1.0F, 9.0F, 6.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 10.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_gauche", CubeListBuilder.create()
				.texOffs(94, 28).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(8, 86).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(4.0F, 11.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_droite", CubeListBuilder.create()
				.texOffs(110, 28).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(26, 86).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(-4.0F, 11.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_gauche", CubeListBuilder.create()
				.texOffs(0, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(44, 86).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(4.0F, 11.0F, 6.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_droite", CubeListBuilder.create()
				.texOffs(16, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(62, 86).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(-4.0F, 11.0F, 6.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition aile_gauche = racine.addOrReplaceChild("aile_gauche", CubeListBuilder.create()
				.texOffs(10, 93).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 3.0F)
				.texOffs(32, 44).addBox(0.0F, 0.0F, 2.0F, 14.0F, 1.0F, 14.0F),
				PartPose.offsetAndRotation(5.0F, 4.0F, -5.0F, 0.0F, 0.0F, 0.0F));
		aile_gauche.addOrReplaceChild("bout_gauche", CubeListBuilder.create()
				.texOffs(78, 93).addBox(0.0F, -1.0F, -1.0F, 12.0F, 1.0F, 2.0F)
				.texOffs(0, 74).addBox(0.0F, 0.0F, 1.0F, 12.0F, 1.0F, 11.0F),
				PartPose.offsetAndRotation(14.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition aile_droite = racine.addOrReplaceChild("aile_droite", CubeListBuilder.create()
				.texOffs(44, 93).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 3.0F)
				.texOffs(0, 59).addBox(-14.0F, 0.0F, 2.0F, 14.0F, 1.0F, 14.0F),
				PartPose.offsetAndRotation(-5.0F, 4.0F, -5.0F, 0.0F, 0.0F, 0.0F));
		aile_droite.addOrReplaceChild("bout_droit", CubeListBuilder.create()
				.texOffs(0, 98).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 1.0F, 2.0F)
				.texOffs(46, 74).addBox(-12.0F, 0.0F, 1.0F, 12.0F, 1.0F, 11.0F),
				PartPose.offsetAndRotation(-14.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(maillage, 128, 128);
	}

	private static LayerDefinition fenrir() {
		MeshDefinition maillage = new MeshDefinition();
		PartDefinition racine = maillage.getRoot();
		racine.addOrReplaceChild("corps", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, -5.0F, -10.0F, 10.0F, 10.0F, 9.0F)
				.texOffs(38, 0).addBox(-4.0F, -4.0F, -1.0F, 8.0F, 8.0F, 11.0F)
				.texOffs(78, 19).addBox(-6.0F, -6.0F, -9.0F, 12.0F, 7.0F, 6.0F),
				PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("tete", CubeListBuilder.create()
				.texOffs(76, 0).addBox(-4.0F, -5.0F, -6.0F, 8.0F, 8.0F, 7.0F)
				.texOffs(0, 34).addBox(-2.0F, -1.0F, -11.0F, 4.0F, 4.0F, 5.0F)
				.texOffs(108, 34).addBox(-1.0F, -1.5F, -11.5F, 2.0F, 1.0F, 1.0F)
				.texOffs(18, 34).addBox(-4.0F, -9.0F, -2.0F, 3.0F, 5.0F, 2.0F)
				.texOffs(28, 34).addBox(1.0F, -9.0F, -2.0F, 3.0F, 5.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 3.0F, -10.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("queue", CubeListBuilder.create()
				.texOffs(0, 19).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 11.0F)
				.texOffs(38, 34).addBox(-1.5F, -1.5F, 11.0F, 3.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 5.0F, 9.0F, 0.45F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_gauche", CubeListBuilder.create()
				.texOffs(30, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F)
				.texOffs(52, 34).addBox(-1.5F, 11.0F, -2.0F, 3.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(3.2F, 11.0F, -7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_droite", CubeListBuilder.create()
				.texOffs(42, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F)
				.texOffs(66, 34).addBox(-1.5F, 11.0F, -2.0F, 3.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(-3.2F, 11.0F, -7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_gauche", CubeListBuilder.create()
				.texOffs(54, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F)
				.texOffs(80, 34).addBox(-1.5F, 11.0F, -2.0F, 3.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(3.2F, 11.0F, 7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_droite", CubeListBuilder.create()
				.texOffs(66, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F)
				.texOffs(94, 34).addBox(-1.5F, 11.0F, -2.0F, 3.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(-3.2F, 11.0F, 7.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(maillage, 128, 128);
	}

	private static LayerDefinition griffon() {
		MeshDefinition maillage = new MeshDefinition();
		PartDefinition racine = maillage.getRoot();
		racine.addOrReplaceChild("corps", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, -5.0F, -9.0F, 10.0F, 10.0F, 9.0F)
				.texOffs(38, 0).addBox(-4.5F, -4.0F, 0.0F, 9.0F, 9.0F, 10.0F),
				PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("cou", CubeListBuilder.create()
				.texOffs(0, 19).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 7.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, 6.0F, -8.0F, -0.6F, 0.0F, 0.0F));
		racine.addOrReplaceChild("tete", CubeListBuilder.create()
				.texOffs(76, 0).addBox(-4.0F, -5.0F, -5.0F, 8.0F, 8.0F, 8.0F)
				.texOffs(104, 48).addBox(-1.5F, -1.0F, -9.0F, 3.0F, 3.0F, 4.0F)
				.texOffs(34, 66).addBox(-1.0F, 2.0F, -9.0F, 2.0F, 2.0F, 2.0F)
				.texOffs(72, 59).addBox(-4.0F, -8.0F, 0.0F, 2.0F, 4.0F, 2.0F)
				.texOffs(80, 59).addBox(2.0F, -8.0F, 0.0F, 2.0F, 4.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("queue", CubeListBuilder.create()
				.texOffs(94, 19).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 12.0F)
				.texOffs(88, 48).addBox(-2.0F, -2.0F, 11.0F, 4.0F, 4.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 5.0F, 9.0F, -0.5F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_gauche", CubeListBuilder.create()
				.texOffs(30, 19).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(0, 59).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(3.5F, 11.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_droite", CubeListBuilder.create()
				.texOffs(46, 19).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(18, 59).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(-3.5F, 11.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_gauche", CubeListBuilder.create()
				.texOffs(62, 19).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(36, 59).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(3.5F, 11.0F, 7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_droite", CubeListBuilder.create()
				.texOffs(78, 19).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(54, 59).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(-3.5F, 11.0F, 7.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition aile_gauche = racine.addOrReplaceChild("aile_gauche", CubeListBuilder.create()
				.texOffs(88, 59).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 3.0F)
				.texOffs(0, 34).addBox(0.0F, 0.0F, 2.0F, 14.0F, 1.0F, 13.0F),
				PartPose.offsetAndRotation(5.0F, 4.0F, -5.0F, 0.0F, 0.0F, 0.0F));
		aile_gauche.addOrReplaceChild("bout_gauche", CubeListBuilder.create()
				.texOffs(42, 66).addBox(0.0F, -1.0F, -1.0F, 12.0F, 1.0F, 2.0F)
				.texOffs(0, 48).addBox(0.0F, 0.0F, 1.0F, 12.0F, 1.0F, 10.0F),
				PartPose.offsetAndRotation(14.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition aile_droite = racine.addOrReplaceChild("aile_droite", CubeListBuilder.create()
				.texOffs(0, 66).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 3.0F)
				.texOffs(54, 34).addBox(-14.0F, 0.0F, 2.0F, 14.0F, 1.0F, 13.0F),
				PartPose.offsetAndRotation(-5.0F, 4.0F, -5.0F, 0.0F, 0.0F, 0.0F));
		aile_droite.addOrReplaceChild("bout_droit", CubeListBuilder.create()
				.texOffs(70, 66).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 1.0F, 2.0F)
				.texOffs(44, 48).addBox(-12.0F, 0.0F, 1.0F, 12.0F, 1.0F, 10.0F),
				PartPose.offsetAndRotation(-14.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(maillage, 128, 128);
	}

	private static LayerDefinition kelpie() {
		MeshDefinition maillage = new MeshDefinition();
		PartDefinition racine = maillage.getRoot();
		racine.addOrReplaceChild("corps", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, -5.0F, -10.0F, 10.0F, 10.0F, 20.0F),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("cou", CubeListBuilder.create()
				.texOffs(60, 0).addBox(-2.5F, -11.0F, -4.0F, 5.0F, 13.0F, 7.0F)
				.texOffs(84, 0).addBox(-1.0F, -13.0F, 2.0F, 2.0F, 14.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, 4.0F, -8.0F, 0.45F, 0.0F, 0.0F));
		racine.addOrReplaceChild("tete", CubeListBuilder.create()
				.texOffs(32, 30).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 6.0F, 8.0F)
				.texOffs(88, 30).addBox(-2.5F, -3.0F, -11.0F, 5.0F, 5.0F, 6.0F)
				.texOffs(108, 45).addBox(-3.0F, -8.0F, 1.0F, 2.0F, 4.0F, 1.0F)
				.texOffs(114, 45).addBox(1.0F, -8.0F, 1.0F, 2.0F, 4.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -6.0F, -12.0F, 0.35F, 0.0F, 0.0F));
		racine.addOrReplaceChild("queue", CubeListBuilder.create()
				.texOffs(60, 30).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 10.0F)
				.texOffs(0, 45).addBox(-5.0F, -0.5F, 9.0F, 10.0F, 1.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, 4.0F, 10.0F, -0.6F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_gauche", CubeListBuilder.create()
				.texOffs(94, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(36, 45).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(3.2F, 11.0F, -7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_droite", CubeListBuilder.create()
				.texOffs(110, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(54, 45).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(-3.2F, 11.0F, -7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_gauche", CubeListBuilder.create()
				.texOffs(0, 30).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(72, 45).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(3.2F, 11.0F, 8.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_droite", CubeListBuilder.create()
				.texOffs(16, 30).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
				.texOffs(90, 45).addBox(-2.0F, 11.0F, -2.5F, 4.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(-3.2F, 11.0F, 8.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(maillage, 128, 128);
	}

	private static LayerDefinition phenix() {
		MeshDefinition maillage = new MeshDefinition();
		PartDefinition racine = maillage.getRoot();
		racine.addOrReplaceChild("corps", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, -5.0F, -8.0F, 10.0F, 10.0F, 16.0F)
				.texOffs(0, 26).addBox(-4.0F, 3.0F, -7.0F, 8.0F, 3.0F, 12.0F),
				PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.25F, 0.0F, 0.0F));
		racine.addOrReplaceChild("tete", CubeListBuilder.create()
				.texOffs(52, 0).addBox(-3.5F, -8.0F, -4.0F, 7.0F, 10.0F, 7.0F)
				.texOffs(108, 55).addBox(-1.5F, -5.0F, -8.0F, 3.0F, 3.0F, 4.0F)
				.texOffs(112, 41).addBox(-0.5F, -13.0F, -3.0F, 1.0F, 6.0F, 6.0F),
				PartPose.offsetAndRotation(0.0F, 3.0F, -8.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("queue", CubeListBuilder.create()
				.texOffs(80, 0).addBox(-2.0F, -1.0F, 0.0F, 4.0F, 1.0F, 16.0F)
				.texOffs(0, 66).addBox(-1.0F, -1.5F, 15.0F, 2.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 9.0F, 7.0F, -0.2F, 0.0F, 0.0F));
		racine.addOrReplaceChild("queue_1", CubeListBuilder.create()
				.texOffs(40, 26).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 1.0F, 14.0F),
				PartPose.offsetAndRotation(0.0F, 9.0F, 7.0F, -0.1F, 0.35F, 0.0F));
		racine.addOrReplaceChild("queue_2", CubeListBuilder.create()
				.texOffs(74, 26).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 1.0F, 14.0F),
				PartPose.offsetAndRotation(0.0F, 9.0F, 7.0F, -0.1F, -0.35F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_gauche", CubeListBuilder.create()
				.texOffs(92, 55).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F)
				.texOffs(14, 66).addBox(-1.5F, 8.0F, -4.0F, 3.0F, 1.0F, 5.0F),
				PartPose.offsetAndRotation(3.0F, 15.0F, 1.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_droite", CubeListBuilder.create()
				.texOffs(100, 55).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F)
				.texOffs(30, 66).addBox(-1.5F, 8.0F, -4.0F, 3.0F, 1.0F, 5.0F),
				PartPose.offsetAndRotation(-3.0F, 15.0F, 1.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition aile_gauche = racine.addOrReplaceChild("aile_gauche", CubeListBuilder.create()
				.texOffs(46, 66).addBox(0.0F, -1.0F, -1.0F, 15.0F, 2.0F, 3.0F)
				.texOffs(0, 41).addBox(0.0F, 0.0F, 2.0F, 15.0F, 1.0F, 13.0F),
				PartPose.offsetAndRotation(5.0F, 6.0F, -5.0F, 0.0F, 0.0F, 0.0F));
		aile_gauche.addOrReplaceChild("bout_gauche", CubeListBuilder.create()
				.texOffs(0, 73).addBox(0.0F, -1.0F, -1.0F, 13.0F, 1.0F, 2.0F)
				.texOffs(0, 55).addBox(0.0F, 0.0F, 1.0F, 13.0F, 1.0F, 10.0F),
				PartPose.offsetAndRotation(15.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition aile_droite = racine.addOrReplaceChild("aile_droite", CubeListBuilder.create()
				.texOffs(82, 66).addBox(-15.0F, -1.0F, -1.0F, 15.0F, 2.0F, 3.0F)
				.texOffs(56, 41).addBox(-15.0F, 0.0F, 2.0F, 15.0F, 1.0F, 13.0F),
				PartPose.offsetAndRotation(-5.0F, 6.0F, -5.0F, 0.0F, 0.0F, 0.0F));
		aile_droite.addOrReplaceChild("bout_droit", CubeListBuilder.create()
				.texOffs(30, 73).addBox(-13.0F, -1.0F, -1.0F, 13.0F, 1.0F, 2.0F)
				.texOffs(46, 55).addBox(-13.0F, 0.0F, 1.0F, 13.0F, 1.0F, 10.0F),
				PartPose.offsetAndRotation(-15.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(maillage, 128, 128);
	}

	private static LayerDefinition kitsune() {
		MeshDefinition maillage = new MeshDefinition();
		PartDefinition racine = maillage.getRoot();
		racine.addOrReplaceChild("corps", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, -5.0F, -10.0F, 10.0F, 10.0F, 9.0F)
				.texOffs(38, 0).addBox(-4.0F, -4.0F, -1.0F, 8.0F, 8.0F, 11.0F)
				.texOffs(78, 34).addBox(-6.0F, -6.0F, -9.0F, 12.0F, 7.0F, 6.0F),
				PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("tete", CubeListBuilder.create()
				.texOffs(76, 0).addBox(-4.0F, -5.0F, -6.0F, 8.0F, 8.0F, 7.0F)
				.texOffs(0, 49).addBox(-2.0F, -1.0F, -11.0F, 4.0F, 4.0F, 5.0F)
				.texOffs(42, 58).addBox(-1.0F, -1.5F, -11.5F, 2.0F, 1.0F, 1.0F)
				.texOffs(18, 49).addBox(-4.0F, -9.0F, -2.0F, 3.0F, 5.0F, 2.0F)
				.texOffs(28, 49).addBox(1.0F, -9.0F, -2.0F, 3.0F, 5.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 3.0F, -10.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("queue", CubeListBuilder.create()
				.texOffs(0, 19).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 11.0F)
				.texOffs(38, 49).addBox(-1.5F, -1.5F, 11.0F, 3.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 5.0F, 9.0F, 0.298F, -0.76F, 0.0F));
		racine.addOrReplaceChild("queue_1", CubeListBuilder.create()
				.texOffs(30, 19).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 11.0F)
				.texOffs(52, 49).addBox(-1.5F, -1.5F, 11.0F, 3.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 5.0F, 9.0F, 0.374F, -0.38F, 0.0F));
		racine.addOrReplaceChild("queue_2", CubeListBuilder.create()
				.texOffs(60, 19).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 11.0F)
				.texOffs(66, 49).addBox(-1.5F, -1.5F, 11.0F, 3.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 5.0F, 9.0F, 0.45F, 0.0F, 0.0F));
		racine.addOrReplaceChild("queue_3", CubeListBuilder.create()
				.texOffs(90, 19).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 11.0F)
				.texOffs(80, 49).addBox(-1.5F, -1.5F, 11.0F, 3.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 5.0F, 9.0F, 0.374F, 0.38F, 0.0F));
		racine.addOrReplaceChild("queue_4", CubeListBuilder.create()
				.texOffs(0, 34).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 11.0F)
				.texOffs(94, 49).addBox(-1.5F, -1.5F, 11.0F, 3.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 5.0F, 9.0F, 0.298F, 0.76F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_gauche", CubeListBuilder.create()
				.texOffs(30, 34).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F)
				.texOffs(108, 49).addBox(-1.5F, 11.0F, -2.0F, 3.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(3.2F, 11.0F, -7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_droite", CubeListBuilder.create()
				.texOffs(42, 34).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F)
				.texOffs(0, 58).addBox(-1.5F, 11.0F, -2.0F, 3.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(-3.2F, 11.0F, -7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_gauche", CubeListBuilder.create()
				.texOffs(54, 34).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F)
				.texOffs(14, 58).addBox(-1.5F, 11.0F, -2.0F, 3.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(3.2F, 11.0F, 7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_droite", CubeListBuilder.create()
				.texOffs(66, 34).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F)
				.texOffs(28, 58).addBox(-1.5F, 11.0F, -2.0F, 3.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(-3.2F, 11.0F, 7.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(maillage, 128, 128);
	}

	private static LayerDefinition basilic() {
		MeshDefinition maillage = new MeshDefinition();
		PartDefinition racine = maillage.getRoot();
		racine.addOrReplaceChild("corps", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-6.0F, -4.0F, -9.0F, 12.0F, 10.0F, 18.0F)
				.texOffs(74, 28).addBox(-4.0F, -5.0F, -8.0F, 8.0F, 1.0F, 16.0F),
				PartPose.offsetAndRotation(0.0F, 17.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("cou", CubeListBuilder.create()
				.texOffs(38, 28).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 10.0F)
				.texOffs(0, 64).addBox(-3.0F, 4.0F, -8.0F, 6.0F, 1.0F, 8.0F),
				PartPose.offsetAndRotation(0.0F, 15.0F, -8.0F, -0.55F, 0.0F, 0.0F));
		racine.addOrReplaceChild("tete", CubeListBuilder.create()
				.texOffs(0, 47).addBox(-5.0F, -4.0F, -8.0F, 10.0F, 7.0F, 10.0F)
				.texOffs(48, 64).addBox(-4.0F, 2.0F, -8.0F, 8.0F, 1.0F, 6.0F)
				.texOffs(28, 64).addBox(-4.0F, -8.0F, -2.0F, 1.0F, 5.0F, 4.0F)
				.texOffs(70, 47).addBox(0.0F, -9.0F, -3.0F, 1.0F, 6.0F, 5.0F)
				.texOffs(38, 64).addBox(3.0F, -8.0F, -2.0F, 1.0F, 5.0F, 4.0F)
				.texOffs(76, 64).addBox(-3.0F, 3.0F, -7.0F, 1.0F, 2.0F, 1.0F)
				.texOffs(80, 64).addBox(2.0F, 3.0F, -7.0F, 1.0F, 2.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 8.0F, -15.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition queue = racine.addOrReplaceChild("queue", CubeListBuilder.create()
				.texOffs(60, 0).addBox(-5.0F, -4.0F, 0.0F, 10.0F, 9.0F, 12.0F)
				.texOffs(82, 47).addBox(-3.0F, -5.0F, 1.0F, 6.0F, 1.0F, 10.0F),
				PartPose.offsetAndRotation(0.0F, 18.0F, 8.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition queue2 = queue.addOrReplaceChild("queue2", CubeListBuilder.create()
				.texOffs(0, 28).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 7.0F, 12.0F),
				PartPose.offsetAndRotation(0.0F, 1.0F, 12.0F, 0.0F, 0.0F, 0.0F));
		queue2.addOrReplaceChild("queue3", CubeListBuilder.create()
				.texOffs(40, 47).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 5.0F, 11.0F),
				PartPose.offsetAndRotation(0.0F, 1.0F, 12.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(maillage, 128, 128);
	}

	private static LayerDefinition tortue() {
		MeshDefinition maillage = new MeshDefinition();
		PartDefinition racine = maillage.getRoot();
		racine.addOrReplaceChild("corps", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-9.0F, -4.0F, -10.0F, 18.0F, 7.0F, 20.0F)
				.texOffs(0, 27).addBox(-7.0F, -8.0F, -8.0F, 14.0F, 4.0F, 16.0F)
				.texOffs(32, 47).addBox(-4.0F, -10.0F, -5.0F, 8.0F, 2.0F, 10.0F)
				.texOffs(60, 27).addBox(-8.0F, 3.0F, -9.0F, 16.0F, 2.0F, 18.0F),
				PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("tete", CubeListBuilder.create()
				.texOffs(0, 47).addBox(-3.5F, -4.0F, -8.0F, 7.0F, 7.0F, 9.0F)
				.texOffs(58, 73).addBox(-3.0F, 1.0F, -9.0F, 6.0F, 2.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 13.0F, -10.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition queue = racine.addOrReplaceChild("queue", CubeListBuilder.create()
				.texOffs(68, 47).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 9.0F),
				PartPose.offsetAndRotation(0.0F, 15.0F, 9.0F, 0.35F, 0.0F, 0.0F));
		queue.addOrReplaceChild("queue2", CubeListBuilder.create()
				.texOffs(60, 63).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 7.0F)
				.texOffs(44, 73).addBox(-1.5F, -1.5F, 6.0F, 3.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 9.0F, 0.5F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_gauche", CubeListBuilder.create()
				.texOffs(92, 47).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F)
				.texOffs(78, 63).addBox(-2.5F, 5.0F, -3.0F, 5.0F, 2.0F, 6.0F),
				PartPose.offsetAndRotation(7.0F, 17.0F, -7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_avant_droite", CubeListBuilder.create()
				.texOffs(0, 63).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F)
				.texOffs(100, 63).addBox(-2.5F, 5.0F, -3.0F, 5.0F, 2.0F, 6.0F),
				PartPose.offsetAndRotation(-7.0F, 17.0F, -7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_gauche", CubeListBuilder.create()
				.texOffs(20, 63).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F)
				.texOffs(0, 73).addBox(-2.5F, 5.0F, -3.0F, 5.0F, 2.0F, 6.0F),
				PartPose.offsetAndRotation(7.0F, 17.0F, 7.0F, 0.0F, 0.0F, 0.0F));
		racine.addOrReplaceChild("jambe_arriere_droite", CubeListBuilder.create()
				.texOffs(40, 63).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F)
				.texOffs(22, 73).addBox(-2.5F, 5.0F, -3.0F, 5.0F, 2.0F, 6.0F),
				PartPose.offsetAndRotation(-7.0F, 17.0F, 7.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(maillage, 128, 128);
	}
}
