package com.beyondentropy.entropicresearch.material;

import java.util.Locale;

public enum MaterialForm {
    RAW("raw_", "", "raw_materials", "Raw %s", "%s brut", "Raw Materials", "Matériaux bruts", "Raw %s", "%s brut", false),
    INGOT("", "_ingot", "ingots", "%s Ingot", "Lingot %s", "Ingots", "Lingots", "%s Ingots", "Lingots %s", false),
    NUGGET("", "_nugget", "nuggets", "%s Nugget", "Pépite %s", "Nuggets", "Pépites", "%s Nuggets", "Pépites %s", false),
    DUST("", "_dust", "dusts", "%s Dust", "Poussière %s", "Dusts", "Poussières", "%s Dusts", "Poussières %s", false),
    PLATE("", "_plate", "plates", "%s Plate", "Plaque %s", "Plates", "Plaques", "%s Plates", "Plaques %s", false),
    ROD("", "_rod", "rods", "%s Rod", "Tige %s", "Rods", "Tiges", "%s Rods", "Tiges %s", false),
    GEAR("", "_gear", "gears", "%s Gear", "Engrenage %s", "Gears", "Engrenages", "%s Gears", "Engrenages %s", false),
    STORAGE_BLOCK("", "_block", "storage_blocks", "Block of %s", "Bloc %s", "Storage Blocks", "Blocs de stockage", "Blocks of %s", "Blocs %s", true),
    ORE("", "_ore", "ores", "%s Ore", "Minerai %s", "Ores", "Minerais", "%s Ores", "Minerais %s", true),
    DEEPSLATE_ORE("deepslate_", "_ore", "ores", "Deepslate %s Ore", "Minerai %s des abîmes", "Ores", "Minerais", "%s Ores", "Minerais %s", true);

    private final String idPrefix;
    private final String idSuffix;
    private final String commonTagFolder;
    private final String englishPattern;
    private final String frenchPattern;
    private final String englishTagFolderName;
    private final String frenchTagFolderName;
    private final String englishTagPattern;
    private final String frenchTagPattern;
    private final boolean blockForm;

    MaterialForm(
            String idPrefix,
            String idSuffix,
            String commonTagFolder,
            String englishPattern,
            String frenchPattern,
            String englishTagFolderName,
            String frenchTagFolderName,
            String englishTagPattern,
            String frenchTagPattern,
            boolean blockForm
    ) {
        this.idPrefix = idPrefix;
        this.idSuffix = idSuffix;
        this.commonTagFolder = commonTagFolder;
        this.englishPattern = englishPattern;
        this.frenchPattern = frenchPattern;
        this.englishTagFolderName = englishTagFolderName;
        this.frenchTagFolderName = frenchTagFolderName;
        this.englishTagPattern = englishTagPattern;
        this.frenchTagPattern = frenchTagPattern;
        this.blockForm = blockForm;
    }

    public String registryName(String materialId) {
        return idPrefix + materialId + idSuffix;
    }

    public String commonTagFolder() {
        return commonTagFolder;
    }

    public String formatEnglish(String materialEnglishName) {
        return englishPattern.formatted(materialEnglishName);
    }

    public String formatFrench(String materialFrenchName) {
        if (this == RAW) {
            return frenchPattern.formatted(materialFrenchName);
        }
        return frenchPattern.formatted(frenchPreposition(materialFrenchName));
    }

    public String formatEnglishTag(String materialEnglishName) {
        return englishTagPattern.formatted(materialEnglishName);
    }

    public String formatFrenchTag(String materialFrenchName) {
        if (this == RAW) {
            return frenchTagPattern.formatted(materialFrenchName);
        }
        return frenchTagPattern.formatted(frenchPreposition(materialFrenchName));
    }

    public String englishTagFolderName() {
        return englishTagFolderName;
    }

    public String frenchTagFolderName() {
        return frenchTagFolderName;
    }

    public boolean isBlockForm() {
        return blockForm;
    }

    private static String frenchPreposition(String noun) {
        String lower = noun.toLowerCase(Locale.FRENCH);
        if (lower.isEmpty()) {
            return "de " + lower;
        }
        char first = lower.charAt(0);
        boolean vowel = "aeiouyàâäéèêëîïôöùûüh".indexOf(first) >= 0;
        return (vowel ? "d'" : "de ") + lower;
    }
}
