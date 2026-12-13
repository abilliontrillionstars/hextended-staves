package abilliontrillionstars.hextended;

import abilliontrillionstars.hextended.items.ItemDrawingOrb;
import abilliontrillionstars.hextended.items.bookbinding.ItemBoundSpellbook;
import abilliontrillionstars.hextended.registry.HextendedStavesItems;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.api.item.VariantItem;
import at.petrak.hexcasting.api.utils.NBTHelper;
import at.petrak.hexcasting.client.render.GaslightingTracker;
import at.petrak.hexcasting.common.items.storage.ItemFocus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.object.builder.v1.client.model.FabricModelPredicateProviderRegistry;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

import static at.petrak.hexcasting.client.RegisterClientStuff.makeIotaStorageColorizer;

@Environment(EnvType.CLIENT)
public class HextendedStavesClient implements ClientModInitializer
{
	public void onInitializeClient()
	{
		registerSealableDataHolderOverrides(
				HextendedStavesItems.DRAWING_ORB,
				stack -> HextendedStavesItems.DRAWING_ORB.readIotaTag(stack) != null,
				ItemDrawingOrb::isSealed
		);

		// register both the variant and seal model overrides
		// if we only do one, both fail to render ingame
		// (assumedly because both are present in the model file itself)
		registerVariantOverrides(HextendedStavesItems.BOUND_SPELLBOOK, HextendedStavesItems.BOUND_SPELLBOOK::getVariant);
		registerSealableDataHolderOverrides(
				HextendedStavesItems.BOUND_SPELLBOOK,
				stack -> HextendedStavesItems.BOUND_SPELLBOOK.readIotaTag(stack) != null,
				ItemBoundSpellbook::isSealed
		);

		registerGaslight4(HextendedStavesItems.EXTENDED_QUENCHED_STAFF);
		// this is needed for the overlay layer to be colored
		// according to the iota type stored in the item
		registerColorProviders(ColorProviderRegistry.ITEM::register);
	}

	// these helper functions are modeled after the ones in hex
	// (rather than importing and calling their functions)
	// except they use the FabricModelPredicateProviderRegistry
	// instead of hex's cross-platform abstraction layer
	private static void registerGaslight4(Item item)
	{
		FabricModelPredicateProviderRegistry.register(item,
				GaslightingTracker.GASLIGHTING_PRED, (stack, level, holder, holderID) ->
						Math.abs(GaslightingTracker.getGaslightingAmount() % 4
				));
	}
	private static void registerSealableDataHolderOverrides(IotaHolderItem item, Predicate<ItemStack> hasIota, Predicate<ItemStack> isSealed)
	{
		FabricModelPredicateProviderRegistry.register((Item) item, ItemFocus.OVERLAY_PRED,
				(stack, level, holder, holderID) -> {
					if (!hasIota.test(stack) && !NBTHelper.hasString(stack, IotaHolderItem.TAG_OVERRIDE_VISUALLY))
						return 0;
					if (!isSealed.test(stack))
						return 1;
					return 2;
				});
	}
	public static void registerColorProviders(BiConsumer<ItemColor, Item> itemColorRegistry)
	{
		itemColorRegistry.accept(makeIotaStorageColorizer(HextendedStavesItems.DRAWING_ORB::getColor), HextendedStavesItems.DRAWING_ORB);
		itemColorRegistry.accept(makeIotaStorageColorizer(HextendedStavesItems.BOUND_SPELLBOOK::getColor), HextendedStavesItems.BOUND_SPELLBOOK);
	}
	private static void registerVariantOverrides(VariantItem item, Function<ItemStack, Integer> variant) {
		FabricModelPredicateProviderRegistry.register((Item) item, ItemFocus.VARIANT_PRED,
				(stack, level, holder, holderID) -> variant.apply(stack));
	}
}