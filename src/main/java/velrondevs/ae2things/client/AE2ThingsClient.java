package velrondevs.ae2things.client;

import velrondevs.ae2things.AE2Things;
import velrondevs.ae2things.gui.advancedInscriber.AdvancedInscriberRootPanel;
import velrondevs.ae2things.gui.crystalGrowth.CrystalGrowthRootPanel;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import appeng.client.InitScreens;

public class AE2ThingsClient {

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AE2ThingsClient::registerScreens);
        modEventBus.addListener(AE2ThingsClient::registerItemTintSources);
        // The standalone cell models used by the drive/ME chest renderer are registered by AE2 itself for every model
        // added through StorageCellModels.registerModel (AETItems.commonSetup).
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        InitScreens.register(event, AE2Things.ADVANCED_INSCRIBER_MENU.get(), AdvancedInscriberRootPanel::new,
                "/screens/advanced_inscriber.json");
        InitScreens.register(event, AE2Things.CRYSTAL_GROWTH_MENU.get(), CrystalGrowthRootPanel::new,
                "/screens/crystal_growth.json");
    }

    private static void registerItemTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(DiskCellStateTintSource.ID, DiskCellStateTintSource.MAP_CODEC);
    }
}
