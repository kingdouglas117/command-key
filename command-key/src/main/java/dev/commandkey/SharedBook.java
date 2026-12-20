package dev.commandkey;

import java.util.ArrayList;
import java.util.function.UnaryOperator;
import net.minecraft.nbt.StringTag;

final class SharedBook {
    static String give(String author, String command, UnaryOperator<String> fitLine) {
        String action = "/" + command;
        String remaining = action;
        var pages = new ArrayList<String>();
        while (!remaining.isEmpty()) {
            var page = new StringBuilder("Command Key\n\n");
            for (int line = 0; line < 8 && !remaining.isEmpty(); line++) {
                String part = fitLine.apply(remaining);
                if (part.isEmpty()) part = remaining.substring(0, remaining.offsetByCodePoints(0, 1));
                page.append(part).append('\n');
                remaining = remaining.substring(part.length());
            }
            String text = "{text:" + StringTag.quoteAndEscape(page.toString());
            if (remaining.isEmpty()) {
                text += ",extra:[{text:'[Run command]',color:'dark_blue',underlined:true,"
                        + "click_event:{action:'run_command',command:" + StringTag.quoteAndEscape(action) + "}}]";
            }
            pages.add(text + "}");
        }
        return "give @s minecraft:written_book[minecraft:written_book_content={title:'Command Key',author:"
                + StringTag.quoteAndEscape(author) + ",pages:[" + String.join(",", pages) + "]}] 1";
    }
}
