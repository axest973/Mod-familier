package fr.familiersmythiques.client;

import fr.familiersmythiques.Affection;
import fr.familiersmythiques.Contenu;
import fr.familiersmythiques.Donnees;
import fr.familiersmythiques.Espece;
import fr.familiersmythiques.Familier;
import fr.familiersmythiques.Reseau;
import fr.familiersmythiques.Stade;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Fiche du familier : état, croissance, affection, compétences et ordres. */
public class EcranFamilier extends Screen {
	private static final int LARGEUR = 300;
	private static final int HAUTEUR = 226;

	private EditBox nom;
	private Button appeler;
	private Button rester;
	private Button combat;
	private Button caresser;
	private Button competence;

	public EcranFamilier() {
		super(Component.translatable("ecran.familiers_mythiques.fiche"));
	}

	private static Component texte(String cle, Object... valeurs) {
		return Component.translatable("ecran.familiers_mythiques." + cle, valeurs);
	}

	private int gauche() {
		return (this.width - LARGEUR) / 2;
	}

	private int haut() {
		return Math.max(2, (this.height - HAUTEUR) / 2);
	}

	@Override
	protected void init() {
		Donnees donnees = FamiliersClient.donnees(this.minecraft);
		int x = gauche() + 6;
		int y = haut();
		this.nom = new EditBox(this.font, gauche() + 92, y + 6, 202, 14, texte("nom"));
		this.nom.setMaxLength(24);
		if (donnees != null) {
			this.nom.setValue(donnees.nom());
			this.nom.setHint(Component.translatable(donnees.espece().cle("nom")));
		}
		this.addRenderableWidget(this.nom);
		int largeur = 94;
		int bas = y + HAUTEUR - 46;
		this.appeler = bouton(x, bas, largeur, Reseau.Ordre.APPELER);
		this.rester = bouton(x + largeur + 3, bas, largeur, Reseau.Ordre.RESTER);
		this.combat = bouton(x + 2 * (largeur + 3), bas, largeur, Reseau.Ordre.COMBAT);
		this.caresser = bouton(x, bas + 21, largeur, Reseau.Ordre.CARESSER);
		this.competence = bouton(x + largeur + 3, bas + 21, 2 * largeur + 3, Reseau.Ordre.COMPETENCE);
		rafraichir();
	}

	private Button bouton(int x, int y, int largeur, Reseau.Ordre ordre) {
		return this.addRenderableWidget(Button.builder(Component.empty(), b -> FamiliersClient.envoyer(ordre))
				.bounds(x, y, largeur, 19).build());
	}

	@Override
	public void tick() {
		super.tick();
		rafraichir();
	}

	private void rafraichir() {
		Donnees donnees = FamiliersClient.donnees(this.minecraft);
		if (donnees == null) {
			return;
		}
		long repos = FamiliersClient.restant(this.minecraft, donnees.reposJusqua());
		this.appeler.setMessage(!donnees.eclos() ? texte("eclore") : donnees.invoque() ? texte("ranger")
				: repos > 0 ? texte("repos", repos) : texte("appeler"));
		this.appeler.active = donnees.invoque() || repos == 0;
		this.rester.setMessage(texte(donnees.assis() ? "suivre" : "rester"));
		this.rester.active = donnees.invoque();
		this.combat.setMessage(texte(donnees.combat() ? "combat_oui" : "combat_non"));
		long caresse = FamiliersClient.restant(this.minecraft, donnees.prochaineCaresse());
		this.caresser.setMessage(caresse > 0 ? texte("caresser").copy().append(" (" + caresse + " s)") : texte("caresser"));
		this.caresser.active = donnees.invoque() && caresse == 0;
		long recharge = FamiliersClient.restant(this.minecraft, donnees.competencePrete());
		this.competence.setMessage(Component.translatable(donnees.espece().cle("actif"))
				.append(recharge > 0 ? " (" + recharge + " s)" : ""));
		this.competence.active = donnees.invoque() && recharge == 0;
	}

	@Override
	public void onClose() {
		Donnees donnees = FamiliersClient.donnees(this.minecraft);
		if (donnees != null && !donnees.nom().equals(this.nom.getValue().strip())) {
			ClientPlayNetworking.send(new Reseau.Renommer(this.nom.getValue()));
		}
		super.onClose();
	}

