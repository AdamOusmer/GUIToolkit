package com.itsmavey.guitoolkit.text;

import org.junit.Test;

import static com.itsmavey.guitoolkit.testing.Expect.expectFailure;
import static org.junit.Assert.assertEquals;

public class TranslationsTest {

    @Test
    public void englishBuiltInTextsAreAvailableByDefault() {
        assertEquals("§fBack", Translations.english().text(null, Translations.BACK));
    }

    @Test
    public void formatArgumentsAreSubstitutedBeforeColoring() {
        assertEquals("§fPage 3 of 7", Translations.english().text(null, Translations.PAGE, 3, 7));
    }

    @Test
    public void aMissingKeyFallsBackToTheKeyItself() {
        assertEquals("some.missing.key", Translations.english().text("en", "some.missing.key"));
    }

    @Test
    public void overridingABuiltInTextReplacesIt() {
        Translations translations = Translations.english().with("en", Translations.BACK, "&cCustom");

        assertEquals("§cCustom", translations.text(null, Translations.BACK));
    }

    @Test
    public void aRegionalLanguageFallsBackToItsBaseLanguage() {
        Translations translations = Translations.english().with("fr", "custom.greeting", "&9Bonjour");

        assertEquals("§9Bonjour", translations.text("fr_CA", "custom.greeting"));
    }

    @Test
    public void aLanguageWithoutTheKeyFallsBackToTheDefaultLanguage() {
        Translations translations = Translations.english()
                .with("fr", "custom.greeting", "&9Bonjour")
                .withDefault("fr");

        assertEquals("§9Bonjour", translations.text("de", "custom.greeting"));
    }

    @Test
    public void withDefaultChangesWhichLanguageIsUsedWhenNoneIsGiven() {
        Translations translations = Translations.english()
                .with("fr", "custom.greeting", "&9Bonjour")
                .withDefault("fr");

        assertEquals("§9Bonjour", translations.text(null, "custom.greeting"));
    }

    @Test
    public void withDefaultRejectsALanguageThatHasNoTexts() {
        expectFailure(IllegalArgumentException.class, () -> Translations.english().withDefault("xx"));
    }

    @Test
    public void aKeyMissingFromBothTheRequestedAndTheDefaultLanguageFallsBackToEnglish() {
        Translations translations = Translations.english()
                .with("fr", "custom.greeting", "&9Bonjour")
                .withDefault("fr");

        assertEquals("§fBack", translations.text("xx", Translations.BACK));
    }

    @Test
    public void aLanguageOfOnlyASeparatorFallsBackToTheDefaultLanguage() {
        assertEquals("§fBack", Translations.english().text("_", Translations.BACK));
        assertEquals("§fBack", Translations.english().text("-", Translations.BACK));
    }

    @Test
    public void aTextThatCannotBeFilledInIsNamed() {
        Translations translations = Translations.english().with("en", "shop.page", "Page %s, 100%");

        assertEquals("Text shop.page cannot be filled in: Page %s, 100%",
                expectFailure(IllegalArgumentException.class, () -> translations.text("en", "shop.page", 3)).getMessage());
    }
}
