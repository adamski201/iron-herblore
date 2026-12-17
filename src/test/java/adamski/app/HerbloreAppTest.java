package adamski.app;

import adamski.domain.result.AlchemistAmuletOption;
import adamski.data.DegrimeMethod;
import adamski.data.Recipes;
import adamski.data.SecondaryPrecursors;
import adamski.domain.ItemQuantities;
import adamski.domain.route.RecipeGraph;
import adamski.domain.ItemSource;
import adamski.domain.route.RecipeSelection;
import adamski.domain.result.ChainResult;
import adamski.domain.result.ChainItemXp;
import adamski.domain.result.ChainRecipeXp;
import adamski.domain.balance.SecondaryBalance;
import adamski.domain.balance.SecondaryBalance.ChainContribution;
import adamski.domain.caviar.CaviarMixResult;
import adamski.domain.caviar.CaviarResult;
import net.runelite.api.gameval.ItemID;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Drives the whole pipeline against the real recipe table, so these numbers move if it does.
 */
public class HerbloreAppTest {
    private static final double DELTA = 0.0001;

    /**
     * r5 degrime 7.5, r20 unf 0, r44 defence potion 75. Terminal - caviar mixes are not a row.
     */
    private static final double GRIMY_RANARR_XP = 82.5;

    private static final RecipeGraph GRAPH = new RecipeGraph(Recipes.all());

    private HerbloreApp app;

    @Before
    public void setUp() {
        app = new HerbloreApp(new HerbloreStore(), GRAPH, SecondaryPrecursors.all());
    }

    @Test
    public void noResultUntilASourceIsRead() {
        assertNull(app.getResult());
    }

    @Test
    public void anUnchangedBankIsPublishedAgainOnceItemsAreForgotten() {
        final List<HerbloreResult> published = new ArrayList<>();
        app.addResultListener(published::add);
        bank(items(ItemID.UNIDENTIFIED_RANARR, 1));

        app.resetItems();
        assertNull(app.getResult());
        bank(items(ItemID.UNIDENTIFIED_RANARR, 1));

        assertEquals(2, published.size());
        assertEquals(GRIMY_RANARR_XP, published.get(1).getTotalXp(), DELTA);
    }

    @Test
    public void emptyBankIsZero() {
        final HerbloreResult result = bank(new HashMap<>());

        assertEquals(0, result.getTotalXp(), DELTA);
        assertTrue(result.getChainResults().isEmpty());
    }

    @Test
    public void terminalItemContributesNothing() {
        assertEquals(0, bank(items(ItemID.BRUTAL_1DOSE1DEFENSE, 4)).getTotalXp(), DELTA);
    }

    @Test
    public void grimyHerbIsWorthItsWholeChain() {
        final HerbloreResult result = bank(items(ItemID.UNIDENTIFIED_RANARR, 1));

        assertEquals(GRIMY_RANARR_XP, result.getTotalXp(), DELTA);
        assertEquals(7.5, xpByRecipe(result).get(5), DELTA);   // degrime
        assertEquals(75.0, xpByRecipe(result).get(44), DELTA); // defence potion
    }

    /**
     * Nothing is optimistic out of the box: caviar makes nothing until the player lists a mix.
     */
    @Test
    public void caviarMakesNothingUntilAMixIsListed() {
        final HerbloreResult result = bank(caviarAndPotions(10, ItemID._1DOSE1ENERGY, 100));

        assertEquals(0, result.getTotalXp(), DELTA);
        assertEquals(10, result.getCaviar().getCaviarLeft(), DELTA);
        assertTrue(result.getChainResults().isEmpty());
    }

