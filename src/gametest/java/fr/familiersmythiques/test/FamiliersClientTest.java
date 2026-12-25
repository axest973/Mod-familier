package fr.familiersmythiques.test;

import fr.familiersmythiques.Affection;
import fr.familiersmythiques.Competences;
import fr.familiersmythiques.Contenu;
import fr.familiersmythiques.Donnees;
import fr.familiersmythiques.Espece;
import fr.familiersmythiques.Familier;
import fr.familiersmythiques.Gestion;
import fr.familiersmythiques.OeufItem;
import fr.familiersmythiques.Stade;
import fr.familiersmythiques.client.EcranChoix;
import fr.familiersmythiques.client.EcranFamilier;
import fr.familiersmythiques.client.FamiliersClient;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.MixinEnvironment;

public class FamiliersClientTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		MixinEnvironment.getCurrentEnvironment().audit();
		context.runOnClient(c -> {
			c.options.languageCode = "fr_fr";
			c.getLanguageManager().setSelected("fr_fr");
			c.reloadResourcePacks();
		});
		context.waitTicks(100);
		net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave sauvegarde;
		try (TestSingleplayerContext monde = context.worldBuilder().create()) {
			sauvegarde = monde.getWorldSave();
			var serveur = monde.getServer();
			context.waitForScreen(EcranChoix.class);
			context.waitTicks(5);
			context.takeScreenshot("01_choix");
			context.runOnClient(c -> c.screen.onClose());
			monde.getClientLevel().waitForChunksRender();

			// Vrai parcours : touche, clic sur la carte du dragon, confirmation, éclosion
			serveur.runCommand("gamemode survival @a");
			context.getInput().pressKey(FamiliersClient.fiche);
			context.waitForScreen(EcranChoix.class);
			double[] carte = context.computeOnClient(c -> {
				var widget = (net.minecraft.client.gui.components.AbstractWidget) c.screen.children().getFirst();
				double echelle = c.getWindow().getGuiScale();
				return new double[] {(widget.getX() + 20) * echelle, (widget.getY() + 20) * echelle};
			});
			context.getInput().setCursorPos(carte[0], carte[1]);
			context.waitTick();
			context.getInput().pressMouse(0);
			context.waitTicks(3);
			context.takeScreenshot("02_choix_dragon");
			context.clickScreenButton("ecran.familiers_mythiques.confirmer");
			context.waitTicks(10);
			serveur.runOnServer(s -> {
				verifier(donnees(s).espece() == Espece.DRAGON, "mauvaise espece");
				verifier(oeufs(s) == 1, "oeuf absent");
				verifier(!Gestion.choisir(joueur(s), Espece.FENRIR), "deuxieme choix accepte");
			});
			context.getInput().pressKey(FamiliersClient.appeler);
			context.waitTicks(20);
			serveur.runOnServer(s -> {
				verifier(familier(s) != null, "le dragon n'apparait pas");
				verifier(familier(s).stade() == Stade.BEBE, "devrait etre bebe");
			});
			context.getInput().pressKey(FamiliersClient.fiche);
			context.waitForScreen(EcranFamilier.class);
			context.waitTicks(5);
			context.takeScreenshot("03_fiche_bebe");
			context.runOnClient(c -> c.screen.onClose());
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitTicks(10);
			context.takeScreenshot("04_inventaire");
			context.runOnClient(c -> c.screen.onClose());

			// Oeuf jete, puis mort
			serveur.runOnServer(s -> {
				var inventaire = joueur(s).getInventory();
				for (int i = 0; i < inventaire.getContainerSize(); i++) {
					if (inventaire.getItem(i).getItem() instanceof OeufItem) {
						joueur(s).drop(inventaire.removeItemNoUpdate(i), true, true);
					}
				}
			});
			context.waitTicks(10);
			serveur.runOnServer(s -> verifier(oeufs(s) == 1, "l'oeuf jete ne revient pas"));
			serveur.runCommand("kill @a");
			context.waitTicks(30);
			context.runOnClient(c -> {
				c.player.respawn();
				c.setScreen(null);
			});
			context.waitTicks(60);
			serveur.runOnServer(s -> {
				verifier(donnees(s) != null && oeufs(s) == 1, "l'oeuf est perdu a la mort");
				verifier(familier(s) != null, "le familier ne revient pas apres la mort");
				verifier(s.overworld().getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(
						net.minecraft.world.entity.item.ItemEntity.class), e -> e.getItem().getItem() instanceof OeufItem).isEmpty(),
						"oeuf au sol");
			});

			// Nourriture, combat, affection
			serveur.runOnServer(s -> {
				ItemStack boeuf = new ItemStack(Items.BEEF, 5);
				verifier(Gestion.nourrir(joueur(s), familier(s), boeuf, true), "refuse de manger");
				verifier(donnees(s).xp() > 0 && boeuf.getCount() == 4, "repas sans effet");
				int xp = donnees(s).xp();
				var zombie = EntityType.ZOMBIE.create(s.overworld(), EntitySpawnReason.COMMAND);
				zombie.snapTo(joueur(s).getX() + 2, joueur(s).getY(), joueur(s).getZ());
				s.overworld().addFreshEntity(zombie);
				zombie.hurtServer(s.overworld(), familier(s).damageSources().mobAttack(familier(s)), 1000);
				verifier(donnees(s).xp() > xp, "un combat ne donne pas d'experience");
				Gestion.gagner(joueur(s), 0, Affection.AME_SOEUR.points);
				Gestion.gagner(joueur(s), Stade.ADULTE.xp, 0);
				verifier(familier(s).stade() == Stade.ADULTE, "pas adulte");
			});
			context.waitTicks(25);
			serveur.runOnServer(s -> verifier(joueur(s).getMaxHealth() == 24, "bonus de coeurs absent"));

			// Blocs
			serveur.runOnServer(s -> {
				BlockPos p = joueur(s).blockPosition();
				s.overworld().setBlockAndUpdate(p.offset(3, 0, 0), Contenu.AUTEL.defaultBlockState());
				s.overworld().setBlockAndUpdate(p.offset(3, 0, 2), Contenu.MANGEOIRE.defaultBlockState());
				s.overworld().setBlockAndUpdate(p.offset(3, 0, -2), Contenu.NID.defaultBlockState());
				verifier(s.getRecipeManager().getRecipes().stream().filter(r ->
						r.id().identifier().getNamespace().equals("familiers_mythiques")).count() == 3, "recettes absentes");
				Gestion.modifier(joueur(s), b -> b.prochainRepas = 0);
				((fr.familiersmythiques.bloc.MangeoireEntity) s.overworld().getBlockEntity(p.offset(3, 0, 2)))
						.deposer(new ItemStack(Items.BEEF, 3));
				joueur(s).snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, -90, 25);
				joueur(s).connection.teleport(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, -90, 25);
			});
			context.waitTicks(60);
			context.takeScreenshot("05_blocs");
			serveur.runOnServer(s -> {
				var mangeoire = (fr.familiersmythiques.bloc.MangeoireEntity) s.overworld()
						.getBlockEntity(joueur(s).blockPosition().offset(3, 0, 2));
				verifier(mangeoire.getItem(0).getCount() == 2, "la mangeoire ne nourrit pas");
				Gestion.envoyerAuNid(joueur(s), joueur(s).blockPosition().offset(3, 0, -2));
			});
			context.waitTicks(20);
			context.takeScreenshot("06_nid");

			// Defaite, repos, puis offrande a l'autel
			serveur.runOnServer(s -> {
				familier(s).hurtServer(s.overworld(), s.overworld().damageSources().genericKill(), 10000);
				verifier(!donnees(s).invoque() && donnees(s).reposJusqua() > 0, "le familier vaincu ne se repose pas");
				Gestion.basculer(joueur(s));
				verifier(familier(s) == null, "le repos n'est pas respecte");
				verifier(Gestion.offrande(joueur(s)) && familier(s) != null, "l'autel ne ranime pas");
			});
			context.waitTicks(10);

			// Chaque espece adulte : apparence, competence avec recharge
			context.runOnClient(c -> c.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			for (Espece espece : Espece.values()) {
				serveur.runOnServer(s -> {
					joueur(s).setAttached(Contenu.DONNEES, Donnees.nouvelles(espece).avec(b -> b.xp = Stade.ADULTE.xp));
					Gestion.utiliserOeuf(joueur(s), espece);
					verifier(familier(s) != null && familier(s).espece() == espece, "absent : " + espece);
					Gestion.basculerAssis(joueur(s));
				});
				context.waitTicks(25);
				serveur.runOnServer(s -> {
					verifier(oeufs(s) == 1, "mauvais oeuf : " + espece);
					var f = familier(s);
					var p = joueur(s);
					double a = Math.toRadians(p.getYRot());
					f.teleportTo(p.getX() - Math.sin(a) * 3.5, p.getY(), p.getZ() + Math.cos(a) * 3.5);
					f.setYRot(p.getYRot() + 130);
					f.yBodyRot = f.yHeadRot = f.getYRot();
				});
				context.waitTicks(8);
				context.takeScreenshot("10_" + espece.id());
				context.getInput().pressKey(FamiliersClient.competence);
				context.waitTicks(3);
				serveur.runOnServer(s -> {
					verifier(donnees(s).competencePrete() > s.overworld().getGameTime(), "competence sans recharge : " + espece);
					verifier(!Competences.lancer(joueur(s)), "recharge ignoree : " + espece);
				});
				if (espece == Espece.DRAGON || espece == Espece.PHENIX) {
					context.takeScreenshot("11_competence_" + espece.id());
				}
				context.waitTicks(20);

				// Monture, dirigee par de vraies touches
				serveur.runOnServer(s -> {
					Gestion.basculerAssis(joueur(s));
					verifier(joueur(s).startRiding(familier(s)), "ne monte pas : " + espece);
				});
				context.waitTicks(10);
				double[] depart = context.computeOnClient(c -> new double[] {c.player.getX(), c.player.getY(), c.player.getZ()});
				context.runOnClient(c -> {
					c.player.setXRot(0);
				});
				context.getInput().holdKey(options -> options.keyUp);
				if (espece.milieu == Espece.Milieu.AIR) {
					context.getInput().holdKeyFor(options -> options.keyJump, 25);
				} else {
					context.waitTicks(25);
				}
				context.waitTicks(5);
				context.takeScreenshot("12_monture_" + espece.id());
				context.getInput().releaseKey(options -> options.keyUp);
				double[] arrivee = context.computeOnClient(c -> new double[] {c.player.getX(), c.player.getY(), c.player.getZ()});
				double distance = Math.hypot(arrivee[0] - depart[0], arrivee[2] - depart[2]);
				System.out.printf("[TEST] %s : %.1f blocs, montee %.1f%n", espece.id(), distance, arrivee[1] - depart[1]);
				verifier(distance > 3, "la monture n'avance pas : " + espece + " " + distance);
				verifier(espece.milieu != Espece.Milieu.AIR || arrivee[1] - depart[1] > 3, "ne vole pas : " + espece);
				serveur.runOnServer(s -> {
					verifier(joueur(s).getVehicle() == familier(s), "desarconne : " + espece);
					joueur(s).stopRiding();
				});
				context.waitTicks(40);
			}
			// L'oeuf est refuse par un coffre
			serveur.runOnServer(s -> {
				var coffre = new net.minecraft.world.inventory.Slot(new net.minecraft.world.SimpleContainer(27), 0, 0, 0);
				verifier(!coffre.mayPlace(new ItemStack(Contenu.OEUFS.get(Espece.TORTUE))), "un coffre accepte l'oeuf");
				verifier(coffre.mayPlace(new ItemStack(Items.BEEF)), "le coffre refuse tout");
			});

			// Attaque sur un vrai monstre, vache epargnee
			serveur.runOnServer(s -> {
				reincarner(s, Espece.DRAGON);
				Gestion.modifier(joueur(s), b -> b.combat = false);
				var p = joueur(s);
				var zombie = EntityType.ZOMBIE.create(s.overworld(), EntitySpawnReason.COMMAND);
				var vache = EntityType.COW.create(s.overworld(), EntitySpawnReason.COMMAND);
				double a = Math.toRadians(p.getYRot());
				zombie.setNoAi(true);
				vache.setNoAi(true);
				zombie.snapTo(p.getX() - Math.sin(a) * 4, p.getY(), p.getZ() + Math.cos(a) * 4);
				vache.snapTo(p.getX() - Math.sin(a) * 5, p.getY(), p.getZ() + Math.cos(a) * 5);
				s.overworld().addFreshEntity(zombie);
				s.overworld().addFreshEntity(vache);
				verifier(Competences.lancer(p), "souffle refuse");
				verifier(zombie.getHealth() < 20 && zombie.isOnFire(), "le souffle ne touche pas le zombie");
				verifier(!vache.isOnFire() && vache.getHealth() == vache.getMaxHealth(), "le souffle touche une vache");
				zombie.discard();
				vache.discard();
			});

			// Vrai clic droit pour monter
			context.runOnClient(c -> c.options.setCameraType(CameraType.FIRST_PERSON));
			serveur.runOnServer(s -> {
				Gestion.basculerAssis(joueur(s));
				joueur(s).getInventory().setSelectedSlot(8);
				joueur(s).connection.send(new net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket(8));
			});
			context.waitTicks(5);
			serveur.runOnServer(s -> {
				var p = joueur(s);
				double a = Math.toRadians(p.getYRot());
				familier(s).teleportTo(p.getX() - Math.sin(a) * 2, p.getY(), p.getZ() + Math.cos(a) * 2);
			});
			context.waitTicks(5);
			context.runOnClient(c -> c.player.setXRot(20));
			context.waitTicks(3);
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(10);
			serveur.runOnServer(s -> {
				verifier(joueur(s).getVehicle() == familier(s), "le clic droit ne fait pas monter");
				joueur(s).stopRiding();
			});
			context.waitTicks(5);

			// Nage a dos de kelpie
			serveur.runCommand("execute at @p run fill ~-3 ~-1 ~-3 ~3 ~12 ~28 minecraft:water");
			serveur.runCommand("execute at @p run tp @p ~ ~5 ~ 0 0");
			serveur.runOnServer(s -> {
				reincarner(s, Espece.KELPIE);
				joueur(s).startRiding(familier(s));
			});
			context.waitTicks(15);
			context.runOnClient(c -> c.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			double nage = context.computeOnClient(c -> c.player.getZ());
			context.getInput().holdKeyFor(options -> options.keyUp, 20);
			context.takeScreenshot("15_nage");
			double parcouru = context.computeOnClient(c -> c.player.getZ()) - nage;
			System.out.printf("[TEST] nage : %.1f blocs%n", parcouru);
			verifier(parcouru > 5, "le kelpie nage mal " + parcouru);
			serveur.runOnServer(s -> verifier(joueur(s).getVehicle() == familier(s), "desarconne sous l'eau"));

			// Nether en selle : un seul familier, aux cotes du joueur
			serveur.runCommand("gamemode creative @p");
			serveur.runCommand("execute in minecraft:the_nether run forceload add -16 -16 15 15");
			context.waitTicks(60);
			serveur.runCommand("execute in minecraft:the_nether run fill -6 99 -6 6 106 6 minecraft:air");
			serveur.runCommand("execute in minecraft:the_nether run fill -7 98 -7 7 98 7 minecraft:obsidian");
			serveur.runCommand("execute in minecraft:the_nether run tp @p 0 100 0");
			context.waitTicks(160);
			serveur.runOnServer(s -> {
				verifier(familier(s) != null && familier(s).level() == joueur(s).level(), "familier reste dans l'autre monde");
				verifier(corps(s) == 1, "familiers en double au Nether : " + corps(s));
				joueur(s).stopRiding();
			});
			serveur.runCommand("gamemode creative @p");
			serveur.runCommand("execute in minecraft:overworld run tp @p 60 -60 60 0 10");
			context.waitTicks(80);
			serveur.runOnServer(s -> {
				verifier(corps(s) == 1, "familiers en double au retour : " + corps(s));
				Gestion.renommer(joueur(s), "Brume");
				verifier(joueur(s).startRiding(familier(s)), "ne remonte pas");
			});
			context.waitTicks(10);
			context.runOnClient(c -> c.options.setCameraType(CameraType.FIRST_PERSON));
			context.getInput().pressKey(FamiliersClient.fiche);
			context.waitForScreen(EcranFamilier.class);
			context.waitTicks(5);
			context.takeScreenshot("20_fiche_adulte");
			context.runOnClient(c -> c.screen.onClose());
			context.waitTicks(5);
		}

		// Reconnexion apres avoir quitte en selle
		try (TestSingleplayerContext monde = sauvegarde.open()) {
			context.waitTicks(140);
			monde.getServer().runOnServer(s -> {
				verifier(donnees(s) != null && donnees(s).nom().equals("Brume") && donnees(s).stade() == Stade.ADULTE,
						"progression perdue a la reconnexion");
				verifier(familier(s) != null && corps(s) == 1, "familiers apres reconnexion : " + corps(s));
				verifier(oeufs(s) == 1, "oeufs apres reconnexion");
			});
			verifier(context.computeOnClient(c -> c.screen == null), "le choix est repropose");
			System.out.println("[TEST] reconnexion ok");
		}
	}

	private static void reincarner(MinecraftServer serveur, Espece espece) {
		joueur(serveur).setAttached(Contenu.DONNEES, Donnees.nouvelles(espece).avec(b -> b.xp = Stade.ADULTE.xp));
		Gestion.utiliserOeuf(joueur(serveur), espece);
	}

	private static int corps(MinecraftServer serveur) {
		int total = 0;
		for (var monde : serveur.getAllLevels()) {
			for (var entite : monde.getAllEntities()) {
				total += entite instanceof Familier ? 1 : 0;
			}
		}
		return total;
	}

	private static ServerPlayer joueur(MinecraftServer serveur) {
		return serveur.getPlayerList().getPlayers().getFirst();
	}

	private static Donnees donnees(MinecraftServer serveur) {
		return Gestion.lire(joueur(serveur));
	}

	private static Familier familier(MinecraftServer serveur) {
		return Gestion.familierDe(joueur(serveur));
	}

	private static int oeufs(MinecraftServer serveur) {
		int total = 0;
		var inventaire = joueur(serveur).getInventory();
		for (int i = 0; i < inventaire.getContainerSize(); i++) {
			if (inventaire.getItem(i).getItem() instanceof OeufItem oeuf && oeuf.espece == donnees(serveur).espece()) {
				total += inventaire.getItem(i).getCount();
			}
		}
		return total;
	}

	private static void verifier(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
