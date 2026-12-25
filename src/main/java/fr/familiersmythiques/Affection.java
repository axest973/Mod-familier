package fr.familiersmythiques;

/** Paliers d'affection. Les bonus se cumulent d'un palier à l'autre. */
public enum Affection {
	INCONNU(0),
	/** Familier : +20 % de vie. */
	COMPLICE(50),
	/** Compétence active : recharge réduite de 15 %. */
	AMI(150),
	/** Familier : +25 % de dégâts, monture 15 % plus rapide. */
	LOYAL(350),
	/** Recharge réduite de 30 %, et +2 coeurs pour le joueur. */
	AME_SOEUR(700);

	public static final int MAX = 1000;
	public final int points;

	Affection(int points) {
		this.points = points;
	}

	public String cle(String suffixe) {
		return "affection." + FamiliersMythiques.MOD_ID + "." + name().toLowerCase(java.util.Locale.ROOT) + "." + suffixe;
	}

	public static Affection pour(int points) {
		Affection resultat = INCONNU;
		for (Affection palier : values()) {
			if (points >= palier.points) {
				resultat = palier;
			}
		}
		return resultat;
	}

	public int suivant() {
		return this == AME_SOEUR ? -1 : values()[ordinal() + 1].points;
	}

	public boolean auMoins(Affection palier) {
		return ordinal() >= palier.ordinal();
	}

	public double multiplicateurVie() {
		return auMoins(COMPLICE) ? 1.2 : 1;
	}

	public double multiplicateurDegats() {
		return auMoins(LOYAL) ? 1.25 : 1;
	}

	public float multiplicateurVitesse() {
		return auMoins(LOYAL) ? 1.15F : 1;
	}

	public float multiplicateurRecharge() {
		return auMoins(AME_SOEUR) ? 0.7F : auMoins(AMI) ? 0.85F : 1;
	}
}