    @Test
    public void caviarIsSpentDownTheList() {
        // r95 energy mix, 23xp; r99 prayer mix, 29xp. 6 energy doses make 3, the other 7 caviar go to prayer
        final Map<Integer, Integer> bank = caviarAndPotions(10, ItemID._1DOSE1ENERGY, 6);
        bank.put(ItemID._1DOSEPRAYERRESTORE, 100);
        bank(bank);

        app.setCaviarMixes(List.of(95, 99));

        final CaviarResult caviar = app.getResult().getCaviar();
        assertEquals(3, caviar.getMixResults().get(0).getRuns(), DELTA);
        assertEquals(7, caviar.getMixResults().get(1).getRuns(), DELTA);
        assertEquals(3 * 23 + 7 * 29, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void aPotionOnItsOwnMakesNoMix() {
        bank(items(ItemID._1DOSE1DEFENSE, 10));
        app.setCaviarMixes(List.of(96));

        assertEquals(0, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void anythingNotAMixIsKeptOffTheList() {
        final List<List<Integer>> told = listenForCaviar();

        app.setCaviarMixes(Arrays.asList(99, 44, 99, null, 95));

        assertEquals(List.of(List.of(99, 95)), told);
    }

    @Test
    public void anUnchangedListTellsNoOne() {
        app.setCaviarMixes(List.of(95));
        final List<List<Integer>> told = listenForCaviar();

        app.setCaviarMixes(List.of(95));

        assertTrue(told.isEmpty());
    }

    @Test
    public void aRestoredListIsNotSavedStraightBack() {
        final List<List<Integer>> told = listenForCaviar();
        bank(caviarAndPotions(4, ItemID._1DOSE1ENERGY, 100));

        app.restoreCaviarMixes(List.of(95, 12345));

        assertTrue(told.isEmpty());
        assertEquals(4 * 23, app.getResult().getTotalXp(), DELTA);
    }

    /**
     * The rows take their potions first; caviar gets what is left. 10 torstol on super combat need 40
     * super attacks, the irit row makes 30, and 50 are banked: 40 are left, two doses a mix.
     */
    @Test
    public void caviarGetsOnlyThePotionsTheRowsLeave() {
        final Map<Integer, Integer> bank = superCombats();
        bank.put(ItemID._1DOSE2ATTACK, 50);
        bank.put(ItemID.BRUT_CAVIAR, 100);
        app.setCaviarMixes(List.of(100));

        final HerbloreResult result = bank(bank);

        final CaviarMixResult superAttackMix = result.getCaviar().getMixResults().get(0);
        assertEquals(40, superAttackMix.getPotionDosesAvailable(), DELTA);
        assertEquals(20, superAttackMix.getRuns(), DELTA);
        assertTrue(superAttackMix.isLimitedByPotion());
        // the balance shows the rows' surplus, which is exactly what the mix had to work with
        assertEquals(40, superAttackEntryOf(bank).net(), DELTA);
    }

    @Test
    public void caviarCountsPotionsTheRowsMake() {
        // grimy ranarr goes to defence potions by default
        final Map<Integer, Integer> bank = items(ItemID.UNIDENTIFIED_RANARR, 10);
        bank.put(ItemID.BRUT_CAVIAR, 1_000);
        app.setCaviarMixes(List.of(96));

        final HerbloreResult result = bank(bank);
        final double defenceMade = result.getChainResults().get(0).getOutputQuantity();

        assertTrue(defenceMade > 0);
        assertEquals(defenceMade / 2, result.getCaviar().getMixResults().get(0).getRuns(), DELTA);

        app.applySettings(HerbloreSettings.DEFAULT.withChainProductsCounted(false));
        assertEquals(0, app.getResult().getCaviar().getMixResults().get(0).getRuns(), DELTA);
    }

    /**
     * The balance is the rows' alone: a potion only a mix uses could never be short, so it is left out.
     */
    @Test
    public void theMixesPotionsStayOutOfTheBalance() {
        bank(caviarAndPotions(10, ItemID._1DOSE1ENERGY, 100));
        app.setCaviarMixes(List.of(95));

        assertTrue(app.getResult().getSecondaryBalance().getEntries().isEmpty());
        assertEquals(20, app.getResult().getCaviar().getMixResults().get(0).getPotionDosesUsed(), DELTA);
    }

    @Test
    public void caviarXpIsInTheTotal() {
        final Map<Integer, Integer> bank = caviarAndPotions(4, ItemID._1DOSE1ENERGY, 100);
        bank.put(ItemID.UNIDENTIFIED_RANARR, 1);
        app.setCaviarMixes(List.of(95));

        assertEquals(GRIMY_RANARR_XP + 4 * 23, bank(bank).getTotalXp(), DELTA);
    }

    @Test
    public void zeroXpStepsAreOmittedFromTheBreakdown() {
        // r20 turns ranarr into ranarr unf and is worth nothing
        assertFalse(xpByRecipe(bank(items(ItemID.UNIDENTIFIED_RANARR, 1))).containsKey(20));
    }

    @Test
    public void totalIsTheSumOfTheBreakdown() {
        final HerbloreResult result = bank(items(ItemID.UNIDENTIFIED_RANARR, 13));

        final double summed = xpByRecipe(result).values().stream().mapToDouble(Double::doubleValue).sum();

        assertEquals(summed, result.getTotalXp(), DELTA);
    }

    @Test
    public void seedsCountAtTheDefaultYield() {
        // r122 yields DEFAULT_HERB_YIELD grimy ranarr and is itself worth no xp
        assertEquals(Recipes.DEFAULT_HERB_YIELD * GRIMY_RANARR_XP, bank(items(ItemID.RANARR_SEED, 1)).getTotalXp(), DELTA);
    }

    @Test
    public void aSeedYieldSettingReplacesTheDefault() {
        bank(items(ItemID.RANARR_SEED, 2));

        app.applySettings(HerbloreSettings.DEFAULT.withSeedYieldByItemId(Map.of(ItemID.RANARR_SEED, 10.0)));

        assertEquals(2 * 10.0 * GRIMY_RANARR_XP, app.getResult().getTotalXp(), DELTA);
    }

    /**
     * Seeds and frags left uncounted are as if not held - wherever they are held. Leaping sturgeon
     * are cut, not grown, so they still count.
     */
    @Test
    public void seedsLeftUncountedMatchABankWithoutThem() {
        final Map<Integer, Integer> bank = new HashMap<>();
        bank.put(ItemID.UNIDENTIFIED_RANARR, 3);
        bank.put(ItemID.BRUT_STURGEON, 4);
        bank.put(ItemID.CORAL_ELKHORN_FRAG, 2);

        final Map<ItemSource, ItemQuantities> sources = source(ItemSource.Bank, bank);
        sources.put(ItemSource.SeedVault, ItemQuantities.counted(items(ItemID.RANARR_SEED, 5)));
        app.updateItems(sources);
        app.applySettings(HerbloreSettings.DEFAULT.withSeedsCounted(false));

        final Map<Integer, Integer> withoutSeeds = new HashMap<>(bank);
        withoutSeeds.remove(ItemID.CORAL_ELKHORN_FRAG);
        final HerbloreApp seedless = new HerbloreApp(new HerbloreStore(), GRAPH, SecondaryPrecursors.all());
        final Map<ItemSource, ItemQuantities> drained = source(ItemSource.Bank, withoutSeeds);
        drained.put(ItemSource.SeedVault, ItemQuantities.EMPTY); // read, and found empty
        seedless.updateItems(drained);

        assertEquals(seedless.getResult(), app.getResult());
    }

    @Test
    public void countingSeedsAgainRestoresTheirXp() {
        final double counted = bank(items(ItemID.RANARR_SEED, 2)).getTotalXp();

        app.applySettings(HerbloreSettings.DEFAULT.withSeedsCounted(false));
        assertEquals(0, app.getResult().getTotalXp(), DELTA);

        app.applySettings(HerbloreSettings.DEFAULT);
        assertEquals(counted, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void prescriptionGogglesSavingCaviarMakeMoreMixes() {
        bank(caviarAndPotions(9, ItemID._1DOSE1ENERGY, 100));
        app.setCaviarMixes(List.of(95));

        app.applySettings(HerbloreSettings.DEFAULT.withPrescriptionGogglesUsed(true));

        // r95 energy mix, 23xp a run, and 9 caviar now run 10 times
        assertEquals(230.0, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void prescriptionGogglesSavingASecondaryLeaveXpAlone() {
        // torstol's default route ends at r60 zamorak brew, which saves the jangerberries
        final HerbloreResult before = bank(items(ItemID.TORSTOL, 10));

        app.applySettings(HerbloreSettings.DEFAULT.withPrescriptionGogglesUsed(true));
        final ChainResult after = app.getResult().getChainResults().get(0);

        assertEquals(before.getTotalXp(), app.getResult().getTotalXp(), DELTA);
        assertEquals(9.0, after.getSecondaryDemand().get(ItemID.JANGERBERRIES), DELTA);
    }

    @Test
    public void theDegrimeSpellHalvesTheCleaningXp() {
        bank(items(ItemID.UNIDENTIFIED_RANARR, 1));

        app.applySettings(HerbloreSettings.DEFAULT.withDegrimeMethod(DegrimeMethod.SPELL));

        // r5 degrime is 7.5 of the 82.5, so half of it goes
        assertEquals(GRIMY_RANARR_XP - 3.75, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void zahurCleaningGivesNoCleaningXpButKeepsTheRestOfTheChain() {
        bank(items(ItemID.UNIDENTIFIED_RANARR, 1));

        app.applySettings(HerbloreSettings.DEFAULT.withDegrimeMethod(DegrimeMethod.ZAHUR));

        assertEquals(GRIMY_RANARR_XP - 7.5, app.getResult().getTotalXp(), DELTA);
        assertEquals(1, app.getResult().getChainResults().size());
    }

    /**
     * r44, ranarr unf to a 3-dose defence potion, 75xp.
     */
    private static final int DEFENCE_RECIPE = 44;

    /**
     * r87, super energy to stamina a dose at a time, then r89 to extended stamina, 27.5xp a dose.
     */
    private static final int STAMINA_RECIPE = 87;
    private static final int EXTENDED_STAMINA_RECIPE = 89;

    @Test
    public void theAmuletAddsDosesButNoXpToItsOwnRecipe() {
        useAmulet();
        final double before = bank(items(ItemID.RANARRVIAL, 10)).getTotalXp();

        app.setAmuletDoses(DEFENCE_RECIPE, 3);
        final HerbloreResult result = app.getResult();

        assertEquals(31.5, result.getChainResults().get(0).getOutputQuantity(), DELTA); // 30 + 10 × 0.15
        assertEquals(before, result.getTotalXp(), DELTA);
        assertEquals(1.5, result.getAmuletCharges(), DELTA);
        assertEquals(Set.of(ItemID.RANARRVIAL), result.getAmuletChainRootItemIds());
    }

    /**
     * Upgrading smaller potions makes more doses, which the next recipe turns into xp.
     */
    @Test
    public void theSizeUpgradedChangesTheDosesAndTheXpAfter() {
        useAmulet();
        bank(items(ItemID._1DOSE2ENERGY, 30));

        app.setAmuletDoses(STAMINA_RECIPE, 3);
        assertEquals(1.5, app.getResult().getAmuletCharges(), DELTA);
        assertEquals(31.5 * 27.5, xpByRecipe(app.getResult()).get(EXTENDED_STAMINA_RECIPE), DELTA);

        app.setAmuletDoses(STAMINA_RECIPE, 1);
        assertEquals(4.5, app.getResult().getAmuletCharges(), DELTA);
        assertEquals(34.5 * 27.5, xpByRecipe(app.getResult()).get(EXTENDED_STAMINA_RECIPE), DELTA);
    }

    @Test
    public void onlyPotionsTheBankMakesAreOffered() {
        useAmulet();
        assertTrue(bank(items(ItemID.BRUTAL_1DOSE1DEFENSE, 4)).getAmuletOptions().isEmpty());

        final List<AlchemistAmuletOption> options = bank(items(ItemID.RANARRVIAL, 10)).getAmuletOptions();

        assertEquals(1, options.size());
        assertEquals(DEFENCE_RECIPE, options.get(0).getRecipeId());
        assertEquals(ItemID._1DOSE1DEFENSE, options.get(0).getProductItemId());
        assertFalse(options.get(0).isUsed());
    }

    @Test
    public void anUpgradeOffersEverySizeAndAWholePotionOnlyThree() {
        useAmulet();
        bank(items(ItemID._1DOSE2ENERGY, 30));

        final AlchemistAmuletOption stamina = app.getResult().getAmuletOptions().stream()
                .filter(option -> option.getRecipeId() == STAMINA_RECIPE)
                .findFirst().orElseThrow();
        assertEquals(List.of(3, 2, 1), stamina.getDosesPerPotionOptions());

        assertEquals(List.of(3), bank(items(ItemID.RANARRVIAL, 10)).getAmuletOptions().get(0).getDosesPerPotionOptions());
    }

    /**
     * Switched off, the choices are kept but count for nothing, and none are offered - so nothing
     * hidden changes the numbers.
     */
    @Test
    public void switchedOffTheAmuletAddsNothingButKeepsItsChoices() {
        useAmulet();
        final double before = bank(items(ItemID.RANARRVIAL, 10)).getChainResults().get(0).getOutputQuantity();
        app.setAmuletDoses(DEFENCE_RECIPE, 3);

        app.applySettings(HerbloreSettings.DEFAULT);

        assertEquals(before, app.getResult().getChainResults().get(0).getOutputQuantity(), DELTA);
        assertEquals(0, app.getResult().getAmuletCharges(), DELTA);
        assertTrue(app.getResult().getAmuletOptions().isEmpty());
        assertTrue(app.getResult().getAmuletChainRootItemIds().isEmpty());

        useAmulet();
        assertEquals(1.5, app.getResult().getAmuletCharges(), DELTA);
    }

    @Test
    public void aSizeTheRecipeCannotBeMadeInIsRefused() {
        useAmulet();
        bank(items(ItemID.RANARRVIAL, 10));
        final List<Map<Integer, Integer>> told = listenForAmulet();

        app.setAmuletDoses(DEFENCE_RECIPE, 1); // a whole potion is always 3
        app.setAmuletDoses(999, 3);           // no such recipe

        assertTrue(told.isEmpty());
        assertEquals(0, app.getResult().getAmuletCharges(), DELTA);
    }

    @Test
    public void aChangeIsToldButARestoreIsNot() {
        useAmulet();
        final List<Map<Integer, Integer>> told = listenForAmulet();

        app.setAmuletDoses(DEFENCE_RECIPE, 3);
        app.restoreAmuletDoses(Map.of(STAMINA_RECIPE, 2));

        assertEquals(List.of(Map.of(DEFENCE_RECIPE, 3)), told);
    }

    @Test
    public void aRestoredChoiceTheTableNoLongerAllowsIsDropped() {
        useAmulet();
        bank(items(ItemID.RANARRVIAL, 10));

        app.restoreAmuletDoses(Map.of(DEFENCE_RECIPE, 3, STAMINA_RECIPE, 4, 999, 3));

        assertEquals(1.5, app.getResult().getAmuletCharges(), DELTA);
    }

    @Test
    public void switchingTheAmuletOffRemovesItsDoses() {
        useAmulet();
        final double before = bank(items(ItemID.RANARRVIAL, 10)).getChainResults().get(0).getOutputQuantity();

        app.setAmuletDoses(DEFENCE_RECIPE, 3);
        app.clearAmuletDoses(DEFENCE_RECIPE);

        assertEquals(before, app.getResult().getChainResults().get(0).getOutputQuantity(), DELTA);
        assertTrue(app.getResult().getAmuletChainRootItemIds().isEmpty());
    }

    @Test
    public void aSeedYieldOnlyChangesItsOwnHerb() {
        bank(items(ItemID.AVANTOE_SEED, 1));
        final double before = app.getResult().getTotalXp();

        app.applySettings(HerbloreSettings.DEFAULT.withSeedYieldByItemId(Map.of(ItemID.RANARR_SEED, 10.0)));

        assertEquals(before, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void firstRecipeInTableOrderWins() {
        // Torstol feeds r30 (unf) and r81 (super combat); r30 wins, so r60 zamorak brew follows
        final Map<Integer, Double> xp = xpByRecipe(bank(items(ItemID.TORSTOL, 1)));

        assertTrue(xp.containsKey(60));
        assertFalse(xp.containsKey(81));
    }

    @Test
    public void firstRecipeWinsWhenBothCandidatesAreZeroXp() {
        // Toadflax feeds r21 and r32, both 0xp; r21 wins, so r45 agility follows, not r66 antidote+
        final Map<Integer, Double> xp = xpByRecipe(bank(items(ItemID.TOADFLAX, 1)));

        assertTrue(xp.containsKey(45));
        assertFalse(xp.containsKey(66));
    }

    @Test
    public void secondaryOnlyItemsAreIgnored() {
        assertEquals(0, bank(items(ItemID.SNAPE_GRASS, 100)).getTotalXp(), DELTA);
    }

    @Test
    public void secondaryDemandComesFromTheSameRuns() {
        // One grimy ranarr runs r20 once (vial of water) and r44 once (white berries)
        final SecondaryBalance balance = bankBalance(items(ItemID.UNIDENTIFIED_RANARR, 1));

        assertEquals(1.0, balance.getDemanded().get(ItemID.VIAL_WATER), DELTA);
        assertEquals(1.0, balance.getDemanded().get(ItemID.WHITE_BERRIES), DELTA);
    }

    @Test
    public void owningTheSecondaryClearsTheShortfall() {
        final Map<Integer, Integer> bank = items(ItemID.UNIDENTIFIED_RANARR, 4);
        bank.put(ItemID.WHITE_BERRIES, 10);

        final SecondaryBalance balance = bankBalance(bank);

        assertEquals(-4.0, balance.getNet().get(ItemID.VIAL_WATER), DELTA); // none held
        assertEquals(6.0, balance.getNet().get(ItemID.WHITE_BERRIES), DELTA); // 10 held, 4 needed
    }

    @Test
    public void partitioningTheBankDoesNotChangeTheTotal() {
        final Map<Integer, Integer> bank = items(ItemID.UNIDENTIFIED_RANARR, 1);
        bank.put(ItemID.RANARRVIAL, 1);

        final HerbloreResult result = bank(bank);

        assertEquals(GRIMY_RANARR_XP + 75.0, result.getTotalXp(), DELTA);
        assertEquals(150.0, xpByRecipe(result).get(44), DELTA); // one run from each banked item
    }

    @Test
    public void everyMaturityOfAHerbIsAStageOnOneRow() {
        final Map<Integer, Integer> bank = items(ItemID.RANARR_SEED, 2);
        bank.put(ItemID.UNIDENTIFIED_RANARR, 40);
        bank.put(ItemID.RANARRVIAL, 25);

        app.updateItems(source(ItemSource.Bank, bank));

        final ChainResult ranarr = app.getResult().getChainResults().get(0);

        assertEquals(Arrays.asList(ItemID.RANARR_SEED, ItemID.UNIDENTIFIED_RANARR, ItemID.RANARRVIAL),
                ranarr.getItemContributions().stream().map(ChainItemXp::getItemId).collect(Collectors.toList()));
    }

    @Test
    public void anItemThatCannotReachTheChosenProductGetsItsOwnRow() {
        final Map<Integer, Integer> bank = items(ItemID.CADANTINE, 10);
        bank.put(ItemID.CADANTINE_BLOODVIAL, 4);

        app.updateItems(source(ItemSource.Bank, bank));

        final Map<Integer, Integer> entryByTerminal = app.getResult().getChainResults().stream()
                .collect(Collectors.toMap(ChainResult::getProductItemId, ChainResult::getRootItemId));

        assertEquals(Integer.valueOf(ItemID.CADANTINE), entryByTerminal.get(ItemID._1DOSE2DEFENSE));
        assertEquals(Integer.valueOf(ItemID.CADANTINE_BLOODVIAL), entryByTerminal.get(ItemID._1DOSEBASTION));
    }

    @Test
    public void aRowKnowsHowMuchItMakesAndWhatItCosts() {
        // One grimy ranarr runs r44 once, making 3 doses of defence potion from 1 white berry
        app.updateItems(source(ItemSource.Bank, items(ItemID.UNIDENTIFIED_RANARR, 1)));

        final ChainResult ranarr = app.getResult().getChainResults().get(0);

        assertEquals(3.0, ranarr.getOutputQuantity(), DELTA);
        assertEquals(1.0, ranarr.getSecondaryDemand().get(ItemID.WHITE_BERRIES), DELTA);
        assertEquals(1.0, ranarr.getItemContributions().get(0).getQuantity(), DELTA);
    }

    @Test
    public void aChainIsOneRowEvenWhereItCrossesIntoAnotherPotion() {
        // Harralander runs to stat restore and on into guthix balance - one chain, one result
        app.updateItems(source(ItemSource.Bank, items(ItemID.UNIDENTIFIED_HARRALANDER, 20)));

        assertEquals(1, app.getResult().getChainResults().size());
        assertEquals(ItemID.UNIDENTIFIED_HARRALANDER, app.getResult().getChainResults().get(0).getRootItemId());
    }

    @Test
    public void caviarAndSturgeonRootNoRow() {
        final Map<Integer, Integer> bank = items(ItemID.UNIDENTIFIED_HARRALANDER, 20);
        bank.put(ItemID.BRUT_CAVIAR, 10);
        bank.put(ItemID.BRUT_STURGEON, 10);

        app.updateItems(source(ItemSource.Bank, bank));

        final Set<Integer> entries = app.getResult().getChainResults().stream()
                .map(ChainResult::getRootItemId)
                .collect(Collectors.toSet());

        assertEquals(Set.of(ItemID.UNIDENTIFIED_HARRALANDER), entries);
    }


    @Test
    public void theResultCarriesTheCurrentXp() {
        app.updateCurrentXp(1_000);
        bank(items(ItemID.RANARR_SEED, 1));

        assertEquals(1_000, app.getResult().getCurrentXp());
    }

    @Test
    public void anXpDropRepublishes() {
        bank(items(ItemID.RANARR_SEED, 1));
        final HerbloreResult before = app.getResult();

        app.updateCurrentXp(2_000);

        assertNotEquals(before, app.getResult());
        assertEquals(2_000, app.getResult().getCurrentXp());
    }

    @Test
    public void anUnchangedXpPublishesNothing() {
        app.updateCurrentXp(2_000);
        bank(items(ItemID.RANARR_SEED, 1));
        final HerbloreResult before = app.getResult();

        app.updateCurrentXp(2_000);

        assertSame(before, app.getResult());
    }

    @Test
    public void seedVaultCounts() {
        app.updateItems(source(ItemSource.SeedVault, items(ItemID.RANARR_SEED, 1)));

        assertEquals(Recipes.DEFAULT_HERB_YIELD * GRIMY_RANARR_XP, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void inventoryCounts() {
        app.updateItems(source(ItemSource.Inventory, items(ItemID.UNIDENTIFIED_RANARR, 1)));

        assertEquals(GRIMY_RANARR_XP, app.getResult().getTotalXp(), DELTA);
    }

    /**
     * The client sends the bank and the inventory together when items move between them, so a
     * withdrawal leaves the total as it was rather than dipping until the herbs come back.
     */
    @Test
    public void withdrawingToTheInventoryKeepsTheTotal() {
        app.updateItems(source(ItemSource.Bank, items(ItemID.UNIDENTIFIED_RANARR, 2)));
        final double before = app.getResult().getTotalXp();

        final Map<ItemSource, ItemQuantities> withdrawal = new EnumMap<>(ItemSource.class);
        withdrawal.put(ItemSource.Bank, ItemQuantities.counted(items(ItemID.UNIDENTIFIED_RANARR, 1)));
        withdrawal.put(ItemSource.Inventory, ItemQuantities.counted(items(ItemID.UNIDENTIFIED_RANARR, 1)));
        app.updateItems(withdrawal);

        assertEquals(before, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void aSourceLeftOutIsNotCounted() {
        app.applySettings(HerbloreSettings.DEFAULT.withCountedSources(Set.of(ItemSource.Inventory)));

        assertEquals(0, bank(items(ItemID.UNIDENTIFIED_RANARR, 1)).getTotalXp(), DELTA);
    }

    /**
     * A source left out is still read and kept, so putting it back needs no reopening.
     */
    @Test
    public void aSourcePutBackCountsWhatWasAlreadyRead() {
        app.applySettings(HerbloreSettings.DEFAULT.withCountedSources(Set.of(ItemSource.Inventory)));
        bank(items(ItemID.UNIDENTIFIED_RANARR, 1));

        app.applySettings(HerbloreSettings.DEFAULT);

        assertEquals(GRIMY_RANARR_XP, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void unreadSourcesAreTheCountedOnesNothingWasReadFrom() {
        app.applySettings(HerbloreSettings.DEFAULT.withCountedSources(
                Set.of(ItemSource.Bank, ItemSource.SeedVault, ItemSource.Inventory)));

        app.updateItems(source(ItemSource.Inventory, items(ItemID.UNIDENTIFIED_RANARR, 1)));
        assertEquals(Set.of(ItemSource.Bank, ItemSource.SeedVault), app.getResult().getUnreadSources());

        bank(items(ItemID.UNIDENTIFIED_RANARR, 1));
        assertEquals(Set.of(ItemSource.SeedVault), app.getResult().getUnreadSources());
    }

    /**
     * Reading a source that turns out to be empty still counts as read.
     */
    @Test
    public void anEmptySourceIsRead() {
        bank(new HashMap<>());

        assertFalse(app.getResult().getUnreadSources().contains(ItemSource.Bank));
    }

    @Test
    public void countedSourcesAreSummedTogether() {
        final Map<ItemSource, ItemQuantities> snapshot = new EnumMap<>(ItemSource.class);
        snapshot.put(ItemSource.Bank, ItemQuantities.counted(items(ItemID.UNIDENTIFIED_RANARR, 1)));
        snapshot.put(ItemSource.PotionStorage, ItemQuantities.counted(items(ItemID.UNIDENTIFIED_RANARR, 1)));

        app.updateItems(snapshot);

        assertEquals(2 * GRIMY_RANARR_XP, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void resultCoversEverySourceSeenSoFarNotJustTheChangedOne() {
        app.updateItems(source(ItemSource.Bank, items(ItemID.UNIDENTIFIED_RANARR, 1)));
        app.updateItems(source(ItemSource.PotionStorage, items(ItemID.UNIDENTIFIED_RANARR, 1)));

        assertEquals(2 * GRIMY_RANARR_XP, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void unchangedUpdateLeavesTheResultAlone() {
        app.updateItems(source(ItemSource.Bank, items(ItemID.UNIDENTIFIED_RANARR, 1)));
        final HerbloreResult first = app.getResult();

        app.updateItems(source(ItemSource.Bank, items(ItemID.UNIDENTIFIED_RANARR, 1)));

        assertEquals(first, app.getResult());
    }

    @Test
    public void selectingAProductReroutesTheChain() {
        final ChainResult before = bank(items(ItemID.UNIDENTIFIED_AVANTOE, 1)).getChainResults().get(0);
        assertEquals(ItemID._1DOSEFISHERSPOTION, before.getProductItemId());

        app.selectProduct(before.getRootItemId(), ItemID._1DOSEHUNTING);

        final ChainResult after = app.getResult().getChainResults().get(0);
        assertEquals(ItemID._1DOSEHUNTING, after.getProductItemId());
        assertNotEquals(before.getXp(), after.getXp(), DELTA);
    }

    /**
     * The whole point of storing a step against an item rather than a destination against a chain.
     * The chain is rooted at the seed while there are seeds and at the grimy herb once they are
     * gone, but the step that does the choosing sits on the unf vial and never moves.
     */
    @Test
    public void aSelectionSurvivesTheBankDraining() {
        final ChainResult withSeeds = bank(items(ItemID.AVANTOE_SEED, 10)).getChainResults().get(0);
        assertEquals(ItemID.AVANTOE_SEED, withSeeds.getRootItemId());

        app.selectProduct(withSeeds.getRootItemId(), ItemID._1DOSEHUNTING);

        final ChainResult drained = bank(items(ItemID.UNIDENTIFIED_AVANTOE, 20)).getChainResults().get(0);

        assertEquals(ItemID.UNIDENTIFIED_AVANTOE, drained.getRootItemId());
        assertEquals("the choice outlives the item that made it", ItemID._1DOSEHUNTING, drained.getProductItemId());
    }

    @Test
    public void aRowSetToMakeNothingIsWorthNothingButStaysListed() {
        final ChainResult ranarr = bank(items(ItemID.UNIDENTIFIED_RANARR, 10)).getChainResults().get(0);

        app.selectProduct(ranarr.getRootItemId(), ranarr.getRootItemId());

        final HerbloreResult switchedOff = app.getResult();
        assertEquals(0, switchedOff.getTotalXp(), DELTA);
        assertEquals(1, switchedOff.getChainResults().size());
        assertEquals(ItemID.UNIDENTIFIED_RANARR, switchedOff.getChainResults().get(0).getProductItemId());
    }

    /**
     * Stopping avantoe at the clean herb leaves the clean herb told to stop. Once the seeds are gone
     * it is all that is left, and it still needs a row to undo that choice from.
     */
    @Test
    public void aStoppedHerbKeepsItsRowOnceTheBankDrains() {
        final ChainResult withSeeds = bank(items(ItemID.AVANTOE_SEED, 10)).getChainResults().get(0);
        app.selectProduct(withSeeds.getRootItemId(), ItemID.AVANTOE);

        final List<ChainResult> drained = bank(items(ItemID.AVANTOE, 20)).getChainResults();

        assertEquals(1, drained.size());
        assertEquals(ItemID.AVANTOE, drained.get(0).getRootItemId());
        assertEquals(ItemID.AVANTOE, drained.get(0).getProductItemId());
        assertEquals(0, drained.get(0).getXp(), DELTA);
    }

    /**
     * Super antifire and extended antifire both end at extended super antifire but neither can
     * become the other, so they are two chains and must not share a choice.
     */
    @Test
    public void independentChainsEndingAtOneProductAreKeptApart() {
        final Map<Integer, Integer> both = items(ItemID._1DOSE3ANTIDRAGON, 4);
        both.put(ItemID._1DOSE2ANTIDRAGON, 4);

        final List<ChainResult> chains = bank(both).getChainResults();

        assertEquals(2, chains.size());
        assertEquals(chains.get(0).getProductItemId(), chains.get(1).getProductItemId());
        assertNotEquals(chains.get(0).getRootItemId(), chains.get(1).getRootItemId());
    }

    /**
     * Torstol reaches super combat directly and through the unf vial, so choosing it on the torstol
     * row leaves banked torstol vials off the route entirely. They root a row of their own and take
     * their own choice - which one selection per chain could not express, because both rows sit on
     * the same chain.
     */
    @Test
    public void twoRowsOnOneHerbCanBothBeSetToTheSameProduct() {
        final Map<Integer, Integer> both = items(ItemID.TORSTOL, 10);
        both.put(ItemID.TORSTOLVIAL, 10);
        bank(both);

        app.selectProduct(ItemID.TORSTOL, ItemID._1DOSE2COMBAT);
        app.selectProduct(ItemID.TORSTOLVIAL, ItemID._1DOSE2COMBAT);

        final List<ChainResult> chains = app.getResult().getChainResults();

        assertEquals(2, chains.size());
        assertEquals(ItemID._1DOSE2COMBAT, chains.get(0).getProductItemId());
        assertEquals(ItemID._1DOSE2COMBAT, chains.get(1).getProductItemId());
    }

    /**
     * Stopping the seed row at the clean herb leaves banked unf vials below the cut. They root a row
     * of their own and hold a choice the row above cannot overwrite.
     */
    @Test
    public void aRowBelowACutHoldsAChoiceOfItsOwn() {
        final Map<Integer, Integer> both = items(ItemID.AVANTOE_SEED, 10);
        both.put(ItemID.AVANTOEVIAL, 100);
        bank(both);

        app.selectProduct(ItemID.AVANTOE_SEED, ItemID.AVANTOE);
        app.selectProduct(ItemID.AVANTOEVIAL, ItemID._1DOSEHUNTING);

        final List<ChainResult> chains = app.getResult().getChainResults();

        assertEquals(2, chains.size());
        assertEquals(ItemID.AVANTOE, chains.get(0).getProductItemId());
        assertEquals(ItemID._1DOSEHUNTING, chains.get(1).getProductItemId());
    }

    /**
     * A product the row cannot reach names no route, so there is nothing to store.
     */
    @Test
    public void selectingAnUnreachableProductChangesNothing() {
        final ChainResult before = bank(items(ItemID.UNIDENTIFIED_AVANTOE, 1)).getChainResults().get(0);

        app.selectProduct(ItemID.UNIDENTIFIED_AVANTOE, ItemID.AVANTOE_SEED);

        assertEquals(before, app.getResult().getChainResults().get(0));
    }

    @Test
    public void aSelectionMadeBeforeAnySourceIsReadPublishesNothing() {
        app.selectProduct(ItemID.AVANTOE_SEED, ItemID._1DOSEHUNTING);

        assertNull(app.getResult());
    }

    @Test
    public void puttingAChainBackOnItsDefaultRestoresTheDefaultProduct() {
        final ChainResult chain = bank(items(ItemID.UNIDENTIFIED_AVANTOE, 1)).getChainResults().get(0);

        app.selectProduct(chain.getRootItemId(), ItemID._1DOSEHUNTING);
        app.selectProduct(chain.getRootItemId(), RecipeSelection.DEFAULT);

        assertEquals(ItemID._1DOSEFISHERSPOTION, app.getResult().getChainResults().get(0).getProductItemId());
    }

    @Test
    public void aPickTellsSelectionListeners() {
        final List<RecipeSelection> told = listenForSelections();
        bank(items(ItemID.UNIDENTIFIED_AVANTOE, 1));

        app.selectProduct(ItemID.UNIDENTIFIED_AVANTOE, ItemID._1DOSEHUNTING);

        assertEquals(1, told.size());
        assertEquals(pickedAvantoeHunting(), told.get(0));
    }

    @Test
    public void aPickThatChangesNothingTellsNobody() {
        final List<RecipeSelection> told = listenForSelections();
        bank(items(ItemID.UNIDENTIFIED_AVANTOE, 1));

        app.selectProduct(ItemID.UNIDENTIFIED_AVANTOE, ItemID._1DOSEHUNTING);
        app.selectProduct(ItemID.UNIDENTIFIED_AVANTOE, ItemID._1DOSEHUNTING);

        assertEquals(1, told.size());
    }

    /**
     * No result is published before the first bank read, but the pick is real and must be saved.
     */
    @Test
    public void aPickBeforeAnySourceIsReadIsStillTold() {
        final List<RecipeSelection> told = listenForSelections();

        app.selectProduct(ItemID.UNIDENTIFIED_AVANTOE, ItemID._1DOSEHUNTING);

        assertEquals(1, told.size());
    }

    /**
     * A restored selection came from whoever saved it, so they are not told to save it again.
     */
    @Test
    public void aRestoreTellsNobody() {
        final List<RecipeSelection> told = listenForSelections();

        app.restoreSelection(pickedAvantoeHunting());

        assertTrue(told.isEmpty());
    }

    @Test
    public void aSelectionRestoredBeforeAnySourceIsReadTakesEffectOnTheFirstRead() {
        app.restoreSelection(pickedAvantoeHunting());

        assertNull(app.getResult());
        assertEquals(ItemID._1DOSEHUNTING,
                bank(items(ItemID.UNIDENTIFIED_AVANTOE, 1)).getChainResults().get(0).getProductItemId());
    }

    @Test
    public void aSelectionRestoredAfterAReadIsPublished() {
        bank(items(ItemID.UNIDENTIFIED_AVANTOE, 1));

        app.restoreSelection(pickedAvantoeHunting());

        assertEquals(ItemID._1DOSEHUNTING, app.getResult().getChainResults().get(0).getProductItemId());
    }

    /**
     * Switching to an account with nothing saved restores the defaults - the last account's
     * choices do not carry over.
     */
    @Test
    public void restoringTheDefaultsUndoesEveryPick() {
        bank(items(ItemID.UNIDENTIFIED_AVANTOE, 1));
        app.selectProduct(ItemID.UNIDENTIFIED_AVANTOE, ItemID._1DOSEHUNTING);

        app.restoreSelection(RecipeSelection.ALL_DEFAULT);

        assertEquals(ItemID._1DOSEFISHERSPOTION, app.getResult().getChainResults().get(0).getProductItemId());
    }

    @Test
    public void birdNestsCountTowardsCrushedNests() {
        final Map<Integer, Integer> bank = items(ItemID.TOADFLAXVIAL, 10);
        bank.put(ItemID.CRUSHED_BIRD_NEST, 3);
        bank.put(ItemID.BIRD_NEST_EMPTY, 2);
        bank.put(ItemID.BIRD_NEST_SEEDS_JAN2019, 2);

        assertEquals(-3.0, brewBalance(bank).getNet().get(ItemID.CRUSHED_BIRD_NEST), DELTA);
    }

    /**
     * Antifire into extended antifire takes a lava shard per dose; the scales cover it at whatever
     * the player says one grinds into.
     */
    @Test
    public void aLavaShardYieldSettingReplacesTheDefault() {
        final Map<Integer, Integer> bank = items(ItemID._1DOSE1ANTIDRAGON, 40);
        bank.put(ItemID.LAVA_SCALE, 10);
        final double atTheDefault = bank(bank).getSecondaryBalance().getNet().get(ItemID.LAVA_SHARD);

        app.applySettings(HerbloreSettings.DEFAULT.withLavaShardsPerScale(6.0));

        final double atSix = app.getResult().getSecondaryBalance().getNet().get(ItemID.LAVA_SHARD);
        assertEquals(10 * (6.0 - SecondaryPrecursors.DEFAULT_LAVA_SHARDS_PER_SCALE), atSix - atTheDefault, DELTA);
    }

    @Test
    public void bankedPrecursorsRootNoRow() {
        final HerbloreResult result = bank(items(ItemID.BIRD_NEST_EMPTY, 50));

        assertTrue(result.getChainResults().isEmpty());
        assertEquals(0, result.getTotalXp(), DELTA);
    }

    @Test
    public void notCountingPrecursorsRepublishesWithoutThem() {
        final Map<Integer, Integer> bank = items(ItemID.TOADFLAXVIAL, 10);
        bank.put(ItemID.BIRD_NEST_EMPTY, 4);
        final double xp = brew(bank).getTotalXp();
        final List<HerbloreResult> published = listenForResults();

        app.applySettings(HerbloreSettings.DEFAULT.withPrecursorsCounted(false));

        assertEquals(1, published.size());
        assertEquals(-10.0, published.get(0).getSecondaryBalance().getNet().get(ItemID.CRUSHED_BIRD_NEST), DELTA);
        assertEquals(xp, published.get(0).getTotalXp(), DELTA); // only the balance moves
    }

    @Test
    public void countingPrecursorsAgainChangesNothingUntilItIsOff() {
        brew(items(ItemID.TOADFLAXVIAL, 10));
        final List<HerbloreResult> published = listenForResults();

        app.applySettings(HerbloreSettings.DEFAULT.withPrecursorsCounted(true)); // already on

        assertTrue(published.isEmpty());
    }

    @Test
    public void notCountingPrecursorsBeforeAnySourceIsReadPublishesNothing() {
        final List<HerbloreResult> published = listenForResults();

        app.applySettings(HerbloreSettings.DEFAULT.withPrecursorsCounted(false));
        assertTrue(published.isEmpty());

        final Map<Integer, Integer> bank = items(ItemID.TOADFLAXVIAL, 10);
        bank.put(ItemID.BIRD_NEST_EMPTY, 4);
        assertEquals(-10.0, brewBalance(bank).getNet().get(ItemID.CRUSHED_BIRD_NEST), DELTA);
    }

    @Test
    public void superAttacksFromIritCountTowardsSuperCombats() {
        // 10 torstol to super combat need 40 doses of super attack; 10 irit vials make 30
        final SecondaryBalance.BalanceEntry entry = superAttackEntryOf(superCombats());

        assertEquals(40.0, entry.getQtyDemanded(), DELTA);
        assertEquals(List.of(new ChainContribution(ItemID.IRITVIAL, 30.0)), entry.getChainContributions());
        assertEquals(-10.0, entry.net(), DELTA);
    }

    @Test
    public void bankedSuperAttacksAreHeldNotMade() {
        final Map<Integer, Integer> bank = superCombats();
        bank.put(ItemID._1DOSE2ATTACK, 4);

        final SecondaryBalance.BalanceEntry entry = superAttackEntryOf(bank);

        assertEquals(4.0, entry.getQtyHeld(), DELTA);
        assertEquals(30.0, entry.totalFromChains(), DELTA);
        assertEquals(-6.0, entry.net(), DELTA);
    }

    @Test
    public void aRowSetToMakeNothingMakesNoSecondary() {
        app.selectProduct(ItemID.IRITVIAL, ItemID.IRITVIAL);

        final SecondaryBalance.BalanceEntry entry = superAttackEntryOf(superCombats());

        assertTrue(entry.getChainContributions().isEmpty());
        assertEquals(-40.0, entry.net(), DELTA);
    }

    @Test
    public void notCountingChainProductsRepublishesWithoutThem() {
        superAttackEntryOf(superCombats());
        final List<HerbloreResult> published = listenForResults();

        app.applySettings(HerbloreSettings.DEFAULT.withChainProductsCounted(false));

        assertEquals(1, published.size());
        assertEquals(-40.0, published.get(0).getSecondaryBalance().getNet().get(ItemID._1DOSE2ATTACK), DELTA);
    }

    @Test
    public void bankedSturgeonCountsAsCaviar() {
        final Map<Integer, Integer> bank = caviarAndPotions(5, ItemID._1DOSE1ENERGY, 100);
        bank.put(ItemID.BRUT_STURGEON, 10);
        app.setCaviarMixes(List.of(95));

        final CaviarResult caviar = bank(bank).getCaviar();

        assertEquals(15, caviar.caviarAvailable(), DELTA);
        assertEquals(10, caviar.getCaviarFromSturgeon(), DELTA);
        assertEquals(15 * 23, caviar.getXp(), DELTA);
    }

    @Test
    public void caviarLeftUncountedMakesNothingButKeepsTheList() {
        final Map<Integer, Integer> bank = caviarAndPotions(5, ItemID._1DOSE1ENERGY, 100);
        bank.put(ItemID.BRUT_STURGEON, 10);
        app.setCaviarMixes(List.of(95));
        final double withCaviar = bank(bank).getTotalXp();

        app.applySettings(HerbloreSettings.DEFAULT.withCaviarCounted(false));
        final HerbloreResult without = app.getResult();

        assertEquals(CaviarResult.EMPTY, without.getCaviar());
        assertEquals(withCaviar - 15 * 23, without.getTotalXp(), DELTA);

        app.applySettings(HerbloreSettings.DEFAULT);
        assertEquals(15 * 23, app.getResult().getCaviar().getXp(), DELTA);
    }

    @Test
    public void sturgeonLeftUncountedLeavesOnlyTheCaviar() {
        final Map<Integer, Integer> bank = caviarAndPotions(5, ItemID._1DOSE1ENERGY, 100);
        bank.put(ItemID.BRUT_STURGEON, 10);
        app.setCaviarMixes(List.of(95));
        bank(bank);

        app.applySettings(HerbloreSettings.DEFAULT.withSturgeonCounted(false));
        final CaviarResult caviar = app.getResult().getCaviar();

        assertEquals(5, caviar.caviarAvailable(), DELTA);
        assertEquals(0, caviar.getCaviarFromSturgeon(), DELTA);
        assertEquals(5 * 23, caviar.getXp(), DELTA);
    }

    @Test
    public void aLowerCaviarSuccessRateScalesTheSturgeonsXp() {
        app.setCaviarMixes(List.of(95));
        final Map<Integer, Integer> bank = items(ItemID.BRUT_STURGEON, 10);
        bank.put(ItemID._1DOSE1ENERGY, 100);
        final double full = bank(bank).getTotalXp();
        assertTrue(full > 0);

        app.applySettings(HerbloreSettings.DEFAULT
                .withCaviarSuccessRate(0.5));

        assertEquals(full / 2, app.getResult().getTotalXp(), DELTA);
    }

    @Test
    public void theCaviarSuccessRateLeavesBankedCaviarAlone() {
        app.setCaviarMixes(List.of(95));
        final double full = bank(caviarAndPotions(10, ItemID._1DOSE1ENERGY, 100)).getTotalXp();
        assertTrue(full > 0);

        app.applySettings(HerbloreSettings.DEFAULT
                .withCaviarSuccessRate(0.5));

        assertEquals(full, app.getResult().getTotalXp(), DELTA);
    }

    /**
     * 10 torstol sent straight to super combat, and 10 irit vials on their default, super attack.
     */
    private Map<Integer, Integer> superCombats() {
        app.selectProduct(ItemID.TORSTOL, ItemID._1DOSE2COMBAT);

        final Map<Integer, Integer> bank = items(ItemID.TORSTOL, 10);
        bank.put(ItemID.IRITVIAL, 10);
        return bank;
    }

    private SecondaryBalance.BalanceEntry superAttackEntryOf(Map<Integer, Integer> bankItems) {
        return bankBalance(bankItems).getEntries().stream()
                .filter(entry -> entry.getSecondaryItemId() == ItemID._1DOSE2ATTACK)
                .findFirst()
                .orElseThrow();
    }

    /**
     * Banks the items with toadflax vials going to saradomin brews - each needs a crushed nest.
     */
    private HerbloreResult brew(Map<Integer, Integer> bankItems) {
        app.selectProduct(ItemID.TOADFLAXVIAL, ItemID._1DOSEPOTIONOFSARADOMIN);
        return bank(bankItems);
    }

    private SecondaryBalance brewBalance(Map<Integer, Integer> bankItems) {
        return brew(bankItems).getSecondaryBalance();
    }

    private List<HerbloreResult> listenForResults() {
        final List<HerbloreResult> published = new ArrayList<>();
        app.addResultListener(published::add);
        return published;
    }

    private void useAmulet() {
        app.applySettings(HerbloreSettings.DEFAULT.withAlchemistsAmuletUsed(true));
    }

    private List<Map<Integer, Integer>> listenForAmulet() {
        final List<Map<Integer, Integer>> told = new ArrayList<>();
        app.addAmuletListener(told::add);
        return told;
    }

    private List<List<Integer>> listenForCaviar() {
        final List<List<Integer>> told = new ArrayList<>();
        app.addCaviarListener(told::add);
        return told;
    }

    private static Map<Integer, Integer> caviarAndPotions(int caviar, int potionItemId, int doses) {
        final Map<Integer, Integer> bank = items(ItemID.BRUT_CAVIAR, caviar);
        bank.put(potionItemId, doses);
        return bank;
    }

    private List<RecipeSelection> listenForSelections() {
        final List<RecipeSelection> told = new ArrayList<>();
        app.addSelectionListener(told::add);
        return told;
    }

    /**
     * What a pick of hunting potions on grimy avantoe leaves behind, as a save would hold it.
     */
    private static RecipeSelection pickedAvantoeHunting() {
        final HerbloreApp picker = new HerbloreApp(new HerbloreStore(), GRAPH, SecondaryPrecursors.all());
        final List<RecipeSelection> told = new ArrayList<>();
        picker.addSelectionListener(told::add);
        picker.selectProduct(ItemID.UNIDENTIFIED_AVANTOE, ItemID._1DOSEHUNTING);
        return told.get(0);
    }

    private HerbloreResult bank(Map<Integer, Integer> bankItems) {
        app.updateItems(source(ItemSource.Bank, bankItems));
        return app.getResult();
    }

    /**
     * The recipe contributions of every chainResult, flattened - a recipe belongs to one chainResult, so nothing collides.
     */
    private static Map<Integer, Double> xpByRecipe(HerbloreResult result) {
        return result.getChainResults().stream()
                .flatMap(chainResult -> chainResult.getRecipeContributions().stream())
                .collect(Collectors.toMap(step -> step.getRecipe().getId(), ChainRecipeXp::getXp));
    }

    private SecondaryBalance bankBalance(Map<Integer, Integer> bankItems) {
        app.updateItems(source(ItemSource.Bank, bankItems));
        return app.getResult().getSecondaryBalance();
    }

    private static Map<ItemSource, ItemQuantities> source(ItemSource source, Map<Integer, Integer> items) {
        final Map<ItemSource, ItemQuantities> snapshot = new EnumMap<>(ItemSource.class);
        snapshot.put(source, ItemQuantities.counted(items));
        return snapshot;
    }

    private static Map<Integer, Integer> items(int itemId, int quantity) {
        final Map<Integer, Integer> items = new HashMap<>();
        items.put(itemId, quantity);
        return items;
    }
}
