package adamski.ui;

import adamski.domain.ItemSource;
import adamski.infrastructure.HerbloreConfig;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class HerblorePanelTest {
    @Test
    public void thePanelKeepsItsStateUnderThePluginsConfigGroup() {
        assertEquals(HerbloreConfig.GROUP, HerblorePanel.CONFIG_GROUP);
    }

    @Test
    public void theUnreadLineNamesEachSourceInOrder() {
        assertEquals("Not read yet: inventory, bank, seed vault", HerblorePanel.unreadLineOf(
                Set.of(ItemSource.SeedVault, ItemSource.Bank, ItemSource.Inventory)));
    }

    /**
     * Potion storage is read with the bank, and is bank space to a player.
     */
    @Test
    public void potionStorageIsNeverNamed() {
        assertEquals("Not read yet: bank", HerblorePanel.unreadLineOf(Set.of(ItemSource.Bank, ItemSource.PotionStorage)));
        assertNull(HerblorePanel.unreadLineOf(Set.of(ItemSource.PotionStorage)));
    }

    @Test
    public void noLineOnceEverythingIsRead() {
        assertNull(HerblorePanel.unreadLineOf(Set.of()));
    }
}
