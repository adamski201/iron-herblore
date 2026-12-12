package adamski.app;

import adamski.data.AlchemistsAmulet;
import adamski.data.CaviarMixes;
import adamski.data.DegrimeMethod;
import adamski.data.PrescriptionGoggles;
import adamski.data.Recipes;
import adamski.data.SecondaryPrecursors;
import adamski.domain.ItemQuantities;
import adamski.domain.ItemSource;
import adamski.domain.Recipe;
import adamski.domain.RecipeTag;
import adamski.domain.SecondaryPrecursor;
import adamski.domain.balance.SecondaryBalanceCalculator;
import adamski.domain.caviar.CaviarAllocator;
import adamski.domain.caviar.CaviarResult;
import adamski.domain.result.AlchemistAmuletCalculator;
import adamski.domain.result.AlchemistAmuletOption;
import adamski.domain.result.ChainResult;
import adamski.domain.result.ChainResultCalculator;
import adamski.domain.result.RecipeModifiers;
import adamski.domain.route.RecipeChainResolver;
import adamski.domain.route.RecipeGraph;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * Turns what the store holds into a result, running the calculators in order.
 */
final class HerbloreCalculator {
    private final RecipeChainResolver chainResolver;
    private final List<SecondaryPrecursor> precursors;

    HerbloreCalculator(RecipeGraph graph, List<SecondaryPrecursor> precursors) {
        this.chainResolver = new RecipeChainResolver(graph);
        this.precursors = List.copyOf(precursors);
    }

    HerbloreResult calculate(HerbloreStore store) {
        final var settings = store.settings();

        // Gather all owned items across item sources e.g. bank, seed vault.
        final var itemsBySource = store.itemsBySource();
        final var mergedItems = mergeSources(itemsBySource, settings.getCountedSources());
        final var ownedItems = settings.isSeedsCounted() ? mergedItems : mergedItems.without(Recipes::isSeed);

        // Determine which recipe chains will be used (based on product selection)
        final var recipeChains = chainResolver.resolve(ownedItems, store.selection());

        // Derive the effect of the alchemist's amulet, if enabled
        final Map<Integer, Integer> amuletDoses = settings.isAlchemistsAmuletUsed() ? store.amuletDoses() : Map.of();
        final Map<Integer, Double> amuletFactors = AlchemistAmuletCalculator.factorsByRecipeId(
                amuletDoses, AlchemistsAmulet.EXTRA_DOSE_CHANCE);

        // Apply modifiers to the selected recipes depending on the player's settings
        final var modifiers = getRecipeModifiers(settings, amuletFactors);
        final var modifiedChains = RecipeModifiers.apply(recipeChains, modifiers);

        // Calculate the XP & quantity result for each chain
        final var chainResults = ChainResultCalculator.calculate(modifiedChains, ownedItems);

        // Spend caviar down the player's list of mixes, on the potions left over after the chains
        final var chainDemand = ChainResultCalculator.sumSecondaryDemandAcross(chainResults);
        final List<SecondaryPrecursor> countedPrecursors =
                settings.isPrecursorsCounted() ? applyPrecursorYieldOverrides(precursors, settings) : List.of();
        final var caviarResult = settings.isCaviarCounted()
                ? spendCaviar(store.caviarMixes(), settings, modifiers, ownedItems,
                        SecondaryBalanceCalculator.sumAvailable(
                                chainDemand, chainResults, ownedItems, settings.isChainProductsCounted(), countedPrecursors))
                : CaviarResult.EMPTY;

        // Calculate the total surplus/deficit of the chains' secondaries
        final var secondaryBalance = SecondaryBalanceCalculator.calculate(
                chainDemand,
                chainResults,
                ownedItems,
                settings.isChainProductsCounted(),
                countedPrecursors);

        // What the panel offers and marks for the amulet
        final List<AlchemistAmuletOption> amuletOptions = settings.isAlchemistsAmuletUsed()
                ? AlchemistAmuletCalculator.findOptions(chainResults,
                        AlchemistsAmulet.dosesPerPotionOptionsByRecipeId(), amuletDoses)
                : List.of();
        final double amuletCharges = AlchemistAmuletCalculator.sumCharges(chainResults, amuletFactors);
        final Set<Integer> amuletChainRootItemIds = chainResults.stream()
                .filter(chain -> chain.runsAnyOf(amuletDoses.keySet()))
                .map(ChainResult::getRootItemId)
                .collect(Collectors.toSet());

        return new HerbloreResult(ownedItems, store.currentXp(), chainResults, caviarResult, secondaryBalance,
                amuletOptions, amuletCharges, amuletChainRootItemIds,
                findUnreadSources(itemsBySource, settings.getCountedSources()));
    }

