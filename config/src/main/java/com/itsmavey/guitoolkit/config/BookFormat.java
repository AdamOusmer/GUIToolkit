package com.itsmavey.guitoolkit.config;

import org.bukkit.inventory.meta.BookMeta;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

final class BookFormat extends MetaFormat<BookMeta> {

    BookFormat() {
        super("book", BookMeta.class);
    }

    @Override
    Consumer<BookMeta> read(Settings settings, String key) {
        UnaryOperator<String> style = ItemFormat.textStyle(settings);
        Settings book = settings.section(key);
        String title = book.has("title") ? style.apply(book.string("title")) : null;
        String author = book.has("author") ? style.apply(book.string("author")) : null;
        List<String> pages = book.strings("pages").stream().map(style).collect(Collectors.toList());
        return meta -> {
            meta.setTitle(title);
            meta.setAuthor(author);
            meta.setPages(pages);
        };
    }

    @Override
    Object write(BookMeta meta) {
        Map<String, Object> book = new LinkedHashMap<>();
        if (meta.hasTitle()) {
            book.put("title", meta.getTitle());
        }
        if (meta.hasAuthor()) {
            book.put("author", meta.getAuthor());
        }
        if (meta.hasPages()) {
            book.put("pages", meta.getPages());
        }
        return book;
    }
}