	/** Le jeu continue : les temps de recharge restent à jour. */
	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphiques, int sourisX, int sourisY, float partiel) {
		super.extractBackground(graphiques, sourisX, sourisY, partiel);
		int x = gauche();
		int y = haut();
		graphiques.fill(x, y, x + LARGEUR, y + HAUTEUR, 0xE0181822);
		graphiques.outline(x, y, LARGEUR, HAUTEUR, 0xFF6A5A34);
		graphiques.fill(x + 6, y + 6, x + 86, y + 90, 0xFF0C0C12);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphiques, int sourisX, int sourisY, float partiel) {
		super.extractRenderState(graphiques, sourisX, sourisY, partiel);
		Donnees donnees = FamiliersClient.donnees(this.minecraft);
		if (donnees == null) {
			return;
		}
		Espece espece = donnees.espece();
		int x = gauche();
		int y = haut();
		Familier familier = FamiliersClient.familier(this.minecraft);
		if (familier != null) {
			int taille = Math.round(30 / (0.4F + 0.6F * familier.getScale()));
			InventoryScreen.extractEntityInInventoryFollowsMouse(graphiques, x + 6, y + 6, x + 86, y + 90,
					taille, 0.0625F, sourisX, sourisY, familier);
		} else {
			graphiques.pose().pushMatrix();
			graphiques.pose().translate(x + 22, y + 24);
			graphiques.pose().scale(3, 3);
			graphiques.item(new ItemStack(Contenu.OEUFS.get(espece)), 0, 0);
			graphiques.pose().popMatrix();
		}

		int cx = x + 92;
		int cy = y + 25;
		int barre = 202;
		if (familier != null) {
			ligne(graphiques, texte("vie", Math.round(familier.getHealth()), Math.round(familier.getMaxHealth())), cx, cy);
			FamiliersClient.barre(graphiques, cx, cy + 9, barre, familier.getHealth() / familier.getMaxHealth(), 0xFFE0484E);
		} else {
			long repos = FamiliersClient.restant(this.minecraft, donnees.reposJusqua());
			ligne(graphiques, repos > 0 ? texte("repos", repos) : texte("dans_oeuf"), cx, cy);
			FamiliersClient.barre(graphiques, cx, cy + 9, barre, 0, 0xFFE0484E);
		}
		cy += 18;
		Stade stade = donnees.stade();
		ligne(graphiques, texte("croissance", Component.translatable(stade.cle())), cx, cy);
		compte(graphiques, stade.suivant() < 0 ? "" : donnees.xp() + " / " + stade.suivant(), cx + barre, cy);
		FamiliersClient.barre(graphiques, cx, cy + 9, barre, FamiliersClient.progres(donnees), espece.couleur);
		cy += 18;
		Affection palier = donnees.palier();
		int suivant = palier.suivant();
		ligne(graphiques, texte("affection", Component.translatable(palier.cle("nom"))), cx, cy);
		compte(graphiques, suivant < 0 ? "" : donnees.affection() + " / " + suivant, cx + barre, cy);
		FamiliersClient.barre(graphiques, cx, cy + 9, barre, suivant < 0 ? 1
				: (float) (donnees.affection() - palier.points) / (suivant - palier.points), 0xFFFF7FB0);
		Component bonus = suivant < 0 ? texte("palier_max")
				: texte("prochain", Component.translatable(Affection.values()[palier.ordinal() + 1].cle("bonus")));
		for (var ligne : this.font.split(bonus, barre)) {
			graphiques.text(this.font, ligne, cx, cy + 16, 0xFFB8B8C8, true);
			cy += 9;
		}

		int bas = EcranChoix.details(graphiques, espece, x + 8, y + 95, LARGEUR - 16);
		Component monture = Component.translatable(espece.cle("monture"));
		graphiques.text(this.font, stade == Stade.ADULTE ? monture : texte("monture_verrou", monture), x + 8, bas,
				stade == Stade.ADULTE ? 0xFF9AD8FF : 0xFF8888A0, true);
	}

	private void ligne(GuiGraphicsExtractor graphiques, Component texte, int x, int y) {
		graphiques.text(this.font, texte, x, y, 0xFFFFFFFF, true);
	}

	private void compte(GuiGraphicsExtractor graphiques, String texte, int droite, int y) {
		graphiques.text(this.font, texte, droite - this.font.width(texte), y, 0xFFB8B8C8, true);
	}
}
