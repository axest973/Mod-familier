package fr.familiersmythiques;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class Reseau {
	public enum Ordre { COMPETENCE, APPELER, RESTER, COMBAT, CARESSER }

	/** Du serveur : ouvre l'écran de choix, ou la fiche du familier. */
	public record Ouvrir(boolean choix) implements CustomPacketPayload {
		public static final Type<Ouvrir> TYPE = new Type<>(FamiliersMythiques.id("ouvrir"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Ouvrir> CODEC = StreamCodec.composite(
				ByteBufCodecs.BOOL, Ouvrir::choix, Ouvrir::new);

		@Override
		public Type<Ouvrir> type() {
			return TYPE;
		}
	}

	public record Choisir(String espece) implements CustomPacketPayload {
		public static final Type<Choisir> TYPE = new Type<>(FamiliersMythiques.id("choisir"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Choisir> CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, Choisir::espece, Choisir::new);

		@Override
		public Type<Choisir> type() {
			return TYPE;
		}
	}

	public record Commander(int ordre) implements CustomPacketPayload {
		public static final Type<Commander> TYPE = new Type<>(FamiliersMythiques.id("commander"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Commander> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, Commander::ordre, Commander::new);

		@Override
		public Type<Commander> type() {
			return TYPE;
		}
	}

	public record Renommer(String nom) implements CustomPacketPayload {
		public static final Type<Renommer> TYPE = new Type<>(FamiliersMythiques.id("renommer"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Renommer> CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, Renommer::nom, Renommer::new);

		@Override
		public Type<Renommer> type() {
			return TYPE;
		}
	}

	private Reseau() {
	}

	public static void initialiser() {
		PayloadTypeRegistry.clientboundPlay().register(Ouvrir.TYPE, Ouvrir.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Choisir.TYPE, Choisir.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Commander.TYPE, Commander.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Renommer.TYPE, Renommer.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Choisir.TYPE, (message, contexte) ->
				Gestion.choisir(contexte.player(), Espece.depuis(message.espece())));
		ServerPlayNetworking.registerGlobalReceiver(Renommer.TYPE, (message, contexte) ->
				Gestion.renommer(contexte.player(), message.nom()));
		ServerPlayNetworking.registerGlobalReceiver(Commander.TYPE, (message, contexte) -> {
			if (message.ordre() >= 0 && message.ordre() < Ordre.values().length && contexte.player().isAlive()
					&& !contexte.player().isSpectator()) {
				executer(contexte.player(), Ordre.values()[message.ordre()]);
			}
		});
	}

	private static void executer(ServerPlayer joueur, Ordre ordre) {
		switch (ordre) {
			case COMPETENCE -> Competences.lancer(joueur);
			case APPELER -> Gestion.basculer(joueur);
			case RESTER -> Gestion.basculerAssis(joueur);
			case COMBAT -> Gestion.modifier(joueur, b -> b.combat = !b.combat);
			case CARESSER -> {
				Familier familier = Gestion.familierDe(joueur);
				if (familier != null && familier.level() == joueur.level() && familier.distanceToSqr(joueur) < 64) {
					Gestion.caresser(joueur, familier);
				} else {
					Gestion.prevenir(joueur, "absent");
				}
			}
		}
	}

	public static void ouvrir(ServerPlayer joueur, boolean choix) {
		if (ServerPlayNetworking.canSend(joueur, Ouvrir.TYPE)) {
			ServerPlayNetworking.send(joueur, new Ouvrir(choix));
		}
	}
}
