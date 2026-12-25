package fr.familiersmythiques;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** /familier : réservé aux opérateurs, pour tester ou dépanner un joueur. */
final class Commandes {
	private Commandes() {
	}

	static void initialiser() {
		CommandRegistrationCallback.EVENT.register((repartiteur, acces, environnement) ->
				repartiteur.register(Commands.literal("familier")
						.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.literal("reinitialiser")
								.then(Commands.argument("joueur", EntityArgument.player()).executes(contexte -> {
									ServerPlayer joueur = EntityArgument.getPlayer(contexte, "joueur");
									Gestion.effacer(joueur);
									Gestion.verifierOeuf(joueur);
									Reseau.ouvrir(joueur, true);
									contexte.getSource().sendSuccess(() -> Component.translatable(
											"message.familiers_mythiques.reinitialise", joueur.getDisplayName()), true);
									return 1;
								})))
						.then(Commands.literal("xp")
								.then(Commands.argument("joueur", EntityArgument.player())
										.then(Commands.argument("points", IntegerArgumentType.integer(-1000, 1000))
												.executes(contexte -> {
													Gestion.gagner(EntityArgument.getPlayer(contexte, "joueur"),
															IntegerArgumentType.getInteger(contexte, "points"), 0);
													return 1;
												}))))
						.then(Commands.literal("affection")
								.then(Commands.argument("joueur", EntityArgument.player())
										.then(Commands.argument("points", IntegerArgumentType.integer(-1000, 1000))
												.executes(contexte -> {
													Gestion.gagner(EntityArgument.getPlayer(contexte, "joueur"), 0,
															IntegerArgumentType.getInteger(contexte, "points"));
													return 1;
												}))))));
	}
}
