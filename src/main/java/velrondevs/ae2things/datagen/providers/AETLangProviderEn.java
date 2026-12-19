package velrondevs.ae2things.datagen.providers;

import velrondevs.ae2things.AE2Things;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class AETLangProviderEn extends LanguageProvider {

    public AETLangProviderEn(PackOutput output) {
        super(output, AE2Things.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("item.ae2things.disk_drive_1k", "1k ME DISK Drive");
        add("item.ae2things.disk_drive_4k", "4k ME DISK Drive");
        add("item.ae2things.disk_drive_16k", "16k ME DISK Drive");
        add("item.ae2things.disk_drive_64k", "64k ME DISK Drive");
        add("item.ae2things.disk_drive_256k", "256k ME DISK Drive");
        add("item.ae2things.disk_housing", "ME DISK Housing");
        add("text.ae2things.disk_drives", "ME DISK Drives");
        add("block.ae2things.advanced_inscriber", "Advanced Inscriber");
        add("block.ae2things.crystal_growth", "Crystal Growth Chamber");
        add("itemGroup.ae2things.item_group", "AE2Things");
        add("gui.ae2things.advanced_inscriber", "Advanced Inscriber");
        add("gui.ae2things.crystal_growth", "Crystal Growth Chamber");
        add("command.ae2things.recover_success", "%s has recovered a DISK Drive with the UUID of [%s].");
        add("command.ae2things.recover_fail", "Failed to recover DISK Drive: UUID [%s] does not exist.");
        add("command.ae2things.getuuid_success", "UUID of given DISK is: [%s]");
        add("command.ae2things.getuuid_fail_nouuid", "Error, given DISK is empty/no uuid found.");
        add("command.ae2things.getuuid_fail_notdisk", "Error, given item is not a DISK.");
    }
}
