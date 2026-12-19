package velrondevs.ae2things.command;

import java.util.UUID;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.LiteralCommandNode;

import velrondevs.ae2things.AE2Things;
import velrondevs.ae2things.item.AETItems;
import velrondevs.ae2things.storage.IDISKCellItem;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class Command {

    public static void commandRegister(RegisterCommandsEvent event) {
        var dispatcher = event.getDispatcher();
        dispatcher.getRoot().addChild(commandRoot);
        dispatcher.getRoot().addChild(recoverArg);
        dispatcher.getRoot().addChild(copyUUID);
    }

    static LiteralCommandNode<CommandSourceStack> commandRoot = Commands.literal(AE2Things.MOD_ID)
            .executes(Command::help).build();

    static LiteralCommandNode<CommandSourceStack> recoverArg = Commands.literal(AE2Things.MOD_ID)
            .then(Commands.literal("recover")
                    .requires(source -> source.hasPermission(2))
                    .then(Commands
                            .argument("uuid", UuidArgument.uuid())
                            .executes(context -> spawnDrive(context, UuidArgument.getUuid(context, "uuid")))))
            .build();

    static LiteralCommandNode<CommandSourceStack> copyUUID = Commands.literal(AE2Things.MOD_ID)
            .then(Commands.literal("getuuid")
                    .executes(Command::getUUID))
            .build();

    private static int help(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.literal("Available Argument(s): "), false);
        context.getSource().sendSuccess(() -> Component.literal(
                "/ae2things recover <UUID> - Spawns a drive with the given UUID, if it doesn't exist, does not spawn any item."),
                false);
        context.getSource().sendSuccess(() -> Component.literal(
                "/ae2things getuuid - Gets the UUID of the drive in the player's hand if it has a UUID. Returns the DISKS uuid."),
                false);
        return 0;
    }

    private static int spawnDrive(CommandContext<CommandSourceStack> context, UUID uuid) throws CommandSyntaxException {
        Player player = context.getSource().getPlayerOrException();

        if (AE2Things.STORAGE_INSTANCE.hasUUID(uuid)) {
            ItemStack stack = new ItemStack(AETItems.DISK_DRIVE_256K.get());

            stack.set(AE2Things.DISK_UUID.get(), uuid);
            stack.set(AE2Things.DISK_ITEM_COUNT.get(), AE2Things.STORAGE_INSTANCE.getOrCreateDisk(uuid).itemCount);

            player.addItem(stack);

            context.getSource().sendSuccess(
                    () -> Component.translatable("command.ae2things.recover_success", player.getDisplayName(),
                            uuid.toString()),
                    true);
            return 0;
        } else {
            context.getSource().sendFailure(Component.translatable("command.ae2things.recover_fail", uuid.toString()));
            return 1;
        }
    }

    private static int getUUID(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Player player = context.getSource().getPlayerOrException();
        ItemStack mainStack = player.getMainHandItem();
        if (mainStack.getItem() instanceof IDISKCellItem) {
            UUID diskUuid = mainStack.get(AE2Things.DISK_UUID.get());
            if (diskUuid != null) {
                Component text = copyToClipboard(diskUuid.toString());
                context.getSource().sendSuccess(
                        () -> Component.translatable("command.ae2things.getuuid_success", text), false);
                return 0;
            } else {
                context.getSource().sendFailure(Component.translatable("command.ae2things.getuuid_fail_nouuid"));
                return 1;
            }
        }
        context.getSource().sendFailure(Component.translatable("command.ae2things.getuuid_fail_notdisk"));
        return 1;
    }

    private static Component copyToClipboard(String string) {
        return Component.literal(string).withStyle(style -> style
                .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, string))
                .withHoverEvent(
                        new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.copy.click")))
                .withInsertion(string)
                .withColor(ChatFormatting.GREEN));
    }
}
