package fr.familiersmythiques;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FamiliersMythiques implements ModInitializer {
	public static final String MOD_ID = "familiers_mythiques";
	public static final Logger JOURNAL = LoggerFactory.getLogger("Familiers Mythiques");

	@Override
	public void onInitialize() {
		Contenu.initialiser();
		Reseau.initialiser();
		Gestion.initialiser();
		Commandes.initialiser();
	}

	public static Identifier id(String chemin) {
		return Identifier.fromNamespaceAndPath(MOD_ID, chemin);
	}
}
