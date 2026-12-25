package fr.familiersmythiques;

/** Croissance : nourrir et combattre donnent de l'expérience. Adulte = monture. */
public enum Stade {
	BEBE(0, 0.35, 0.5, 1),
	JEUNE(120, 0.65, 0.75, 1.5F),
	ADULTE(400, 1, 1, 2);

	public final int xp;
	public final double taille;
	/** Part de la vie et des dégâts adultes. */
	public final double force;
	/** Multiplie les effets de la compétence active. */
	public final float puissance;

	Stade(int xp, double taille, double force, float puissance) {
		this.xp = xp;
		this.taille = taille;
		this.force = force;
		this.puissance = puissance;
	}

	public String cle() {
		return "stade." + FamiliersMythiques.MOD_ID + "." + name().toLowerCase(java.util.Locale.ROOT);
	}

	public static Stade pour(int xp) {
		return xp >= ADULTE.xp ? ADULTE : xp >= JEUNE.xp ? JEUNE : BEBE;
	}

	/** Expérience du stade suivant, ou -1 si adulte. */
	public int suivant() {
		return this == ADULTE ? -1 : values()[ordinal() + 1].xp;
	}
}