    private static CaviarResult spendCaviar(List<Integer> mixRecipeIds, HerbloreSettings settings,
                                            List<UnaryOperator<Recipe>> modifiers, ItemQuantities ownedItems,
                                            ItemQuantities potionsAvailable) {
        final Map<Integer, Recipe> mixesById = new HashMap<>();
        for (Recipe mix : CaviarMixes.all()) {
            mixesById.put(mix.getId(), RecipeModifiers.applyTo(mix, modifiers));
        }

        final List<Recipe> mixesInOrder = mixRecipeIds.stream()
                .map(mixesById::get)
                .collect(Collectors.toList());

        return CaviarAllocator.allocate(
                ownedItems.get(CaviarMixes.CAVIAR_ITEM_ID),
                settings.isSturgeonCounted()
                        ? ownedItems.get(CaviarMixes.STURGEON_ITEM_ID) * settings.getCaviarSuccessRate()
                        : 0,
                mixesInOrder,
                potionsAvailable);
    }

    private static List<UnaryOperator<Recipe>> getRecipeModifiers(HerbloreSettings settings,
                                                                  Map<Integer, Double> amuletFactors) {
        final List<UnaryOperator<Recipe>> modifiers = new ArrayList<>();
        modifiers.add(RecipeModifiers.outputOverrides(getYieldsByRecipeId(settings)));

        if (settings.isPrescriptionGogglesUsed()) {
            modifiers.add(RecipeModifiers.inputScaling(
                    PrescriptionGoggles.savedItemsByRecipeId(), 1 - PrescriptionGoggles.SAVE_CHANCE));
        }

        modifiers.add(RecipeModifiers.outputScaling(amuletFactors));

        if (settings.getDegrimeMethod() != DegrimeMethod.MANUAL) {
            modifiers.add(RecipeModifiers.xpScaling(RecipeTag.DEGRIME, settings.getDegrimeMethod().getXpFactor()));
        }

        return modifiers;
    }

    private static Map<Integer, Double> getYieldsByRecipeId(HerbloreSettings settings) {
        final Map<Integer, Double> overrides = new HashMap<>();
        settings.getSeedYieldByItemId().forEach((seedItemId, yield) ->
                overrides.put(Recipes.seedRecipeIdOf(seedItemId), yield));

        return overrides;
    }

    private static List<SecondaryPrecursor> applyPrecursorYieldOverrides(List<SecondaryPrecursor> precursors,
                                                                         HerbloreSettings settings) {
        final Map<Integer, Double> yieldsByItemId = getYieldsByPrecursorItemId(settings);

        return precursors.stream()
                .map(precursor -> precursor.withYield(
                        yieldsByItemId.getOrDefault(precursor.getItemId(), precursor.getYield())))
                .collect(Collectors.toList());
    }

    private static Map<Integer, Double> getYieldsByPrecursorItemId(HerbloreSettings settings) {
        return Map.of(SecondaryPrecursors.LAVA_SCALE_ITEM_ID, settings.getLavaShardsPerScale());
    }

    private static ItemQuantities mergeSources(Map<ItemSource, ItemQuantities> snapshot, Set<ItemSource> counted) {
        ItemQuantities merged = ItemQuantities.EMPTY;

        for (ItemSource source : counted) {
            merged = merged.plus(snapshot.getOrDefault(source, ItemQuantities.EMPTY));
        }

        return merged;
    }

    /**
     * @return the counted sources nothing has been read from yet, in declaration order
     */
    private static Set<ItemSource> findUnreadSources(Map<ItemSource, ItemQuantities> snapshot,
                                                     Set<ItemSource> counted) {
        final Set<ItemSource> unread = EnumSet.noneOf(ItemSource.class);
        unread.addAll(counted);
        unread.removeAll(snapshot.keySet());
        return unread;
    }
}
