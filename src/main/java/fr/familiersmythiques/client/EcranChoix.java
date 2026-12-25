package fr.familiersmythiques.client;

import fr.familiersmythiques.Contenu;
import fr.familiersmythiques.Espece;
import fr.familiersmythiques.Reseau;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Premier écran du mod : huit oeufs, un seul choix. */
public class EcranChoix extends Screen {
	private static final int LARGEUR_CARTE = 72;
	private static final int HAUTEUR_CARTE = 36;
	private static final int ECART = 4;
	private static final int LARGEUR = 4 * LARGEUR_CARTE + 3 * ECART;

	private @Nullable Espece choisie;
	private Button confirmer;

	public EcranChoix() {
		super(Component.translatable("ecran.familiers_mythiques.choix"));
	}

	private int gauche() {
		return (this.width - LARGEUR) / 2;
	}

	private int haut() {
		return Math.max(20, this.height / 2 - 104);
	}

	@Override
	protected void init() {
		for (Espece espece : Espece.values()) {
			int i = espece.ordinal();
			this.addRenderableWidget(new Carte(espece, gauche() + i % 4 * (LARGEUR_CARTE + ECART),
					haut() + i / 4 * (HAUTEUR_CARTE + ECART)));
		}
		int y = Math.min(this.height - 24, haut() + 200);
		this.confirmer = this.addRenderableWidget(Button.builder(
				Component.translatable("ecran.familiers_mythiques.confirmer"), bouton -> {
					ClientPlayNetworking.send(new Reseau.Choisir(this.choisie.id()));
					this.onClose();
				}).bounds(this.width / 2 + 2, y, 146, 20).build());
		this.confirmer.active = this.choisie != null;
		this.addRenderableWidget(Button.builder(
				Component.translatable("ecran.familiers_mythiques.plus_tard"), bouton -> this.onClose())
				.bounds(this.width / 2 - 148, y, 146, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphiques, int sourisX, int sourisY, float partiel) {
		super.extractRenderState(graphiques, sourisX, sourisY, partiel);
		graphiques.centeredText(this.font, this.title, this.width / 2, haut() - 14, 0xFFFFE08A);
		int x = gauche();
		int y = haut() + 2 * HAUTEUR_CARTE + ECART + 6;
		graphiques.fill(x, y, x + LARGEUR, y + 104, 0xB0101018);
		if (this.choisie == null) {
			graphiques.centeredText(this.font, Component.translatable("ecran.familiers_mythiques.definitif"),
					this.width / 2, y + 46, 0xFFB8B8C8);
			return;
		}
		x += 6;
		y += 5;
		graphiques.text(this.font, Component.translatable(this.choisie.cle("nom")), x, y, this.choisie.couleur, true);
		Component origine = Component.translatable(this.choisie.cle("origine"));
		graphiques.text(this.font, origine, gauche() + LARGEUR - 6 - this.font.width(origine), y, 0xFFB8B8C8, true);
		y = details(graphiques, this.choisie, x, y + 13, LARGEUR - 12);
		graphiques.text(this.font, Component.translatable(this.choisie.cle("monture")), x, y, 0xFF9AD8FF, true);
	}

	/** Compétence active et passive, avec retour à la ligne. Renvoie la hauteur suivante. */
	static int details(GuiGraphicsExtractor graphiques, Espece espece, int x, int y, int largeur) {
		var police = net.minecraft.client.Minecraft.getInstance().font;
		for (boolean actif : new boolean[] {true, false}) {
			String type = actif ? "actif" : "passif";
			Component titre = actif
					? Component.translatable("ecran.familiers_mythiques.actif", Component.translatable(espece.cle(type)), espece.recharge)
					: Component.translatable("ecran.familiers_mythiques.passif", Component.translatable(espece.cle(type)));
			graphiques.text(police, titre, x, y, actif ? 0xFFFFC36B : 0xFFA8E08A, true);
			y += 10;
			for (FormattedCharSequence ligne : police.split(Component.translatable(espece.cle(type + "_desc")), largeur)) {
				graphiques.text(police, ligne, x, y, 0xFFE6E6EE, true);
				y += 10;
			}
			y += 3;
		}
		return y;
	}

	/** Une carte cliquable : l'oeuf et le nom. */
	private final class Carte extends AbstractWidget {
		private final Espece espece;
		private final ItemStack oeuf;

		private Carte(Espece espece, int x, int y) {
			super(x, y, LARGEUR_CARTE, HAUTEUR_CARTE, Component.translatable(espece.cle("nom")));
			this.espece = espece;
			this.oeuf = new ItemStack(Contenu.OEUFS.get(espece));
		}

		@Override
		public void onClick(MouseButtonEvent evenement, boolean doubleClic) {
			EcranChoix.this.choisie = this.espece;
			EcranChoix.this.confirmer.active = true;
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphiques, int sourisX, int sourisY, float partiel) {
			boolean active = EcranChoix.this.choisie == this.espece;
			int x = getX();
			int y = getY();
			graphiques.fill(x, y, x + this.width, y + this.height, active ? 0xE0343450 : isHovered() ? 0xD0282838 : 0xB0101018);
			graphiques.outline(x, y, this.width, this.height, active || isHovered() ? this.espece.couleur : 0xFF44445A);
			graphiques.item(this.oeuf, x + this.width / 2 - 8, y + 4);
			graphiques.centeredText(EcranChoix.this.font, getMessage(), x + this.width / 2, y + 24, 0xFFFFFFFF);
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput narration) {
			this.defaultButtonNarrationText(narration);
		}
	}
}
