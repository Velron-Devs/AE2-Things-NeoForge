package velrondevs.ae2things.datagen.providers;

import velrondevs.ae2things.AE2Things;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class AETLangProviderRu extends LanguageProvider {

    public AETLangProviderRu(PackOutput output) {
        super(output, AE2Things.MOD_ID, "ru_ru");
    }

    @Override
    protected void addTranslations() {
        add("item.ae2things.disk_drive_1k", "Дисковый накопитель ME 1К");
        add("item.ae2things.disk_drive_4k", "Дисковый накопитель ME 4К");
        add("item.ae2things.disk_drive_16k", "Дисковый накопитель ME 16К");
        add("item.ae2things.disk_drive_64k", "Дисковый накопитель ME 64К");
        add("item.ae2things.disk_drive_256k", "Дисковый накопитель ME 256К");
        add("item.ae2things.disk_housing", "Корпус диска ME");
        add("block.ae2things.advanced_inscriber", "Продвинутое устройство записи");
        add("block.ae2things.crystal_growth", "Камера для выращивания кристаллов");
        add("itemGroup.ae2things.item_group", "AE2Things");
        add("gui.ae2things.advanced_inscriber", "Продвинутое устройство записи");
        add("gui.ae2things.crystal_growth", "Камера для выращивания кристаллов");
        add("command.ae2things.recover_success", "%s восстановил Дисковый накопитель с UUID [%s].");
        add("command.ae2things.recover_fail",
                "Не удалось восстановить Дисковый накопитель: (универсальный уникальный идентификатор) UUID [%s] не существует.");
        add("command.ae2things.getuuid_success", "Диск получил UUID: [%s]");
        add("command.ae2things.getuuid_fail_nouuid", "Ошибка, полученный Диск пуст/не найден uuid.");
        add("command.ae2things.getuuid_fail_notdisk", "Ошибка, полученный предмет не Диск.");
    }
}
