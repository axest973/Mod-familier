package fr.familiersmythiques;

import java.util.function.Consumer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Toute la progression, enregistrée sur le joueur et non sur la créature : ni la mort du joueur,
 * ni celle du familier ne peut la faire perdre. Les dates sont en ticks de jeu.
 */
public record Donnees(String idEspece, boolean eclos, int xp, int affection, float vie, String nom,
		boolean invoque, boolean assis, boolean combat, long reposJusqua, long competencePrete,
		long prochainRepas, long prochaineCaresse) {
	public static final Codec<Donnees> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.STRING.fieldOf("espece").forGetter(Donnees::idEspece),
			Codec.BOOL.optionalFieldOf("eclos", false).forGetter(Donnees::eclos),
			Codec.INT.optionalFieldOf("xp", 0).forGetter(Donnees::xp),
			Codec.INT.optionalFieldOf("affection", 0).forGetter(Donnees::affection),
			Codec.FLOAT.optionalFieldOf("vie", 0F).forGetter(Donnees::vie),
			Codec.STRING.optionalFieldOf("nom", "").forGetter(Donnees::nom),
			Codec.BOOL.optionalFieldOf("invoque", false).forGetter(Donnees::invoque),
			Codec.BOOL.optionalFieldOf("assis", false).forGetter(Donnees::assis),
			Codec.BOOL.optionalFieldOf("combat", true).forGetter(Donnees::combat),
			Codec.LONG.optionalFieldOf("repos_jusqua", 0L).forGetter(Donnees::reposJusqua),
			Codec.LONG.optionalFieldOf("competence_prete", 0L).forGetter(Donnees::competencePrete),
			Codec.LONG.optionalFieldOf("prochain_repas", 0L).forGetter(Donnees::prochainRepas),
			Codec.LONG.optionalFieldOf("prochaine_caresse", 0L).forGetter(Donnees::prochaineCaresse)
	).apply(i, Donnees::new));

	public static Donnees nouvelles(Espece espece) {
		return new Donnees(espece.id(), false, 0, 0, 0, "", false, false, true, 0, 0, 0, 0);
	}

	public Espece espece() {
		Espece espece = Espece.depuis(this.idEspece);
		return espece == null ? Espece.DRAGON : espece;
	}

	public Stade stade() {
		return Stade.pour(this.xp);
	}

	public Affection palier() {
		return Affection.pour(this.affection);
	}

	public int rechargeTicks() {
		return Math.round(espece().recharge * 20 * palier().multiplicateurRecharge());
	}

	/** Copie modifiable, pour ne changer que quelques valeurs. */
	public static final class Brouillon {
		public boolean eclos;
		public int xp;
		public int affection;
		public float vie;
		public String nom;
		public boolean invoque;
		public boolean assis;
		public boolean combat;
		public long reposJusqua;
		public long competencePrete;
		public long prochainRepas;
		public long prochaineCaresse;
	}

	public Donnees avec(Consumer<Brouillon> changement) {
		Brouillon b = new Brouillon();
		b.eclos = this.eclos;
		b.xp = this.xp;
		b.affection = this.affection;
		b.vie = this.vie;
		b.nom = this.nom;
		b.invoque = this.invoque;
		b.assis = this.assis;
		b.combat = this.combat;
		b.reposJusqua = this.reposJusqua;
		b.competencePrete = this.competencePrete;
		b.prochainRepas = this.prochainRepas;
		b.prochaineCaresse = this.prochaineCaresse;
		changement.accept(b);
		return new Donnees(this.idEspece, b.eclos, b.xp, b.affection, b.vie, b.nom, b.invoque, b.assis, b.combat,
				b.reposJusqua, b.competencePrete, b.prochainRepas, b.prochaineCaresse);
	}
}
