package pub.shit.studio.inventoryexpansion;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class ExpansionCommand {
    private ExpansionCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("invexpansion")
                .then(Commands.literal("status").executes(context -> status(context.getSource())))
                .then(Commands.literal("pages")
                        .then(Commands.argument("value", IntegerArgumentType.integer(1, ExpansionSettings.MAX_PAGES))
                                .executes(context -> pages(context.getSource(), IntegerArgumentType.getInteger(context, "value")))))
                .then(Commands.literal("base")
                        .then(Commands.argument("row", IntegerArgumentType.integer(0, ExpansionSettings.ROWS - 1))
                                .executes(context -> base(context.getSource(), IntegerArgumentType.getInteger(context, "row")))))
                .then(Commands.literal("row")
                        .then(Commands.argument("row", IntegerArgumentType.integer(0, ExpansionSettings.ROWS - 1))
                                .executes(context -> row(context.getSource(), IntegerArgumentType.getInteger(context, "row")))))
                .then(Commands.literal("wrap")
                        .then(Commands.argument("value", BoolArgumentType.bool())
                                .executes(context -> wrap(context.getSource(), BoolArgumentType.getBool(context, "value")))))
                .then(Commands.literal("label")
                        .then(Commands.argument("value", BoolArgumentType.bool())
                                .executes(context -> label(context.getSource(), BoolArgumentType.getBool(context, "value")))))
                .then(Commands.literal("labeloffset")
                        .then(Commands.argument("x", IntegerArgumentType.integer(-200, 200))
                                .then(Commands.argument("y", IntegerArgumentType.integer(-200, 200))
                                        .executes(context -> labelOffset(context.getSource(),
                                                IntegerArgumentType.getInteger(context, "x"),
                                                IntegerArgumentType.getInteger(context, "y"))))))
                .then(Commands.literal("lift")
                        .then(Commands.argument("pixels", IntegerArgumentType.integer(-120, 120))
                                .executes(context -> lift(context.getSource(), IntegerArgumentType.getInteger(context, "pixels")))))
                .then(Commands.literal("reset").executes(context -> reset(context.getSource()))));
    }

    private static int status(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("inventory_expansion.command.players_only"));
            return 0;
        }
        ExpansionSettings settings = ExpansionService.settings(player);
        source.sendSuccess(() -> Component.translatable("inventory_expansion.command.status",
                settings.pageNumber(settings.currentRow()),
                settings.pages(),
                settings.baseRow(),
                settings.windowEnd(),
                settings.pages() * ExpansionSettings.PAGE_SLOTS,
                settings.wrap() ? "on" : "off"), false);
        return 1;
    }

    private static int pages(CommandSourceStack source, int value) {
        return save(source, value, Integer.MIN_VALUE, null, null, null, null, null);
    }

    private static int base(CommandSourceStack source, int value) {
        return save(source, Integer.MIN_VALUE, value, null, null, null, null, null);
    }

    private static int row(CommandSourceStack source, int value) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("inventory_expansion.command.players_only"));
            return 0;
        }
        ExpansionService.jump(player, value);
        source.sendSuccess(() -> Component.translatable("inventory_expansion.command.done"), false);
        return 1;
    }

    private static int wrap(CommandSourceStack source, boolean value) {
        return save(source, Integer.MIN_VALUE, Integer.MIN_VALUE, value, null, null, null, null);
    }

    private static int label(CommandSourceStack source, boolean value) {
        return save(source, Integer.MIN_VALUE, Integer.MIN_VALUE, null, value, null, null, null);
    }

    private static int labelOffset(CommandSourceStack source, int x, int y) {
        return save(source, Integer.MIN_VALUE, Integer.MIN_VALUE, null, null, x, y, null);
    }

    private static int lift(CommandSourceStack source, int pixels) {
        return save(source, Integer.MIN_VALUE, Integer.MIN_VALUE, null, null, null, null, pixels);
    }

    private static int reset(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("inventory_expansion.command.players_only"));
            return 0;
        }
        ExpansionService.reset(player);
        source.sendSuccess(() -> Component.translatable("inventory_expansion.command.done"), false);
        return 1;
    }

    private static int save(CommandSourceStack source, int pages, int base, Boolean wrap, Boolean label,
                            Integer labelX, Integer labelY, Integer lift) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.translatable("inventory_expansion.command.players_only"));
            return 0;
        }
        ExpansionSettings settings = ExpansionService.settings(player);
        int nextPages = pages == Integer.MIN_VALUE ? settings.pages() : pages;
        int nextBase = base == Integer.MIN_VALUE ? settings.baseRow() : base;
        boolean nextWrap = wrap == null ? settings.wrap() : wrap;
        boolean nextLabel = label == null ? settings.indicator() : label;
        int nextLabelX = labelX == null ? settings.labelX() : labelX;
        int nextLabelY = labelY == null ? settings.labelY() : labelY;
        int nextLift = lift == null ? settings.lift() : lift;

        ExpansionService.apply(player, nextPages, nextBase, nextWrap, nextLabel, nextLabelX, nextLabelY, nextLift);
        source.sendSuccess(() -> Component.translatable("inventory_expansion.command.done"), false);
        return 1;
    }
}
