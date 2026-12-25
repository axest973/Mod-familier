package fr.familiersmythiques.client;

import com.mojang.blaze3d.platform.InputConstants;
import fr.familiersmythiques.Contenu;
import fr.familiersmythiques.Donnees;
import fr.familiersmythiques.Espece;
import fr.familiersmythiques.Familier;
import fr.familiersmythiques.FamiliersMythiques;
import fr.familiersmythiques.Reseau;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class FamiliersClient implements ClientModInitializer {
	public static KeyMapping competence;
	public static KeyMapping appeler;
	public static KeyMapping fiche;
	/** Demande du serveur, honorée dès qu'aucun autre écran n'est ouvert. */
	private static @Nullable Boolean aOuvrir;

	@Override
	public void onInitializeClient() {
		for (Espece espece : Espece.values()) {
			ModelLayerRegistry.registerModelLayer(RenduFamilier.COUCHES.get(espece), () -> Formes.creer(espece));
			EntityRenderers.register(Contenu.CREATURES.get(espece), contexte -> new RenduFamilier(contexte, espece));
		}

		KeyMapping.Category categorie = KeyMapping.Category.register(FamiliersMythiques.id("principal"));
		competence = touche("competence", InputConstants.KEY_V, categorie);
		appeler = touche("appeler", InputConstants.KEY_H, categorie);
		fiche = touche("fiche", InputConstants.KEY_K, categorie);

		ClientPlayNetworking.registerGlobalReceiver(Reseau.Ouvrir.TYPE, (message, contexte) -> aOuvrir = message.choix());
		ClientPlayConnectionEvents.DISCONNECT.register((connexion, client) -> aOuvrir = null);
		ClientTickEvents.END_CLIENT_TICK.register(FamiliersClient::tick);
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, FamiliersMythiques.id("familier"),
				(graphiques, temps) -> dessinerHud(graphiques));

		// Bouton « Familier » dans l'inventaire, en survie comme en créatif.
		ScreenEvents.AFTER_INIT.register((client, ecran, largeur, hauteur) -> {
			boolean survie = ecran instanceof InventoryScreen;
			if (survie || ecran instanceof CreativeModeInventoryScreen) {
				int x = survie ? largeur / 2 + 88 - 56 : largeur / 2 - 98 - 60;
				int y = survie ? hauteur / 2 - 83 - 22 : hauteur / 2 - 68;
				Screens.getWidgets(ecran).add(Button.builder(
						Component.translatable("ecran.familiers_mythiques.bouton"), bouton -> ouvrirFiche(client))
						.bounds(x, Math.max(2, y), 56, 20).build());
			}
		});
	}

	private static KeyMapping touche(String nom, int code, KeyMapping.Category categorie) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.familiers_mythiques." + nom,
				InputConstants.Type.KEYSYM, code, categorie));
	}

	private static void tick(Minecraft client) {
		if (client.player == null) {
			return;
		}
		while (competence.consumeClick()) {
			envoyer(Reseau.Ordre.COMPETENCE);
		}
		while (appeler.consumeClick()) {
			envoyer(Reseau.Ordre.APPELER);
		}
		while (fiche.consumeClick()) {
			ouvrirFiche(client);
		}
		if (aOuvrir != null && client.screen == null) {
			boolean choix = aOuvrir;
			aOuvrir = null;
			client.setScreen(choix ? new EcranChoix() : ecranFiche(client));
		}
	}

	private static Screen ecranFiche(Minecraft client) {
		return donnees(client) == null ? new EcranChoix() : new EcranFamilier();
	}

	static void ouvrirFiche(Minecraft client) {
		client.setScreen(ecranFiche(client));
	}

	static void envoyer(Reseau.Ordre ordre) {
		if (ClientPlayNetworking.canSend(Reseau.Commander.TYPE)) {
			ClientPlayNetworking.send(new Reseau.Commander(ordre.ordinal()));
		}
	}

	static @Nullable Donnees donnees(Minecraft client) {
		return client.player == null ? null : client.player.getAttached(Contenu.DONNEES);
	}

	static @Nullable Familier familier(Minecraft client) {
		if (client.level != null && client.player != null) {
			for (Entity entite : client.level.entitiesForRendering()) {
				if (entite instanceof Familier familier && familier.isAlive() && familier.isOwnedBy(client.player)) {
					return familier;
				}
			}
		}
		return null;
	}

	/** Secondes avant une date en ticks, 0 si elle est passée. */
	static long restant(Minecraft client, long date) {
		return client.level == null ? 0 : Math.max(0, (date - client.level.getGameTime() + 19) / 20);
	}

	/** En bas à gauche : l'oeuf, la recharge de la compétence et la croissance. */
	private static void dessinerHud(GuiGraphicsExtractor graphiques) {
		Minecraft client = Minecraft.getInstance();
		Donnees donnees = donnees(client);
		if (donnees == null || !donnees.eclos() || client.player.isSpectator()) {
			return;
		}
		int x = 6;
		int y = graphiques.guiHeight() - 26;
		int couleur = donnees.espece().couleur;
		graphiques.fill(x - 2, y - 2, x + 84, y + 20, 0x90101018);
		graphiques.item(new ItemStack(Contenu.OEUFS.get(donnees.espece())), x, y);
		Component texte;
		if (!donnees.invoque()) {
			long repos = restant(client, donnees.reposJusqua());
			texte = repos > 0 ? Component.translatable("ecran.familiers_mythiques.repos", repos)
					: Component.translatable("ecran.familiers_mythiques.dans_oeuf");
		} else {
			long recharge = restant(client, donnees.competencePrete());
			texte = Component.literal("[").append(competence.getTranslatedKeyMessage()).append("] ")
					.append(recharge > 0 ? Component.translatable("ecran.familiers_mythiques.recharge", recharge)
							: Component.translatable("ecran.familiers_mythiques.pret"));
		}
		graphiques.text(client.font, texte, x + 19, y, 0xFFFFFFFF, true);
		barre(graphiques, x + 19, y + 11, 60, progres(donnees), couleur);
	}

	/** Part du chemin vers le stade suivant. */
	static float progres(Donnees donnees) {
		int suivant = donnees.stade().suivant();
		return suivant < 0 ? 1 : (float) (donnees.xp() - donnees.stade().xp) / (suivant - donnees.stade().xp);
	}

	static void barre(GuiGraphicsExtractor graphiques, int x, int y, int largeur, float part, int couleur) {
		graphiques.fill(x, y, x + largeur, y + 5, 0xFF000000);
		graphiques.fill(x + 1, y + 1, x + largeur - 1, y + 4, 0xFF3A3A46);
		int rempli = Math.round((largeur - 2) * Math.clamp(part, 0F, 1F));
		if (rempli > 0) {
			graphiques.fill(x + 1, y + 1, x + 1 + rempli, y + 4, couleur);
		}
	}
}
