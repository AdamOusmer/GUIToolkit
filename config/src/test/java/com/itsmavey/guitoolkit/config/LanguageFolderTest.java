package com.itsmavey.guitoolkit.config;

import com.itsmavey.guitoolkit.text.Translations;
import org.junit.Rule;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class LanguageFolderTest {

    @Rule
    public final MenuFolder folder = new MenuFolder();

    @Test
    public void joinsNestedKeysWithDots() {
        folder.with("en.yml", "greeting: '&6Hello'", "shop: { title: '&6Shop' }", "a.b: flat");
        folder.with("de.json", "{ \"greeting\": \"&6Hallo\", \"shop\": { \"title\": \"&6Laden\" } }");
        Translations translations = LanguageFolder.load(folder.getRoot().toPath());

        assertEquals("§6Hello", translations.text("en", "greeting"));
        assertEquals("§6Shop", translations.text("en", "shop.title"));
        assertEquals("flat", translations.text("en", "a.b"));
        assertEquals("§6Hallo", translations.text("de", "greeting"));
        assertEquals("§6Laden", translations.text("de", "shop.title"));
    }

    @Test
    public void aRegionFallsBackToItsLanguage() {
        folder.with("fr.yml", "greeting: Bonjour", "farewell: Au revoir");
        folder.with("fr_ca.json", "{ \"farewell\": \"Salut\" }");
        Translations translations = LanguageFolder.load(folder.getRoot().toPath());

        assertEquals("Salut", translations.text("fr_ca", "farewell"));
        assertEquals("Bonjour", translations.text("fr_ca", "greeting"));
    }

    @Test
    public void aBrokenFileIsNamed() {
        folder.with("de.json", "{ \"greeting\": ");
        try {
            LanguageFolder.load(folder.getRoot().toPath());
            fail("broken JSON was accepted");
        } catch (MenuConfigException e) {
            assertEquals("de.json", e.file());
            assertTrue(e.getMessage(), e.getMessage().contains("at position"));
        }
    }

    @Test
    public void jsonThatIsNotAMapIsRejected() {
        folder.with("de.json", "[]");
        try {
            LanguageFolder.load(folder.getRoot().toPath());
            fail("a list was accepted");
        } catch (MenuConfigException e) {
            assertEquals("de.json: expected a map, got []", e.getMessage());
        }
    }
}
