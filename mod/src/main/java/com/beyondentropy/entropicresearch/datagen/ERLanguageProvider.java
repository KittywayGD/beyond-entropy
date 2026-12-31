package com.beyondentropy.entropicresearch.datagen;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialEntry;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERItems;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public final class ERLanguageProvider extends LanguageProvider {
    private final boolean french;

    public ERLanguageProvider(PackOutput output, String locale) {
        super(output, EntropicResearch.MOD_ID, locale);
        this.french = locale.startsWith("fr");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup." + EntropicResearch.MOD_ID + ".main", "Entropic Research");

        // Blocs, machines, outils, fluides & ports
        add(ERItems.FORGE_HAMMER.get(),
                french ? "Marteau de forge" : "Forge Hammer");
        add(ERItems.MULTIBLOCK_BUILDER.get(),
                french ? "Constructeur de multiblocks" : "Multiblock Constructor");
        add(ERItems.COPPER_COIL.get(),
                french ? "Bobine de cuivre" : "Copper Coil");
        add(ERItems.ELECTRIC_MOTOR.get(),
                french ? "Moteur électrique" : "Electric Motor");
        add(ERItems.BASIC_CIRCUIT.get(),
                french ? "Circuit logique de base" : "Basic Logic Circuit");
        add(ERItems.CHEMICAL_CATALYST.get(),
                french ? "Catalyseur industriel" : "Industrial Catalyst");
        add(ERItems.POLYMER_PELLET.get(),
                french ? "Granulé de polymère" : "Polymer Pellet");
        add(ERItems.POLYMER_SHEET.get(),
                french ? "Feuille de polymère" : "Polymer Sheet");
        add(ERItems.DNA_SAMPLE_EMPTY.get(),
                french ? "Fiole d'ADN vide" : "Empty DNA Vial");
        add(ERItems.DNA_SAMPLE_SEQUENCED.get(),
                french ? "Échantillon d'ADN séquencé" : "Sequenced DNA Sample");
        add(ERItems.NEURAL_DATA_CORE.get(),
                french ? "Cœur de données neurales" : "Neural Data Core");
        add(ERItems.MONOCRYSTAL_SILICON_BOULE.get(),
                french ? "Lingot monocristallin de silicium" : "Monocrystalline Silicon Boule");
        add(ERItems.SILICON_WAFER.get(),
                french ? "Wafer de silicium brut" : "Raw Silicon Wafer");
        add(ERItems.ETCHED_WAFER.get(),
                french ? "Wafer photolithographié" : "Photolithographed Wafer");
        add(ERItems.LOGIC_DIE.get(),
                french ? "Puce logique brute" : "Microprocessor Die");
        add(ERItems.MICROPROCESSOR_T4.get(),
                french ? "Microprocesseur industriel T4" : "T4 Industrial Microprocessor");
        add(ERItems.LITHOGRAPHY_MASK.get(),
                french ? "Masque de photolithographie" : "Photolithography Mask");
        add(ERItems.ARCANE_SUBSTRATE.get(),
                french ? "Substrat arcanique" : "Arcane Substrate");
        add(ERItems.ARCANE_PROCESSOR_T5.get(),
                french ? "Processeur arcanique T5" : "T5 Arcane Processor");
        add(ERItems.ENTROPIC_INFUSION_MATRIX.get(),
                french ? "Matrice d'infusion entropique" : "Entropic Infusion Matrix");
        add(ERItems.CONVERGENCE_CORE_T5.get(),
                french ? "Cœur de convergence T5" : "T5 Convergence Core");
        add(ERItems.ENRICHED_ACTINIDE_PELLET.get(),
                french ? "Pastille d'actinide enrichi" : "Enriched Actinide Pellet");
        add(ERItems.STABILIZED_PLASMA_CELL.get(),
                french ? "Cellule de plasma stabilisé" : "Stabilized Plasma Cell");
        add(ERItems.ANTIMATTER_CATALYST.get(),
                french ? "Catalyseur d'antimatière" : "Antimatter Catalyst");
        add(ERItems.SINGULARITY_CONDUIT_T6.get(),
                french ? "Conduit de singularité T6" : "T6 Singularity Conduit");
        add(ERItems.NANOCARBON_LATTICE.get(),
                french ? "Treillis nanocarbone" : "Nanocarbon Lattice");
        add(ERItems.PHOTONIC_WAFER_T7.get(),
                french ? "Wafer photonique T7" : "T7 Photonic Wafer");
        add(ERItems.NANO_PROCESSOR_T7.get(),
                french ? "Nanoprocesseur T7" : "T7 Nano-Processor");
        add(ERItems.ORBITAL_ALLOY_T8.get(),
                french ? "Alliage orbital T8" : "T8 Orbital Alloy");
        add(ERItems.CRYOGENIC_QUANTUM_CHIP.get(),
                french ? "Puce quantique cryogénique" : "Cryogenic Quantum Chip");
        add(ERItems.STELLAR_NAVIGATION_CORE_T8.get(),
                french ? "Cœur de navigation stellaire T8" : "T8 Stellar Navigation Core");
        add(ERItems.DRACONIC_RESONANCE_COIL.get(),
                french ? "Bobine de résonance draconique" : "Draconic Resonance Coil");
        add(ERItems.CHAOTIC_FLUX_STABILIZER.get(),
                french ? "Stabilisateur de flux chaotique" : "Chaotic Flux Stabilizer");
        add(ERItems.DRACONIC_SINGULARITY_CORE_T9.get(),
                french ? "Cœur de singularité draconique T9" : "T9 Draconic Singularity Core");
        add(ERItems.NEUTRONIUM_WAFER.get(),
                french ? "Wafer de neutronium" : "Neutronium Wafer");
        add(ERItems.TRANSFINITE_LOGIC_CUBE.get(),
                french ? "Cube logique transfini" : "Transfinite Logic Cube");
        add(ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get(),
                french ? "Matrice de convergence éternelle T10" : "T10 Eternal Convergence Matrix");
        add(ERItems.EVENT_HORIZON_SHARD.get(),
                french ? "Éclat d'horizon des événements" : "Event Horizon Shard");
        add(ERItems.ENTROPIC_INVERSION_CELL.get(),
                french ? "Cellule d'inversion entropique" : "Entropic Inversion Cell");
        add(ERItems.CHRONOS_STABILIZER_T11.get(),
                french ? "Stabilisateur de Chronos T11" : "T11 Chronos Stabilizer");
        add(ERItems.ZERO_ENTROPY_CRYSTAL.get(),
                french ? "Cristal d'entropie nulle" : "Zero-Entropy Crystal");
        add(ERItems.OMNIVERSAL_ARCHIVE.get(),
                french ? "Archive omniverselle" : "Omniversal Archive");
        add(ERItems.HEART_OF_BEYOND_ENTROPY.get(),
                french ? "Cœur de Beyond Entropy" : "Heart of Beyond Entropy");
        add(ERFluids.STEAM_BUCKET.get(),
                french ? "Seau de vapeur" : "Steam Bucket");
        add("fluid_type.entropic_research.steam",
                french ? "Vapeur" : "Steam");
        add("tag.fluid.c.steam",
                french ? "Vapeur" : "Steam");
        add(ERFluids.SOLVENT_BUCKET.get(),
                french ? "Seau de solvant chimique" : "Chemical Solvent Bucket");
        add("fluid_type.entropic_research.chemical_solvent",
                french ? "Solvant chimique" : "Chemical Solvent");
        add("tag.fluid.c.solvents",
                french ? "Solvants chimiques" : "Chemical Solvents");
        add(ERFluids.PHOTORESIST_BUCKET.get(),
                french ? "Seau de résine photopolymère" : "Photoresist Resin Bucket");
        add("fluid_type.entropic_research.photoresist_resin",
                french ? "Résine photopolymère" : "Photoresist Resin");
        add("tag.fluid.c.photoresists",
                french ? "Résines photopolymères" : "Photoresist Resins");
        add(ERFluids.LUBRICANT_BUCKET.get(),
                french ? "Seau d'huile lubrifiante" : "Lubricant Oil Bucket");
        add("fluid_type.entropic_research.lubricant_oil",
                french ? "Huile lubrifiante" : "Lubricant Oil");
        add("tag.fluid.c.lubricants",
                french ? "Huiles lubrifiantes" : "Lubricant Oils");
        add(ERFluids.CRACKED_HYDROCARBON_BUCKET.get(),
                french ? "Seau d'hydrocarbure craqué" : "Cracked Hydrocarbon Bucket");
        add("fluid_type.entropic_research.cracked_hydrocarbon",
                french ? "Hydrocarbure craqué" : "Cracked Hydrocarbon");
        add("tag.fluid.c.hydrocarbons",
                french ? "Hydrocarbures craqués" : "Cracked Hydrocarbons");
        add(ERFluids.ETCHING_ACID_BUCKET.get(),
                french ? "Seau d'acide de gravure" : "Etching Acid Bucket");
        add("fluid_type.entropic_research.etching_acid",
                french ? "Acide de gravure" : "Etching Acid");
        add("tag.fluid.c.acids",
                french ? "Acides industriels" : "Industrial Acids");
        add(ERFluids.PURIFIED_COOLANT_BUCKET.get(),
                french ? "Seau de fluide caloporteur purifié" : "Purified Coolant Bucket");
        add("fluid_type.entropic_research.purified_coolant",
                french ? "Fluide caloporteur purifié" : "Purified Coolant");
        add("tag.fluid.c.coolants",
                french ? "Fluides caloporteurs" : "Industrial Coolants");
        add(ERFluids.LIQUID_NITROGEN_BUCKET.get(),
                french ? "Seau d'azote liquide" : "Liquid Nitrogen Bucket");
        add("fluid_type.entropic_research.liquid_nitrogen",
                french ? "Azote liquide" : "Liquid Nitrogen");
        add(ERFluids.NITROGEN_GAS_BUCKET.get(),
                french ? "Seau d'azote gazeux" : "Nitrogen Gas Bucket");
        add("fluid_type.entropic_research.nitrogen_gas",
                french ? "Azote gazeux" : "Nitrogen Gas");
        add(ERFluids.LIQUID_HELIUM_BUCKET.get(),
                french ? "Seau d'hélium liquide" : "Liquid Helium Bucket");
        add("fluid_type.entropic_research.liquid_helium",
                french ? "Hélium liquide" : "Liquid Helium");
        add(ERFluids.ARCANE_BIOMASS_BUCKET.get(),
                french ? "Seau de biomasse arcanique" : "Arcane Biomass Bucket");
        add("fluid_type.entropic_research.arcane_biomass",
                french ? "Biomasse arcanique" : "Arcane Biomass");
        add("tag.fluid.c.cryogenic_coolants",
                french ? "Fluides cryogéniques" : "Cryogenic Coolants");
        add("tag.fluid.c.nitrogen_gas",
                french ? "Azote gazeux" : "Nitrogen Gas");
        add("tag.fluid.c.arcane_biomass",
                french ? "Biomasse arcanique" : "Arcane Biomass");
        add(ERFluids.QUARK_PLASMA_BUCKET.get(),
                french ? "Seau de plasma de quarks" : "Quark Plasma Bucket");
        add("fluid_type.entropic_research.quark_plasma",
                french ? "Plasma de quarks" : "Quark Plasma");
        add("tag.fluid.c.quark_plasma",
                french ? "Plasma de quarks" : "Quark Plasma");
        add(ERFluids.TEMPORAL_FLUID_BUCKET.get(),
                french ? "Seau de fluide temporel" : "Temporal Fluid Bucket");
        add("fluid_type.entropic_research.temporal_fluid",
                french ? "Fluide temporel" : "Temporal Fluid");
        add("tag.fluid.c.temporal_fluid",
                french ? "Fluides temporels" : "Temporal Fluids");
        add(ERFluids.LIQUID_MANA_BUCKET.get(),
                french ? "Seau de mana liquide" : "Liquid Mana Bucket");
        add("fluid_type.entropic_research.liquid_mana",
                french ? "Mana liquide" : "Liquid Mana");
        add("tag.fluid.c.mana",
                french ? "Mana liquide" : "Liquid Mana");
        add(ERFluids.LIQUID_SOURCE_BUCKET.get(),
                french ? "Seau de source liquide" : "Liquid Source Bucket");
        add("fluid_type.entropic_research.liquid_source",
                french ? "Source liquide" : "Liquid Source");
        add("tag.fluid.c.source",
                french ? "Source liquide" : "Liquid Source");
        add(ERBlocks.FIREBRICK_CASING.get(),
                french ? "Revêtement en briques réfractaires" : "Firebrick Casing");
        add(ERBlocks.MECHANICAL_PRESS.get(),
                french ? "Presse mécanique" : "Mechanical Press");
        add(ERBlocks.CRUSHER.get(),
                french ? "Broyeur" : "Crusher");
        add(ERBlocks.SOLID_GENERATOR.get(),
                french ? "Générateur à combustible solide" : "Solid Fuel Generator");
        add(ERBlocks.STEAM_BOILER.get(),
                french ? "Chaudière à vapeur" : "Steam Boiler");
        add(ERBlocks.STEAM_TURBINE.get(),
                french ? "Turbine à vapeur" : "Steam Turbine");
        add(ERBlocks.WATER_PUMP.get(),
                french ? "Pompe à eau" : "Water Pump");
        add("message.entropic_research.water_pump.active",
                french ? "Pompe active — Eau : %s / %s mB" : "Pump active — Water: %s / %s mB");
        add("message.entropic_research.water_pump.no_source",
                french ? "Placez la Pompe au-dessus d'une source 2x2 ou entre 2 sources d'eau !" : "Place the Pump on top of a 2x2 water pool or between 2 water sources!");
        add("jade.entropic_research.water_pump_active",
                french ? "Eau infinie : +%s mB/t (%s / %s mB)" : "Infinite Water: +%s mB/t (%s / %s mB)");
        add(ERBlocks.FLUID_WASHER.get(),
                french ? "Laveur à fluides" : "Fluid Washer");
        add(ERBlocks.CIRCUIT_ASSEMBLER.get(),
                french ? "Assembleur de circuits" : "Circuit Assembler");
        add(ERBlocks.CHEMICAL_REACTOR.get(),
                french ? "Réacteur chimique" : "Chemical Reactor");
        add(ERBlocks.DNA_SEQUENCER.get(),
                french ? "Séquenceur ADN" : "DNA Sequencer");
        add(ERBlocks.ME_CRAFTING_TREE_ANALYZER.get(),
                french ? "Analyseur d'arbre de craft ME" : "ME Crafting Tree Analyzer");
        add("tooltip.entropic_research.me_crafting_tree_analyzer",
                french
                        ? "Placez à côté d'un réseau ME actif (AE2) pour débloquer l'arbre de craft interactif."
                        : "Place adjacent to an active AE2 ME network to unlock the interactive Crafting Tree view.");
        add("message.entropic_research.me_crafting_tree_analyzer.connected",
                french
                        ? "Analyseur ME connecté à un réseau actif — le bouton Arbre de craft est disponible."
                        : "ME Analyzer connected to an active network — Crafting Tree button is enabled.");
        add("message.entropic_research.me_crafting_tree_analyzer.disconnected",
                french
                        ? "Analyseur ME hors ligne — placez-le à côté d'un câble ou contrôleur ME actif."
                        : "ME Analyzer offline — place it adjacent to an active ME cable or controller.");
        add("jade.entropic_research.me_crafting_tree_analyzer.connected",
                french ? "Réseau ME : Connecté (Arbre actif)" : "ME Network: Connected (Tree Enabled)");
        add("jade.entropic_research.me_crafting_tree_analyzer.disconnected",
                french ? "Réseau ME : Hors ligne" : "ME Network: Offline");
        add("screen.entropic_research.crafting_tree.button",
                french ? "Arbre de craft" : "Crafting Tree");
        add("screen.entropic_research.crafting_tree.button_tooltip",
                french ? "Afficher l'arbre hiérarchique complet de ce craft" : "Open interactive hierarchical crafting tree");
        add("screen.entropic_research.crafting_tree.title",
                french ? "Arbre de craft ME" : "ME Crafting Tree");
        add("screen.entropic_research.crafting_tree.reset_view",
                french ? "Réinitialiser" : "Reset View");
        add("screen.entropic_research.crafting_tree.missing_only_off",
                french ? "Manquants : Tous" : "Missing Only: Off");
        add("screen.entropic_research.crafting_tree.missing_only_on",
                french ? "Manquants : Oui" : "Missing Only: On");
        add("screen.entropic_research.crafting_tree.back",
                french ? "Retour" : "Back");
        add("screen.entropic_research.crafting_tree.summary_ok",
                french ? "%s nœuds · %s à fabriquer · Prêt" : "%s nodes · %s to craft · Ready");
        add("screen.entropic_research.crafting_tree.summary_missing",
                french ? "%s nœuds · %s à fabriquer · %s manquant(s)" : "%s nodes · %s to craft · %s missing");
        add("screen.entropic_research.crafting_tree.no_missing",
                french ? "Aucun ingrédient manquant dans cet arbre !" : "No missing ingredients in this crafting tree!");
        add("screen.entropic_research.crafting_tree.legend_missing",
                french ? "Manquant" : "Missing");
        add("screen.entropic_research.crafting_tree.legend_craft",
                french ? "À fabriquer" : "To Craft");
        add("screen.entropic_research.crafting_tree.legend_stored",
                french ? "En stock" : "Stored");
        add("screen.entropic_research.crafting_tree.controls",
                french ? "Glisser : Déplacer · Molette : Zoom · R : Centrer · Échap : Retour"
                       : "Drag: Pan · Scroll: Zoom · R: Reset · Esc: Back");
        add("screen.entropic_research.crafting_tree.fluid_tag",
                french ? "(Fluide)" : "(Fluid)");
        add("screen.entropic_research.crafting_tree.tooltip_requested",
                french ? "Requis : %s" : "Requested: %s");
        add("screen.entropic_research.crafting_tree.tooltip_stored",
                french ? "En stock : %s" : "Stored: %s");
        add("screen.entropic_research.crafting_tree.tooltip_to_craft",
                french ? "À fabriquer : %s" : "To Craft: %s");
        add("screen.entropic_research.crafting_tree.tooltip_missing",
                french ? "Manquant : %s" : "Missing: %s");
        add("screen.entropic_research.crafting_tree.tooltip_truncated",
                french ? "Branche tronquée (limite d'affichage atteinte)" : "Branch truncated (display limit reached)");
        add(ERItems.SPEED_UPGRADE.get(),
                french ? "Module de vitesse" : "Speed Upgrade Module");
        add(ERItems.EFFICIENCY_UPGRADE.get(),
                french ? "Module d'efficacité énergétique" : "Energy Efficiency Module");
        add(ERItems.PARALLEL_UPGRADE_T1.get(),
                french ? "Module parallèle Mk.I (x2)" : "Parallel Processing Module Mk.I (x2)");
        add(ERItems.PARALLEL_UPGRADE_T2.get(),
                french ? "Module parallèle Mk.II (x4)" : "Parallel Processing Module Mk.II (x4)");
        add(ERItems.PARALLEL_UPGRADE_T3.get(),
                french ? "Module parallèle Mk.III (x8)" : "Parallel Processing Module Mk.III (x8)");
        add(ERItems.PARALLEL_UPGRADE_T4.get(),
                french ? "Module parallèle Mk.IV (x16)" : "Parallel Processing Module Mk.IV (x16)");
        add(ERItems.INDUSTRIAL_PISTON.get(),
                french ? "Piston industriel (T2)" : "Industrial Piston (T2)");
        add(ERItems.PRECISION_PUMP.get(),
                french ? "Pompe de précision (T3)" : "Precision Fluid Pump (T3)");
        add(ERItems.LITHOGRAPHY_LENS.get(),
                french ? "Lentille de lithographie (T4)" : "Lithography Optical Lens (T4)");
        add(ERItems.QUANTUM_COIL.get(),
                french ? "Bobine quantique (T6)" : "Quantum Superconducting Coil (T6)");
        add(ERItems.STELLAR_EMITTER.get(),
                french ? "Émetteur stellaire (T8)" : "Stellar Field Emitter (T8)");
        add(ERItems.CATALYTIC_BED.get(),
                french ? "Lit de catalyseur" : "Catalytic Bed");
        add(ERItems.CATALYTIC_MEMBRANE.get(),
                french ? "Membrane catalytique" : "Catalytic Membrane");
        add(ERItems.HIGH_TEMP_SEAL.get(),
                french ? "Joint haute température" : "High-Temperature Seal");
        add(ERItems.HEAT_EXCHANGER.get(),
                french ? "Échangeur thermique" : "Industrial Heat Exchanger");
        add(ERItems.ENGINEERING_POLYMER.get(),
                french ? "Polymère technique" : "Engineering Polymer");
        add(ERItems.HIGH_PURITY_SILICON_INGOT.get(),
                french ? "Lingot de silicium haute pureté" : "High-Purity Silicon Ingot");
        add(ERItems.POLISHED_WAFER.get(),
                french ? "Wafer de silicium poli" : "Polished Silicon Wafer");
        add(ERItems.PHOTOMASK_ARCANE.get(),
                french ? "Photomasque arcanique (T5)" : "Arcane Photomask (T5)");
        add(ERItems.PHOTOMASK_PHOTONIC.get(),
                french ? "Photomasque photonique (T7)" : "Photonic Photomask (T7)");
        add(ERItems.PHOTOMASK_TRANSFINITE.get(),
                french ? "Photomasque neutronium (T10)" : "Neutronium Photomask (T10)");
        add(ERItems.CRYOGENIC_TANK.get(),
                french ? "Réservoir cryogénique" : "Cryogenic Pressure Tank");
        add(ERItems.MULTILAYER_INSULATION.get(),
                french ? "Isolant multicouche MLI" : "Multi-Layer Thermal Insulation");
        add(ERItems.SUPERCONDUCTING_COIL.get(),
                french ? "Bobine supraconductrice" : "Superconducting Coil");
        add(ERItems.GENETIC_MATRIX.get(),
                french ? "Matrice génétique stabilisée" : "Stabilized Genetic Matrix");
        add(ERItems.STABILIZED_ENZYME.get(),
                french ? "Enzyme stabilisée" : "Stabilized Bio-Enzyme");
        add(ERItems.BIOACTIVE_COMPOSITE.get(),
                french ? "Composite bioactif" : "Bioactive Composite");
        add(ERItems.VACUUM_CHAMBER.get(),
                french ? "Chambre à vide toroïdale" : "Toroidal Vacuum Chamber");
        add(ERItems.SUPERCONDUCTING_MAGNET.get(),
                french ? "Aimant dipolaire supraconducteur" : "Superconducting Dipole Magnet");
        add(ERItems.ISOTOPIC_TARGET.get(),
                french ? "Cible isotopique" : "Isotopic Bombardment Target");
        add(ERItems.TRANSMUTATION_CATALYST.get(),
                french ? "Catalyseur de transmutation" : "Transmutation Catalyst");
        add(ERItems.EXOTIC_ISOTOPE.get(),
                french ? "Isotope exotique" : "Exotic Isotope");
        add(ERItems.EXOTIC_ALLOY_INGOT.get(),
                french ? "Lingot d'alliage exotique" : "Exotic Alloy Ingot");
        add(ERItems.GRAVITON_CRUCIBLE.get(),
                french ? "Creuset à gravitons" : "Graviton Crucible");
        add(ERItems.CHAOTIC_MATRIX.get(),
                french ? "Matrice chaotique raffinée" : "Refined Chaotic Matrix");
        add(ERItems.QUANTUM_CONTAINMENT_CHAMBER.get(),
                french ? "Chambre de confinement quantique" : "Quantum Containment Chamber");
        add(ERItems.QUANTUM_CAPACITOR.get(),
                french ? "Condensateur quantique" : "Quantum Capacitor");
        add(ERItems.SPACETIME_ANCHOR.get(),
                french ? "Ancrage spatio-temporel" : "Spacetime Anchor");
        add(ERItems.DEGENERATE_MATTER.get(),
                french ? "Matière dégénérée" : "Degenerate Matter");
        add(ERItems.STABILIZED_SPACETIME_DEFECT.get(),
                french ? "Défaut spatio-temporel stabilisé" : "Stabilized Spacetime Defect");
        add(ERItems.MUTAGENIC_ENZYME.get(),
                french ? "Enzyme mutagène (T3)" : "Mutagenic Enzyme (T3)");
        add(ERItems.ARCANE_MYCELIUM_CULTURE.get(),
                french ? "Culture mycélienne arcanique (T5)" : "Arcane Mycelium Culture (T5)");
        add(ERItems.DRACONIC_GENOME_STRAND.get(),
                french ? "Brin génomique draconique (T8)" : "Draconic Genome Strand (T8)");
        add(ERItems.SINGULARITY_METALLURGY.get(),
                french ? "Singularité métallurgique (T10)" : "Metallurgical Singularity (T10)");
        add(ERItems.SINGULARITY_CHEMISTRY.get(),
                french ? "Singularité chimique (T10)" : "Chemical Singularity (T10)");
        add(ERItems.SINGULARITY_MICROELECTRONICS.get(),
                french ? "Singularité microélectronique (T10)" : "Microelectronic Singularity (T10)");
        add(ERBlocks.ENRICHED_FARMLAND.get(),
                french ? "Terre fertile enrichie (T1)" : "Enriched Farmland (T1)");
        add(ERBlocks.CATALYTIC_FARMLAND.get(),
                french ? "Terre fertile catalytique (T3)" : "Catalytic Farmland (T3)");
        add(ERBlocks.ARCANE_FARMLAND.get(),
                french ? "Terre fertile arcanique (T5)" : "Arcane Farmland (T5)");
        add(ERBlocks.BIOQUANTUM_FARMLAND.get(),
                french ? "Terre fertile bio-quantique (T7)" : "Bio-Quantum Farmland (T7)");
        add(ERBlocks.ENTROPIC_FARMLAND.get(),
                french ? "Terre fertile entropique (T9)" : "Entropic Farmland (T9)");
        add(ERItems.SINGULARITY_ARCANA.get(),
                french ? "Singularité arcanique (T10)" : "Arcane Singularity (T10)");
        add(ERItems.SINGULARITY_GENETICS.get(),
                french ? "Singularité génétique (T10)" : "Genetic Singularity (T10)");
        add(ERItems.SINGULARITY_SIMULATION.get(),
                french ? "Singularité de simulation (T10)" : "Simulation Singularity (T10)");
        add(ERItems.SINGULARITY_NUCLEAR.get(),
                french ? "Singularité nucléaire (T10)" : "Nuclear Singularity (T10)");
        add(ERItems.SINGULARITY_ORBITAL.get(),
                french ? "Singularité orbitale (T10)" : "Orbital Singularity (T10)");
        add("tooltip.entropic_research.upgrade.speed",
                french ? "+75% vitesse par module (max 4 = x4.0), +75% FE/t" : "+75% speed per module (max 4 = x4.0), +75% FE/t");
        add("tooltip.entropic_research.upgrade.efficiency",
                french ? "-12.5% FE/t par module (max 4 = -50% FE/t)" : "-12.5% FE/t per module (max 4 = -50% FE/t)");
        add("tooltip.entropic_research.upgrade.parallel_t1",
                french ? "Traitement parallèle x2 par cycle (FE proportionnel au lot)" : "x2 parallel batch processing per cycle (scales FE per batch)");
        add("tooltip.entropic_research.upgrade.parallel_t2",
                french ? "Traitement parallèle x4 par cycle (FE proportionnel au lot)" : "x4 parallel batch processing per cycle (scales FE per batch)");
        add("tooltip.entropic_research.upgrade.parallel_t3",
                french ? "Traitement parallèle x8 par cycle (FE proportionnel au lot)" : "x8 parallel batch processing per cycle (scales FE per batch)");
        add("tooltip.entropic_research.upgrade.parallel_t4",
                french ? "Traitement parallèle x16 par cycle (FE proportionnel au lot)" : "x16 parallel batch processing per cycle (scales FE per batch)");
        add("tooltip.entropic_research.upgrade.usage",
                french ? "Clic droit sur une machine/contrôleur pour installer (Maj + clic droit main vide pour retirer)" : "Right-click any machine/controller to install (Shift + empty-hand right-click to remove)");
        add("message.entropic_research.upgrade.installed",
                french ? "Upgrade installé ! [Vitesse %s/4 | Eff %s/4 | Parallèle x%s]" : "Upgrade installed! [Speed %s/4 | Eff %s/4 | Parallel x%s]");
        add("message.entropic_research.upgrade.removed",
                french ? "Upgrade retiré : %s" : "Upgrade removed: %s");
        add("message.entropic_research.upgrade.full",
                french ? "Capacité d'upgrade maximale atteinte pour ce type !" : "Maximum upgrade capacity reached for this type!");
        add("jade.entropic_research.upgrades",
                french ? "Upgrades : Vit %s/4 | Eff %s/4 | Parallèle x%s" : "Upgrades: Spd %s/4 | Eff %s/4 | Parallel x%s");
        add(ERBlocks.BLAST_FURNACE_CONTROLLER.get(),
                french ? "Contrôleur de haut-fourneau" : "Blast Furnace Controller");
        add(ERBlocks.ITEM_INPUT_PORT.get(),
                french ? "Port d'entrée d'objets" : "Item Input Port");
        add(ERBlocks.ITEM_OUTPUT_PORT.get(),
                french ? "Port de sortie d'objets" : "Item Output Port");
        add(ERBlocks.FLUID_INPUT_PORT.get(),
                french ? "Port d'entrée de fluides" : "Fluid Input Port");
        add(ERBlocks.FLUID_OUTPUT_PORT.get(),
                french ? "Port de sortie de fluides" : "Fluid Output Port");
        add(ERBlocks.ENERGY_INPUT_PORT.get(),
                french ? "Port d'entrée d'énergie" : "Energy Input Port");
        add(ERBlocks.REDSTONE_PORT.get(),
                french ? "Port de contrôle Redstone" : "Redstone Control Port");
        add(ERBlocks.ELECTRIC_HEATER_PORT.get(),
                french ? "Port de chauffage électrique" : "Electric Heater Port");
        add(ERBlocks.INDUSTRIAL_STEEL_CASING.get(),
                french ? "Revêtement en acier industriel" : "Industrial Steel Casing");
        add(ERBlocks.DISTILLATION_TOWER_CONTROLLER.get(),
                french ? "Contrôleur de tour de distillation" : "Distillation Tower Controller");
        add(ERBlocks.CLEANROOM_CASING.get(),
                french ? "Revêtement de salle blanche" : "Cleanroom Casing");
        add(ERBlocks.CLEANROOM_GLASS.get(),
                french ? "Vitre de salle blanche" : "Cleanroom Glass");
        add(ERBlocks.CLEANROOM_CONTROLLER.get(),
                french ? "Contrôleur de salle blanche" : "Cleanroom Controller");
        add(ERBlocks.REINFORCED_ALLOY_CASING.get(),
                french ? "Revêtement en alliage renforcé (Grade T3)" : "Reinforced Alloy Casing (Tier T3)");
        add(ERBlocks.CERAMIC_COMPOSITE_CASING.get(),
                french ? "Revêtement composite céramique (Grade T5)" : "Ceramic Composite Casing (Tier T5)");
        add(ERBlocks.PETROCHEMICAL_CORE.get(),
                french ? "Colonne de craquage catalytique" : "Catalytic Cracking Core");
        add(ERBlocks.PETROCHEMICAL_CONTROLLER.get(),
                french ? "Contrôleur de complexe pétrochimique" : "Petrochemical Complex Controller");
        add(ERBlocks.PHOTOLITHOGRAPHY_CORE.get(),
                french ? "Optique laser de photolithographie" : "Laser Lithography Optics");
        add(ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get(),
                french ? "Contrôleur d'unité de photolithographie" : "Photolithography Unit Controller");
        add(ERBlocks.SUPERCONDUCTING_CASING.get(),
                french ? "Revêtement supraconducteur (Grade T7)" : "Superconducting Casing (Tier T7)");
        add(ERBlocks.CRYOGENIC_CORE.get(),
                french ? "Colonne de liquéfaction cryogénique" : "Cryogenic Liquefaction Core");
        add(ERBlocks.CRYOGENIC_CONTROLLER.get(),
                french ? "Contrôleur de centrale cryogénique" : "Cryogenic Plant Controller");
        add(ERBlocks.BIOREACTOR_CORE.get(),
                french ? "Colonne de culture technomagique" : "Technomagic Culture Column Core");
        add(ERBlocks.BIOREACTOR_CONTROLLER.get(),
                french ? "Contrôleur de bioréacteur technomagique" : "Technomagic Bioreactor Controller");
        add(ERBlocks.ACCELERATOR_CORE.get(),
                french ? "Noyau magnétique d'accélérateur" : "Accelerator Dipole Magnet Core");
        add(ERBlocks.ACCELERATOR_CONTROLLER.get(),
                french ? "Contrôleur d'accélérateur de particules" : "Particle Accelerator Controller");
        add(ERBlocks.DRACONIC_CASING.get(),
                french ? "Revêtement en matière draconique (Grade T9)" : "Draconic Matter Casing (Tier T9)");
        add(ERBlocks.EXOTIC_FORGE_CORE.get(),
                french ? "Noyau de forge exotique" : "Exotic Matter Forge Core");
        add(ERBlocks.EXOTIC_FORGE_CONTROLLER.get(),
                french ? "Contrôleur de forge de matière exotique" : "Exotic Matter Forge Controller");
        add(ERBlocks.QUANTUM_STABILIZER_CORE.get(),
                french ? "Noyau de confinement quantique" : "Quantum Containment Core");
        add(ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get(),
                french ? "Contrôleur de stabilisateur quantique" : "Quantum Stabilizer Controller");
        add(ERBlocks.ARCANE_CASING.get(),
                french ? "Revêtement arcanique" : "Arcane Casing");
        add(ERBlocks.ARCANE_GLASS.get(),
                french ? "Vitre arcanique" : "Arcane Glass");
        add(ERBlocks.ARCANE_FOCUS_CORE.get(),
                french ? "Noyau de focalisation arcanique" : "Arcane Focus Core");
        add(ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get(),
                french ? "Contrôleur de chambre de convergence" : "Convergence Chamber Controller");
        add(ERBlocks.SHIELDED_CASING.get(),
                french ? "Revêtement blindé anti-radiation" : "Radiation-Shielded Casing");
        add(ERBlocks.SHIELDED_GLASS.get(),
                french ? "Vitre borosilicate blindée" : "Shielded Borosilicate Glass");
        add(ERBlocks.PLASMA_CONTAINMENT_CORE.get(),
                french ? "Noyau de confinement plasma" : "Plasma Containment Core");
        add(ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get(),
                french ? "Contrôleur de synthétiseur à plasma" : "Plasma Synthesizer Controller");
        add(ERBlocks.ENTROPIC_CASING.get(),
                french ? "Revêtement d'entropie inversée" : "Reversed-Entropy Casing");
        add(ERBlocks.ENTROPIC_GLASS.get(),
                french ? "Vitre d'horizon entropique" : "Entropic Horizon Glass");
        add(ERBlocks.SINGULARITY_STABILIZER_CORE.get(),
                french ? "Noyau stabilisateur de singularité" : "Singularity Stabilizer Core");
        add(ERBlocks.ENTROPY_REVERSER_CONTROLLER.get(),
                french ? "Contrôleur d'Inverseur d'Entropie" : "Entropy Reverser Controller");
        add(ERBlocks.FUSION_MATRIX_CORE.get(),
                french ? "Noyau matriciel de fusion draconique" : "Draconic Fusion Matrix Core");
        add(ERBlocks.FUSION_CHAMBER_CONTROLLER.get(),
                french ? "Contrôleur de chambre de fusion draconique" : "Draconic Fusion Chamber Controller");
        add(ERBlocks.EXTREME_ASSEMBLY_CORE.get(),
                french ? "Noyau d'assemblage transfini" : "Transfinite Assembly Core");
        add(ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get(),
                french ? "Contrôleur d'assembleur transfini" : "Transfinite Extreme Assembler Controller");
        add(ERBlocks.RESEARCH_BENCH.get(),
                french ? "Banc de recherche" : "Research Bench");
        add(ERBlocks.CRUSHED_DUST.get(),
                french ? "Poussière minérale" : "Crushed Mineral Dust");
        add(ERBlocks.ENTROPIC_SIEVE.get(),
                french ? "Tamis entropique" : "Entropic Sieve");
        add("generator.entropic_research.skyblock",
                french ? "Beyond Entropy — Skyblock" : "Beyond Entropy — Skyblock");

        // Catégories & textes EMI
        add("emi.category.entropic_research.mechanical_pressing",
                french ? "Presse mécanique" : "Mechanical Press");
        add("emi.category.entropic_research.crushing",
                french ? "Broyeur" : "Crusher");
        add("emi.category.entropic_research.fluid_washing",
                french ? "Laveur à fluides" : "Fluid Washer");
        add("emi.category.entropic_research.circuit_assembly",
                french ? "Assembleur de circuits" : "Circuit Assembler");
        add("emi.category.entropic_research.chemical_reaction",
                french ? "Réacteur chimique" : "Chemical Reactor");
        add("emi.category.entropic_research.dna_sequencing",
                french ? "Séquenceur ADN" : "DNA Sequencer");
        add("emi.category.entropic_research.distillation",
                french ? "Tour de distillation (5x9x5)" : "Distillation Tower (5x9x5)");
        add("emi.category.entropic_research.cleanroom_fabrication",
                french ? "Salle blanche (9x4x7)" : "Cleanroom Wafer Fab (9x4x7)");
        add("emi.category.entropic_research.petrochemical_processing",
                french ? "Complexe pétrochimique (11x7x7)" : "Petrochemical Complex (11x7x7)");
        add("emi.category.entropic_research.photolithography",
                french ? "Unité de photolithographie (7x7x11)" : "Photolithography Unit (7x7x11)");
        add("emi.category.entropic_research.cryogenic_processing",
                french ? "Centrale cryogénique (13x7x9)" : "Cryogenic Plant (13x7x9)");
        add("emi.category.entropic_research.bioreactor_processing",
                french ? "Bioréacteur technomagique (13x9x13)" : "Technomagic Bioreactor (13x9x13)");
        add("emi.category.entropic_research.particle_acceleration",
                french ? "Accélérateur de particules (31x7x31)" : "Particle Accelerator (31x7x31)");
        add("emi.category.entropic_research.exotic_forging",
                french ? "Forge de matière exotique (19x23x19)" : "Exotic Matter Forge (19x23x19)");
        add("emi.category.entropic_research.quantum_stabilization",
                french ? "Stabilisateur quantique (31x37x31)" : "Quantum Stabilizer (31x37x31)");
        add("emi.category.entropic_research.arcane_convergence",
                french ? "Convergence arcanique (11x9x11)" : "Arcane Convergence (11x9x11)");
        add("emi.category.entropic_research.high_energy_synthesis",
                french ? "Synthèse haute énergie (11x13x11)" : "High-Energy Synthesis (11x13x11)");
        add("emi.category.entropic_research.entropy_reversal",
                french ? "Inversion d'Entropie (65x49x65)" : "Entropy Reversal (65x49x65)");
        add("emi.category.entropic_research.draconic_fusion_chamber",
                french ? "Chambre de fusion draconique (21x27x33)" : "Draconic Fusion Chamber (21x27x33)");
        add("emi.category.entropic_research.extreme_molecular_assembly",
                french ? "Assembleur transfini (17x17x17)" : "Extreme Molecular Assembler (17x17x17)");
        add("emi.entropic_research.fusion_tier.1",
                french ? "Palier : Draconium  |  AE2 Pattern Provider direct" : "Tier: Draconium  |  Direct AE2 Pattern Provider");
        add("emi.entropic_research.fusion_tier.2",
                french ? "Palier : Wyvern  |  AE2 Pattern Provider direct" : "Tier: Wyvern  |  Direct AE2 Pattern Provider");
        add("emi.entropic_research.fusion_tier.3",
                french ? "Palier : Draconic  |  AE2 Pattern Provider direct" : "Tier: Draconic  |  Direct AE2 Pattern Provider");
        add("emi.entropic_research.fusion_tier.4",
                french ? "Palier : Chaotic  |  AE2 Pattern Provider direct" : "Tier: Chaotic  |  Direct AE2 Pattern Provider");
        add("emi.entropic_research.extreme_tier.1",
                french ? "Palier 1 (3x3)  |  AE2 Pattern Provider direct" : "Tier 1 (3x3)  |  Direct AE2 Pattern Provider");
        add("emi.entropic_research.extreme_tier.2",
                french ? "Palier 2 (5x5)  |  AE2 Pattern Provider direct" : "Tier 2 (5x5)  |  Direct AE2 Pattern Provider");
        add("emi.entropic_research.extreme_tier.3",
                french ? "Palier 3 (7x7)  |  AE2 Pattern Provider direct" : "Tier 3 (7x7)  |  Direct AE2 Pattern Provider");
        add("emi.entropic_research.extreme_tier.4",
                french ? "Palier 4 (9x9)  |  AE2 Pattern Provider direct" : "Tier 4 (9x9)  |  Direct AE2 Pattern Provider");
        add("emi.category.entropic_research.blast_furnace",
                french ? "Haut-fourneau" : "Blast Furnace");
        add("emi.category.entropic_research.research",
                french ? "Banc de recherche" : "Research Bench");
        add("emi.category.entropic_research.sieving",
                french ? "Tamis entropique" : "Entropic Sieve");
        add("emi.entropic_research.sieve_hint",
                french ? "Clic droit (manuel) ou automatisé (%s FE/t + coffre dessous)" : "Right-click (manual) or automated (%s FE/t + chest below)");
        add("emi.category.entropic_research.multiblock_structures",
                french ? "Structures multiblocks (3D)" : "Multiblock Structures (3D)");
        add("emi.entropic_research.prereq",
                french ? "Prérequis : %s" : "Requires: %s");
        add("emi.entropic_research.multiblock.all_layers",
                french ? "Toutes" : "All");
        add("emi.entropic_research.multiblock.all_btn",
                french ? "Tout" : "All");
        add("emi.entropic_research.multiblock.layer",
                french ? "Y : %s/%s" : "Y: %s/%s");
        add("emi.entropic_research.multiblock.help_btn",
                french ? "Aide" : "Help");
        add("emi.entropic_research.multiblock.tip.prev_layer",
                french ? "Couche précédente (-1, Maj : -5)" : "Previous layer (-1, Shift: -5)");
        add("emi.entropic_research.multiblock.tip.next_layer",
                french ? "Couche suivante (+1, Maj : +5)" : "Next layer (+1, Shift: +5)");
        add("emi.entropic_research.multiblock.tip.all_layers",
                french ? "Afficher toutes les couches (3D complète)" : "Show all layers (full 3D)");
        add("emi.entropic_research.multiblock.tip.spin",
                french ? "Pause / Reprise de la rotation auto" : "Pause / Resume auto-rotation");
        add("emi.entropic_research.multiblock.tip.reset",
                french ? "Réinitialiser la caméra et les couches" : "Reset camera and layer view");
        add("emi.entropic_research.multiblock.tip.drag",
                french ? "Clic gauche + glisser dans la vue 3D pour tourner." : "Left-click & drag inside the 3D view to rotate.");
        add("emi.entropic_research.multiblock.tip.particles",
                french ? "Utilise +/- (ou Maj) pour inspecter couche par couche." : "Use +/- (or Shift) to inspect layer by layer.");
        add("emi.entropic_research.multiblock.note.blast_furnace",
                french
                        ? "Centre creux (Air). Les ports d'objets sont optionnels et peuvent remplacer n'importe quelle brique."
                        : "Hollow air center. Item ports are optional and can replace any firebrick casing.");
        add("emi.entropic_research.multiblock.note.distillation_tower",
                french
                        ? "Colonne fractionnée 5x9x5 à 3 plateaux et conduites latérales en cuivre. Utilisez 2 Ports Fluide Sortie."
                        : "5x9x5 fractionating column with 3 trays and side copper reflux pipes. Use 2 Fluid Output Ports.");
        add("emi.entropic_research.multiblock.note.cleanroom",
                french
                        ? "Laboratoire stérile horizontal 9x4x7 avec vestibule frontal, 2 postes internes et plafond HEPA. Accès direct au Contrôleur depuis l'extérieur."
                        : "9x4x7 horizontal sterile lab with front airlock, 2 internal workstations, and HEPA filter ceiling. Direct exterior access to the Controller.");
        add("emi.entropic_research.multiblock.note.convergence_chamber",
                french
                        ? "Sanctuaire ouvert 11x9x11 à 4 obélisques runiques et Noyau de focalisation central. Fusionne Tech T4 + Botania + Ars Nouveau + FE !"
                        : "11x9x11 open sanctuary with 4 runic obelisks and central Focus Core. Merges T4 Tech + Botania + Ars Nouveau + FE!");
        add("emi.entropic_research.multiblock.note.plasma_synthesizer",
                french
                        ? "Confinement électromagnétique vertical 11x13x11 à 2 bobines solénoïdes opposées. Haute énergie (16k–786k FE/t) pour T6–T11 !"
                        : "11x13x11 vertical electromagnetic confinement with 2 opposed solenoid coils. High-energy (16k–786k FE/t) for T6–T11!");
        add("emi.entropic_research.multiblock.note.entropy_reverser",
                french
                        ? "Monument cosmique 65x49x65 (T12) à 4 satellites autonomes, bras de confinement et singularité centrale colossale (validation sparse, ~980 blocs) !"
                        : "65x49x65 cosmic monument (T12) with 4 autonomous satellites, containment arms, and colossal central singularity (sparse validation, ~980 blocks)!");
        add("emi.entropic_research.multiblock.note.fusion_chamber",
                french
                        ? "Cathédrale technomagique 21x27x33 (T9) à nef gothique et 8 injecteurs de fusion automatisant Draconic Fusion : Pattern Provider AE2 sur le Contrôleur !"
                        : "21x27x33 technomagic Fusion Cathedral (T9) with Gothic nave and 8 wall injectors automating Draconic Fusion: attach an AE2 Pattern Provider to the Controller!");
        add("emi.entropic_research.multiblock.note.extreme_assembler",
                french
                        ? "Plateforme extradimensionnelle 31x19x31 (T10) à hypercube 4D suspendu automatisant toutes les tables Re:Avaritia (3x3 à 9x9) via AE2 !"
                        : "31x19x31 extradimensional platform (T10) with suspended 4D hypercube automating all Re:Avaritia tables (3x3 to 9x9) via AE2!");
        add("emi.entropic_research.multiblock.note.petrochemical_complex",
                french
                        ? "Raffinerie asymétrique 11x7x7 (T3–T5) en 3 modules reliés par conduites cuivre, 3 Colonnes catalytiques et slot Catalyseur non consommé."
                        : "11x7x7 asymmetric refinery (T3–T5) with 3 pipe-linked modules, 3 Catalytic Cores, and a reusable Catalyst slot.");
        add("emi.entropic_research.multiblock.note.photolithography_unit",
                french
                        ? "Chaîne optique EUV allongée 7x7x11 (T4–T10) : source arrière, pont optique à lentilles et chambre wafer. Évolutive T5 → T7 → T11 !"
                        : "7x7x11 elongated EUV optical chain (T4–T10): rear laser source, overhead lens bridge, and wafer chamber. Upgradable T5 -> T7 -> T11!");
        add("emi.entropic_research.multiblock.note.cryogenic_plant",
                french
                        ? "Centrale cryogénique 13x7x9 (T5–T8) à 2 cuves cylindriques jumelles, échangeur central et compresseurs arrière. Boucle fermée N2/He !"
                        : "13x7x9 cryogenic plant (T5–T8) with twin cylindrical tanks, central heat exchanger, and rear compressors. Closed-loop N2/He!");
        add("emi.entropic_research.multiblock.note.technomagic_bioreactor",
                french
                        ? "Dôme biologique octogonal 13x9x13 (T6–T7) avec 4 chambres de culture périphériques, colonne centrale et slot Matrice génétique non consommé."
                        : "13x9x13 octagonal living dome (T6–T7) with 4 peripheral culture pods, central column, and reusable Genetic Matrix slot.");
        add("emi.entropic_research.multiblock.note.particle_accelerator",
                french
                        ? "Synchrotron 31x7x31 (T7–T8) à grande cour centrale libre, 8 stations magnétiques, injecteur linéaire et laboratoire de collision. Double refroidissement He/N2 !"
                        : "31x7x31 synchrotron (T7–T8) with open central courtyard, 8 magnet stations, linear injector, and collision chamber. Dual He/N2 cooling!");
        add("emi.entropic_research.multiblock.note.exotic_matter_forge",
                french
                        ? "Creuset vertical suspendu 19x23x19 (T8–T9) à 4 bras porteurs géants et injecteur sommital. Allume le Plasma de quarks et évolue T7 → T9 → T11 !"
                        : "19x23x19 suspended vertical crucible (T8–T9) with 4 giant gantry arms and overhead injector. Ignites Quark Plasma and upgrades T7 -> T9 -> T11!");
        add("emi.entropic_research.multiblock.note.quantum_stabilizer",
                french
                        ? "Observatoire temporel 31x37x31 (T10–T11) à flèche axiale et grande cage armillaire sommitale. Évolue de T9 Draconique à T11 Entropique !"
                        : "31x37x31 temporal observatory (T10–T11) with vertical spire and great armillary cage. Upgrades from T9 Draconic to T11 Entropic!");
        add("emi.entropic_research.multiblock.note.mek_dynamic_tank",
                french
                        ? "Mekanism — Modèle 3x3x3 (extensible jusqu'à 18x18x18). Arêtes en Dynamic Tank, faces en verre/valves, intérieur vide."
                        : "Mekanism — 3x3x3 starter (expandable up to 18x18x18). Dynamic Tank edges, glass/valves on faces, hollow air interior.");
        add("emi.entropic_research.multiblock.note.mek_evaporation",
                french
                        ? "Mekanism — Base 4x4 pleine, hauteur 3 à 18. Chauffez via Resistive Heater sur une Valve ou 4 Solar Generators sur les coins du haut."
                        : "Mekanism — Solid 4x4 floor, height 3–18. Heat via Resistive Heater on a Valve or 4 Advanced Solar Generators on top corners.");
        add("emi.entropic_research.multiblock.note.mek_induction_matrix",
                french
                        ? "Mekanism — Modèle 4x3x3 (extensible 18x18x18). Intérieur : au moins 1 Induction Cell + 1 Induction Provider (tous tiers)."
                        : "Mekanism — 4x3x3 starter (expandable 18x18x18). Interior needs at least 1 Induction Cell + 1 Induction Provider (any tier).");
        add("emi.entropic_research.multiblock.note.mek_boiler",
                french
                        ? "Mekanism — Modèle 3x5x3 (extensible 18x18x18). Superheating Elements en bas, 1 couche pleine de Pressure Dispersers, chambre vapeur vide au-dessus."
                        : "Mekanism — 3x5x3 starter (expandable 18x18x18). Superheating Elements below, full Pressure Disperser layer, empty steam cavity above.");
        add("emi.entropic_research.multiblock.note.mek_turbine",
                french
                        ? "Mekanism — Modèle 5x6x5 (extensible 17x18x17). Pensez à poser les Turbine Blades sur les Rotors avant de refermer !"
                        : "Mekanism — 5x6x5 starter (expandable 17x18x17). Attach Turbine Blades onto the Rotors before sealing the shell!");
        add("emi.entropic_research.multiblock.note.mek_fission",
                french
                        ? "Mekanism — Modèle 3x4x3 (extensible 18x18x18). Colonnes de Fuel Assemblies en damier coiffées chacune d'un Control Rod Assembly."
                        : "Mekanism — 3x4x3 starter (expandable 18x18x18). Checkerboard Fuel Assembly columns each topped with a Control Rod Assembly.");
        add("emi.entropic_research.multiblock.note.mek_sps",
                french
                        ? "Mekanism — Cube chanfreiné 7x7x7 (60 SPS Casings). Placez les Supercharged Coils à l'intérieur, face aux SPS Ports d'énergie."
                        : "Mekanism — 7x7x7 chamfered cube (60 SPS Casings). Place Supercharged Coils inside facing the energy SPS Ports.");
        add("emi.entropic_research.multiblock.note.mek_fusion",
                french
                        ? "Mekanism — Cube chanfreiné 5x5x5 (36 Frames). Contrôleur au centre du toit, Laser Focus Matrix sur une face pour l'allumage."
                        : "Mekanism — 5x5x5 chamfered cube (36 Frames). Controller at top center, Laser Focus Matrix on a side face for ignition.");
        add("emi.entropic_research.multiblock.note.omni_matter_well",
                french
                        ? "OmniSequence — Mégastructure 41x27x41 (44 baies de service). Utilisez Projection + Auto-Build directement depuis le Contrôleur !"
                        : "OmniSequence — 41x27x41 megastructure (44 service bays). Use Projection + Auto-Build directly from the Controller!");
        add("emi.entropic_research.multiblock.note.omni_sequence_array",
                french
                        ? "OmniSequence — Mégastructure 61x29x61 (7 200 patterns). Utilisez Projection + Auto-Build ou un Folded Building Package."
                        : "OmniSequence — 61x29x61 megastructure (7,200 patterns). Use Projection + Auto-Build or a Folded Building Package.");
        add("emi.entropic_research.multiblock.note.omni_computation",
                french
                        ? "OmniSequence — Mégastructure 65x35x65. Utilisez Projection + Auto-Build depuis le Contrôleur pour assembler sans erreur."
                        : "OmniSequence — 65x35x65 megastructure. Use Projection + Auto-Build from the Controller for effortless assembly.");
        add("emi.entropic_research.multiblock.note.omni_singularity_hub",
                french
                        ? "OmniSequence — Colosse 97x129x97 (puits central 3x3 libre). Assemblez-le via Folding Assembler / Auto-Build !"
                        : "OmniSequence — 97x129x97 colossus (keep central 3x3 light shaft clear). Deploy via Folding Assembler / Auto-Build!");
        add("emi.entropic_research.multiblock.note.omni_star_orrery",
                french
                        ? "OmniSequence — Corps central 3x3x3 (1 Core + 22 Casings + 4 Ports). Nécessite aussi la fondation 37x37x4 (928 blocs, projetable en jeu)."
                        : "OmniSequence — 3x3x3 central body (1 Core + 22 Casings + 4 Ports). Also requires the 37x37x4 foundation (928 blocks, projectable in-world).");

        // HUD Jade (ART-11)
        add("config.jade.plugin_entropic_research.machine_info",
                french ? "Entropic Research — Infos machines" : "Entropic Research — Machine Info");
        add("jade.entropic_research.formed",
                french ? "Multiblock : Formé" : "Multiblock: Formed");
        add("jade.entropic_research.incomplete",
                french ? "Multiblock : Incomplet (clic droit pour le guide)" : "Multiblock: Incomplete (right-click for guide)");
        add("jade.entropic_research.structural_tier",
                french ? "Grade structurel : %s" : "Structural Tier: %s");
        add("tier.entropic_research.structural.none",
                french ? "Standard" : "Standard");
        add("tier.entropic_research.structural.steel",
                french ? "T1 — Acier / Réfractaire" : "T1 — Steel / Refractory");
        add("tier.entropic_research.structural.reinforced_alloy",
                french ? "T3 — Alliage renforcé" : "T3 — Reinforced Alloy");
        add("tier.entropic_research.structural.ceramic_composite",
                french ? "T5 — Composite céramique" : "T5 — Ceramic Composite");
        add("tier.entropic_research.structural.superconducting",
                french ? "T7 — Alliage supraconducteur" : "T7 — Superconducting Alloy");
        add("tier.entropic_research.structural.draconic",
                french ? "T9 — Matière draconique" : "T9 — Draconic Matter");
        add("tier.entropic_research.structural.transfinite",
                french ? "T11 — Matière transfinie" : "T11 — Transfinite Matter");
        add("emi.entropic_research.min_tier",
                french ? "Grade requis : %s" : "Required Tier: %s");
        add("emi.entropic_research.catalyst_reusable",
                french ? "Catalyseur réutilisable (non consommé)" : "Reusable Catalyst (not consumed)");
        add("emi.entropic_research.catalyst_durable",
                french ? "Catalyseur à durabilité (-%s / cycle)" : "Durable Catalyst (-%s durability / cycle)");
        add("jade.entropic_research.status",
                french ? "État : %s" : "Status: %s");
        add("jade.entropic_research.booting",
                french ? "Initialisation : %s%%" : "Initializing: %s%%");
        add("jade.entropic_research.progress",
                french ? "Progression : %s%%" : "Progress: %s%%");
        add("jade.entropic_research.generation",
                french ? "Production : +%s FE/t" : "Output: +%s FE/t");
        add("jade.entropic_research.steam_output",
                french ? "Vapeur : +%s mB/t" : "Steam: +%s mB/t");
        add("jade.entropic_research.research_selected",
                french ? "Recherche : %s" : "Research: %s");

        // États diagnostiques, GUI & tooltips
        add(MachineState.IDLE.translationKey(), french ? "En attente" : "Idle");
        add(MachineState.WORKING.translationKey(), french ? "En cours" : "Working");
        add(MachineState.BLOCKED_OUTPUT.translationKey(), french ? "Sortie bloquée" : "Output Blocked");
        add(MachineState.NO_ENERGY.translationKey(), french ? "Énergie / chauffe insuff." : "Low Energy / Heat");
        add(MachineState.BOOTING.translationKey(), french ? "Initialisation..." : "Booting...");
        add(MachineState.PAUSED.translationKey(), french ? "Pause (Redstone)" : "Paused (Redstone)");
        add("gui.entropic_research.purge", french ? "Purge" : "Purge");
        add("tooltip.entropic_research.purge_fluids",
                french ? "Vider tous les réservoirs fluides de cette machine" : "Drain all fluid tanks of this machine");

        // Configuration d'Auto-Output par face (machines mono-bloc, style Mekanism)
        add("side.entropic_research.top", french ? "Haut" : "Top");
        add("side.entropic_research.bottom", french ? "Bas" : "Bottom");
        add("side.entropic_research.front", french ? "Avant" : "Front");
        add("side.entropic_research.back", french ? "Arrière" : "Back");
        add("side.entropic_research.left", french ? "Gauche" : "Left");
        add("side.entropic_research.right", french ? "Droite" : "Right");
        add("side.entropic_research.all", french ? "Toutes les faces" : "All sides");
        add("side.entropic_research.short.top", french ? "H" : "T");
        add("side.entropic_research.short.bottom", french ? "B" : "B");
        add("side.entropic_research.short.front", french ? "Av" : "F");
        add("side.entropic_research.short.back", french ? "Ar" : "Bk");
        add("side.entropic_research.short.left", french ? "G" : "L");
        add("side.entropic_research.short.right", french ? "D" : "R");
        add("direction.entropic_research.up", french ? "Haut" : "Up");
        add("direction.entropic_research.down", french ? "Bas" : "Down");
        add("direction.entropic_research.north", french ? "Nord" : "North");
        add("direction.entropic_research.south", french ? "Sud" : "South");
        add("direction.entropic_research.east", french ? "Est" : "East");
        add("direction.entropic_research.west", french ? "Ouest" : "West");
        add("gui.entropic_research.side_config.title", french ? "Sorties" : "Output");
        add("gui.entropic_research.side_config.auto_on", french ? "Auto : ON" : "Auto: ON");
        add("gui.entropic_research.side_config.auto_off", french ? "Auto : OFF" : "Auto: OFF");
        add("gui.entropic_research.side_config.all", french ? "Tout" : "All");
        add("gui.entropic_research.side_config.clear", french ? "Aucun" : "Clear");
        add("tooltip.entropic_research.auto_output.kind.items",
                french ? "Type : Objets" : "Type: Items");
        add("tooltip.entropic_research.auto_output.kind.items_and_fluid",
                french ? "Type : Objets & Fluide" : "Type: Items & Fluid");
        add("tooltip.entropic_research.auto_output.kind.fluid",
                french ? "Type : Fluide (Vapeur)" : "Type: Fluid (Steam)");
        add("tooltip.entropic_research.auto_output.kind.energy",
                french ? "Type : Énergie (FE)" : "Type: Energy (FE)");
        add("tooltip.entropic_research.side_config.tab_title",
                french ? "Configuration Auto-Output" : "Auto-Output Side Config");
        add("tooltip.entropic_research.side_config.summary_on",
                french ? "Actif (%s face(s) sélectionnée(s))" : "Active (%s side(s) enabled)");
        add("tooltip.entropic_research.side_config.summary_off",
                french ? "En pause (%s face(s) sélectionnée(s))" : "Paused (%s side(s) enabled)");
        add("tooltip.entropic_research.side_config.click_open",
                french ? "Cliquer pour choisir les côtés de sortie" : "Click to configure output sides");
        add("tooltip.entropic_research.side_config.face_header", "%s (%s)");
        add("tooltip.entropic_research.side_config.side_output",
                french ? "Auto-Output : Activé" : "Auto-Output: Enabled");
        add("tooltip.entropic_research.side_config.side_paused",
                french ? "Auto-Output : En pause (Auto OFF)" : "Auto-Output: Paused (Auto OFF)");
        add("tooltip.entropic_research.side_config.side_off",
                french ? "Auto-Output : Désactivé" : "Auto-Output: Disabled");
        add("tooltip.entropic_research.side_config.neighbor",
                french ? "Adjacent : %s" : "Adjacent: %s");
        add("tooltip.entropic_research.side_config.click_toggle",
                french ? "Cliquer pour activer / désactiver" : "Click to toggle");
        add("tooltip.entropic_research.side_config.auto_toggle_on",
                french ? "Sortie automatique activée (cliquer pour couper)" : "Auto-Output enabled (click to disable)");
        add("tooltip.entropic_research.side_config.auto_toggle_off",
                french ? "Sortie automatique coupée (cliquer pour activer)" : "Auto-Output disabled (click to enable)");
        add("tooltip.entropic_research.side_config.all_tip",
                french ? "Activer la sortie auto sur les 6 faces" : "Enable auto-output on all 6 sides");
        add("tooltip.entropic_research.side_config.clear_tip",
                french ? "Désactiver toutes les faces" : "Disable all sides");
        add("jade.entropic_research.auto_output_on",
                french ? "Auto-Output : %s" : "Auto-Output: %s");
        add("jade.entropic_research.auto_output_off",
                french ? "Auto-Output (OFF) : %s" : "Auto-Output (OFF): %s");
        add("message.entropic_research.redstone_port.pause_high",
                french ? "Port Redstone : Pause sur signal Haut" : "Redstone Port: Pause on High signal");
        add("message.entropic_research.redstone_port.active_high",
                french ? "Port Redstone : Actif sur signal Haut" : "Redstone Port: Active on High signal");
        add("jade.entropic_research.redstone_mode.pause_high",
                french ? "Mode : Pause si signal Haut" : "Mode: Pause on High");
        add("jade.entropic_research.redstone_mode.active_high",
                french ? "Mode : Actif si signal Haut" : "Mode: Active on High");
        add("jade.entropic_research.redstone_signal_on",
                french ? "Signal Redstone : ACTIF (Comparateur : %s)" : "Redstone Signal: HIGH (Comparator: %s)");
        add("jade.entropic_research.redstone_signal_off",
                french ? "Signal Redstone : INACTIF (Comparateur : %s)" : "Redstone Signal: LOW (Comparator: %s)");
        add("diagnosis.entropic_research.tier.short", french ? "Grade ?" : "Tier?");
        add("diagnosis.entropic_research.tier.detail",
                french ? "Grade structurel requis : %s" : "Structural tier required: %s");
        add("diagnosis.entropic_research.catalyst.short", french ? "Catalyseur ?" : "Catalyst?");
        add("diagnosis.entropic_research.catalyst.detail",
                french ? "Catalyseur requis : %s" : "Catalyst required: %s");
        add("diagnosis.entropic_research.catalyst.unknown",
                french ? "catalyseur compatible" : "a compatible catalyst");
        add("diagnosis.entropic_research.fluid.short", french ? "Fluide ?" : "Fluid?");
        add("diagnosis.entropic_research.fluid.detail",
                french ? "Fluide requis : %s mB de %s" : "Fluid required: %s mB of %s");
        add("diagnosis.entropic_research.chunks_unloaded.short", french ? "Chunks ?" : "Chunks?");
        add("diagnosis.entropic_research.chunks_unloaded.detail",
                french ? "En pause : %s chunk(s) de la structure non chargé(s)" : "Paused: %s structure chunk(s) unloaded");
        add("tooltip.entropic_research.energy", french ? "Énergie : %s / %s FE" : "Energy: %s / %s FE");
        add("tooltip.entropic_research.energy_pct", french ? "Charge ports FE : %s%%" : "Energy Port Charge: %s%%");
        add("tooltip.entropic_research.target_filter",
                french ? "Filtre de sortie optionnel : verrouille une recette précise" : "Optional Output Filter: locks a specific recipe");
        add("tooltip.entropic_research.catalyst_slot",
                french ? "Slot Catalyseur : Lit ou Membrane catalytique (non consommé)" : "Catalyst Slot: Catalytic Bed or Membrane (not consumed)");
        add("tooltip.entropic_research.photomask_slot",
                french ? "Slot Photomasque : Masque T4 / T5 / T7 / T10 (non consommé)" : "Photomask Slot: T4 / T5 / T7 / T10 Mask (not consumed)");
        add("tooltip.entropic_research.cryo_catalyst_slot",
                french ? "Slot Échangeur / Catalyseur : Échangeur, Membrane ou Bobine (non consommé)" : "Exchanger / Catalyst Slot: Heat Exchanger, Membrane or Coil (not consumed)");
        add("tooltip.entropic_research.bio_catalyst_slot",
                french ? "Slot Matrice génétique : Matrice stabilisée (non consommée)" : "Genetic Matrix Slot: Stabilized Genetic Matrix (not consumed)");
        add("tooltip.entropic_research.accel_catalyst_slot",
                french ? "Slot Catalyseur de faisceau : Catalyseur de transmutation (non consommé)" : "Beam Catalyst Slot: Transmutation Catalyst (not consumed)");
        add("tooltip.entropic_research.exotic_catalyst_slot",
                french ? "Slot Creuset : Creuset à gravitons (non consommé)" : "Crucible Slot: Graviton Crucible (not consumed)");
        add("tooltip.entropic_research.quantum_catalyst_slot",
                french ? "Slot Ancrage : Ancrage spatio-temporel (non consommé)" : "Anchor Slot: Spacetime Anchor (not consumed)");
        add("tooltip.entropic_research.temperature", french ? "Température : %s / %s °C" : "Temperature: %s / %s °C");
        add("tooltip.entropic_research.water", french ? "Eau : %s / %s mB" : "Water: %s / %s mB");
        add("tooltip.entropic_research.steam", french ? "Vapeur : %s / %s mB" : "Steam: %s / %s mB");
        add("tooltip.entropic_research.fluid", french ? "Fluide : %s / %s mB" : "Fluid: %s / %s mB");
        add("tooltip.entropic_research.fluid_in", french ? "Fluide (entrée) : %s / %s mB" : "Input Fluid: %s / %s mB");
        add("tooltip.entropic_research.fluid_out", french ? "Fluide (sortie) : %s / %s mB" : "Output Fluid: %s / %s mB");
        add("gui.entropic_research.analyze", french ? "Analyser" : "Analyze");
        add("gui.entropic_research.entropy_phase.ignition", french ? "Allumage %s%%" : "Ignition %s%%");
        add("gui.entropic_research.entropy_phase.compression", french ? "Compression %s%%" : "Compression %s%%");
        add("gui.entropic_research.entropy_phase.lock", french ? "Verrouillage %s%%" : "Singularity %s%%");
        add("gui.entropic_research.entropy_phase.inversion", french ? "Inversion %s%%" : "Inversion %s%%");

        // Messages multiblock, ports & recherche
        add("message.entropic_research.multiblock_incomplete",
                french
                        ? "Structure incomplète (%s bloc(s) manquant(s)). Attendu : %s en [%s, %s, %s]."
                        : "Incomplete structure (%s block(s) missing). Expected: %s at [%s, %s, %s].");
        add("message.entropic_research.port_empty",
                french ? "Le port de sortie est vide." : "Output port is empty.");
        add("message.entropic_research.port_items",
                french ? "Port d'entrée : %s objet(s) en attente." : "Input port: %s item(s) buffered.");
        add("message.entropic_research.fluid_port_empty",
                french ? "Port de fluides : vide." : "Fluid port: empty.");
        add("message.entropic_research.fluid_port_status",
                french ? "Port de fluides : %s (%s / %s mB)" : "Fluid port: %s (%s / %s mB)");
        add("message.entropic_research.energy_port_status",
                french ? "Port d'énergie : %s / %s FE" : "Energy port: %s / %s FE");
        add("message.entropic_research.electric_heater_port.active",
                french ? "Chauffage électrique : cible %s °C (%s FE/t) · %s / %s FE"
                       : "Electric Heater: target %s °C (%s FE/t) · %s / %s FE");
        add("message.entropic_research.electric_heater_port.idle",
                french ? "Chauffage électrique : en veille (0 FE/t) · %s / %s FE"
                       : "Electric Heater: standby (0 FE/t) · %s / %s FE");
        add("jade.entropic_research.electric_heater.active",
                french ? "Chauffe électrique : cible %s °C (%s FE/t)"
                       : "Electric Heating: target %s °C (%s FE/t)");
        add("jade.entropic_research.electric_heater.idle",
                french ? "Chauffe électrique : en veille (aucune recette)"
                       : "Electric Heating: standby (no active recipe)");
        add("jade.entropic_research.electric_heater.energy",
                french ? "Énergie : %s / %s FE" : "Energy: %s / %s FE");
        add("tooltip.entropic_research.builder.mode_build",
                french ? "Mode actif : Construction" : "Active Mode: Build");
        add("tooltip.entropic_research.builder.mode_dismantle",
                french ? "Mode actif : Démontage sûr" : "Active Mode: Safe Dismantle");
        add("tooltip.entropic_research.builder.use",
                french ? "Clic droit sur un Contrôleur : assemble le multiblock depuis l'inventaire" : "Right-click a Controller: auto-build from inventory");
        add("tooltip.entropic_research.builder.upgrade",
                french ? "Revêtement supérieur en main secondaire : améliore la structure sur place" : "Higher-tier casing in offhand: upgrades structure in-place");
        add("tooltip.entropic_research.builder.dismantle",
                french ? "Maj + Clic droit en l'air : bascule Construction / Démontage sûr" : "Shift + Right-click air: toggle Build / Safe Dismantle");
        add("tooltip.entropic_research.builder.rotate",
                french ? "Clic droit sur une machine mono-bloc : pivote son orientation" : "Right-click a single-block machine: rotate facing");
        add("tooltip.entropic_research.builder.shift",
                french ? "Maj + Clic droit : particules de guidage & liste des blocs manquants" : "Shift + Right-click: guide particles & missing blocks list");
        add("tooltip.entropic_research.builder.ae2_linked",
                french ? "Réseau AE2 lié : [%s, %s, %s] (%s)" : "AE2 Linked: [%s, %s, %s] (%s)");
        add("tooltip.entropic_research.builder.ae2_hint",
                french ? "Maj + Clic droit sur un bloc AE2 : lier au réseau ME (stock + autocraft)" : "Shift + Right-click an AE2 block: link to ME network (auto-pull & autocraft)");
        add("tooltip.entropic_research.builder.compat",
                french ? "Compatible : Entropic Research & Mekanism (gratuit en Créatif)" : "Supports: Entropic Research & Mekanism (free in Creative)");
        add("message.entropic_research.builder_ae2_linked",
                french ? "Lié au réseau AE2 en [%s, %s, %s] (%s)." : "Linked to AE2 network at [%s, %s, %s] (%s).");
        add("message.entropic_research.builder_ae2_unlinked",
                french ? "Lien au réseau AE2 retiré." : "AE2 network link cleared.");
        add("message.entropic_research.builder_ae2_offline",
                french ? "Le réseau AE2 lié est hors ligne ou non chargé (utilisation de l'inventaire joueur)." : "Linked AE2 network is offline or unloaded (falling back to player inventory).");
        add("message.entropic_research.builder_ae2_pulled",
                french ? "AE2 : %s bloc(s) prélevé(s) directement du stockage ME." : "AE2: pulled %s block(s) directly from ME storage.");
        add("message.entropic_research.builder_ae2_stored",
                french ? "AE2 : %s bloc(s) démonté(s) renvoyé(s) dans le stockage ME." : "AE2: returned %s dismantled block(s) to ME storage.");
        add("message.entropic_research.builder_ae2_craft_started",
                french ? "AE2 : autocraft lancé pour %s !" : "AE2: autocraft started for %s!");
        add("message.entropic_research.builder_ae2_already_crafting",
                french ? "AE2 : déjà en cours de craft : %s" : "AE2: already crafting %s");
        add("message.entropic_research.builder_ae2_craft_failed",
                french ? "AE2 : impossible de lancer l'autocraft pour %s" : "AE2: could not start autocraft for %s");
        add("message.entropic_research.builder_ae2_no_pattern",
                french ? "AE2 : aucun pattern trouvé pour %s" : "AE2: no crafting pattern for %s");
        add("message.entropic_research.builder_ae2_reason_cpu",
                french ? "aucun CPU disponible" : "no free CPU");
        add("message.entropic_research.builder_ae2_reason_ingredients",
                french ? "ingrédients manquants" : "missing ingredients");
        add("message.entropic_research.builder_ae2_reason_offline",
                french ? "réseau hors ligne" : "network offline");
        add("message.entropic_research.builder_mode_build",
                french ? "Constructeur : mode Construction" : "Builder: Build mode");
        add("message.entropic_research.builder_mode_dismantle",
                french ? "Constructeur : mode Démontage sûr" : "Builder: Safe Dismantle mode");
        add("message.entropic_research.builder_dismantled",
                french ? "Multiblock démonté proprement (%s bloc(s) récupéré(s))." : "Multiblock safely dismantled (%s block(s) returned).");
        add("message.entropic_research.builder_dismantled_controller",
                french ? "Contrôleur récupéré dans l'inventaire." : "Controller returned to inventory.");
        add("message.entropic_research.builder_complete",
                french ? "Multiblock assemblé ! (%s bloc(s) posé(s))" : "Multiblock assembled! (%s block(s) placed)");
        add("message.entropic_research.builder_upgraded",
                french ? "Structure améliorée sur place (%s bloc(s) remplacé(s) → %s) !" : "Structure upgraded in-place (%s block(s) replaced -> %s)!");
        add("message.entropic_research.builder_upgraded_partial",
                french ? "Amélioration partielle : %s bloc(s) remplacé(s), encore %s× %s requis." : "Partial upgrade: %s block(s) replaced, %sx %s still needed.");
        add("message.entropic_research.builder_already_complete",
                french ? "Ce multiblock est déjà complet !" : "This multiblock is already complete!");
        add("message.entropic_research.builder_partial",
                french ? "Construction partielle : %s bloc(s) posé(s)." : "Partially built: %s block(s) placed.");
        add("message.entropic_research.builder_missing",
                french ? "Blocs manquants : %s" : "Missing blocks: %s");
        add("message.entropic_research.builder_obstructed",
                french ? "%s emplacement(s) bloqué(s) par des obstacles (particules rouges)." : "%s position(s) obstructed by blocks (flame particles).");
        add("message.entropic_research.builder_obstructed_at",
                french ? "%s obstacle(s) à dégager (premier en [%s, %s, %s])." : "%s obstruction(s) to clear (first at [%s, %s, %s]).");
        add("message.entropic_research.builder_footprint",
                french ? "Emprise : %sx%sx%s (%s blocs requis au total)." : "Footprint: %sx%sx%s (%s total blocks required).");
        add("message.entropic_research.builder_unloaded_chunks",
                french ? "%s position(s) dans des chunks non chargés (rapprochez-vous ou chargez la zone)." : "%s position(s) in unloaded chunks (move closer or load the area).");
        add("message.entropic_research.builder_omnisequence_builtin",
                french ? "Les contrôleurs OmniSequence intègrent déjà Projection + Auto-Build dans leur interface !" : "OmniSequence controllers already have built-in Projection + Auto-Build in their GUI!");
        add("message.entropic_research.skyblock.welcome",
                french ? "Bienvenue sur ton île Beyond Entropy Skyblock ! Ouvre le coffre et utilise le Tamis entropique (commande : /be_island home)." : "Welcome to your Beyond Entropy Skyblock island! Check the starter chest and Entropic Sieve (command: /be_island home).");
        add("message.entropic_research.nether_disabled",
                french ? "Le Nether est scellé dans Beyond Entropy Skyblock ! Synthétise toutes les ressources du Nether (Blaze, Quartz, Netherite, Wither...) via l'industrie Skyblock et HNN." : "The Nether is sealed in Beyond Entropy Skyblock! Synthesize all Nether resources (Blaze, Quartz, Netherite, Wither...) through Skyblock industry and HNN.");
        add("message.entropic_research.skyblock.void_rescue",
                french ? "Le champ entropique t'a rattrapé in extremis avant le vide !" : "The entropic field caught you right before the void!");
        add("message.entropic_research.skyblock.not_skyblock",
                french ? "Ce monde n'utilise pas le générateur Beyond Entropy Skyblock." : "This world does not use the Beyond Entropy Skyblock generator.");
        add("message.entropic_research.skyblock.teleported",
                french ? "Téléporté sur ton île de départ !" : "Teleported back to your starting island!");
        add("message.entropic_research.skyblock.regenerated",
                french ? "Île de départ régénérée en [0, 64, 0] !" : "Starter island regenerated at [0, 64, 0]!");
        add("message.entropic_research.skyblock.overworld_only",
                french ? "Le point de retour de l'île doit être défini dans l'Overworld." : "The island spawn point must be set in the Overworld.");
        add("message.entropic_research.skyblock.spawn_set",
                french ? "Point de retour de l'île défini en [%s, %s, %s] !" : "Island spawn point set to [%s, %s, %s]!");
        add("message.entropic_research.skyblock.spawn_reset",
                french ? "Point de retour de l'île réinitialisé sur l'île de départ." : "Island spawn point reset to the starter island.");
        add("message.entropic_research.skyblock.custom_nbt_info",
                french ? "Pour remplacer l'île par la tienne : enregistre une structure en pack/kubejs/data/entropic_research/structure/skyblock_island.nbt puis /be_island regenerate." : "To replace the island with your own: save a Structure Block file to pack/kubejs/data/entropic_research/structure/skyblock_island.nbt and run /be_island regenerate.");
        add("message.entropic_research.research_already_done",
                french ? "Cette recherche est déjà complétée." : "This research is already completed.");
        add("message.entropic_research.research_missing_prereq",
                french ? "Prérequis de recherche non débloqué." : "Prerequisite research not unlocked.");
        add("message.entropic_research.research_missing_samples",
                french ? "Échantillons requis manquants ou insuffisants." : "Missing or insufficient required samples.");
        add("message.entropic_research.research_completed",
                french ? "Recherche terminée : %s !" : "Research completed: %s!");

        // Nœuds de recherche
        add("research.entropic_research.primitive_metallurgy.title",
                french ? "Métallurgie primitive" : "Primitive Metallurgy");
        add("research.entropic_research.primitive_metallurgy.desc",
                french ? "Étude des alliages cuivre-étain et du bronze." : "Study of copper-tin alloys and bronze.");
        add("research.entropic_research.blast_furnace_basics.title",
                french ? "Hauts-fourneaux" : "Blast Furnaces");
        add("research.entropic_research.blast_furnace_basics.desc",
                french ? "Chauffe réfractaire haute température." : "High-temperature refractory smelting.");
        add("research.entropic_research.steel_metallurgy.title",
                french ? "Métallurgie de l'acier" : "Steel Metallurgy");
        add("research.entropic_research.steel_metallurgy.desc",
                french ? "Affinage de la fonte en acier industriel." : "Refining cast iron into industrial steel.");
        add("research.entropic_research.early_electrification.title",
                french ? "Électrification initiale" : "Early Electrification");
        add("research.entropic_research.early_electrification.desc",
                french ? "Bobines de cuivre, circuits logiques et réseaux numériques." : "Copper coils, logic circuits, and digital networks.");
        add("research.entropic_research.polymer_chemistry.title",
                french ? "Chimie des polymères" : "Polymer Chemistry");
        add("research.entropic_research.polymer_chemistry.desc",
                french ? "Solvants industriels, catalyseurs et synthèses de polymères." : "Industrial solvents, catalysts, and polymer synthesis.");
        add("research.entropic_research.dna_sequencing_intro.title",
                french ? "Systèmes bio-neuraux et ADN" : "Bio-Neural Systems and DNA");
        add("research.entropic_research.dna_sequencing_intro.desc",
                french ? "Convergence génétique apicole et simulation de données neurales." : "Converging bee genetics with neural data simulation.");
        add("research.entropic_research.silicon_microelectronics.title",
                french ? "Microélectronique sur silicium" : "Silicon Microelectronics");
        add("research.entropic_research.silicon_microelectronics.desc",
                french ? "Croissance monocristalline, photolithographie et microprocesseurs T4 en salle blanche." : "Monocrystalline growth, photolithography, and T4 microprocessors in a cleanroom.");
        add("research.entropic_research.arcane_convergence.title",
                french ? "Convergence arcanique" : "Arcane Convergence");
        add("research.entropic_research.arcane_convergence.desc",
                french ? "Fusion de la microélectronique T4, du Mana de Botania et de la Source d'Ars Nouveau." : "Fusing T4 microelectronics, Botania Mana, and Ars Nouveau Source.");
        add("research.entropic_research.high_energy_physics.title",
                french ? "Physique nucléaire haute énergie" : "High-Energy Nuclear Physics");
        add("research.entropic_research.high_energy_physics.desc",
                french ? "Confinement plasma, catalyse d'antimatière et conduits de singularité T6." : "Plasma containment, antimatter catalysis, and T6 singularity conduits.");
        add("research.entropic_research.nanoscale_photonics.title",
                french ? "Photonique nanométrique" : "Nanoscale Photonics");
        add("research.entropic_research.nanoscale_photonics.desc",
                french ? "Treillis nanocarbone, wafers photoniques et nanoprocesseurs T7." : "Nanocarbon lattices, photonic wafers, and T7 nano-processors.");
        add("research.entropic_research.interplanetary_logistics.title",
                french ? "Logistique interplanétaire" : "Interplanetary Logistics");
        add("research.entropic_research.interplanetary_logistics.desc",
                french ? "Alliages orbitaux Desh/Ostrum/Calorite et navigation stellaire T8." : "Orbital Desh/Ostrum/Calorite alloys and T8 stellar navigation.");
        add("research.entropic_research.chaotic_energy_mastery.title",
                french ? "Maîtrise de l'énergie chaotique" : "Chaotic Energy Mastery");
        add("research.entropic_research.chaotic_energy_mastery.desc",
                french ? "Fusion draconique, éclats du Chaos et singularités draconiques T9." : "Draconic fusion, Chaos shards, and T9 draconic singularities.");
        add("research.entropic_research.transfinite_computation.title",
                french ? "Calcul transfini" : "Transfinite Computation");
        add("research.entropic_research.transfinite_computation.desc",
                french ? "Wafers de neutronium, Star Orrery et matrices de convergence éternelle T10." : "Neutronium wafers, Star Orrery, and T10 eternal convergence matrices.");
        add("research.entropic_research.event_horizon_mechanics.title",
                french ? "Mécanique de l'horizon des événements" : "Event Horizon Mechanics");
        add("research.entropic_research.event_horizon_mechanics.desc",
                french ? "Infini, inversion entropique et stabilisation temporelle de Chronos T11." : "Infinity, entropic inversion, and T11 Chronos stabilization.");
        add("research.entropic_research.beyond_entropy.title",
                french ? "Beyond Entropy" : "Beyond Entropy");
        add("research.entropic_research.beyond_entropy.desc",
                french ? "Inversion complète de la mort thermique de l'univers : le Cœur de Beyond Entropy." : "Reversing the heat death of the universe: the Heart of Beyond Entropy.");

        // Advancements (intégrables dans FTB Quests)
        add("advancement.entropic_research.root.title", "Entropic Research");
        add("advancement.entropic_research.root.desc",
                french ? "Fabriquer votre premier banc de recherche." : "Craft your first Research Bench.");
        add("advancement.entropic_research.primitive_metallurgy.title",
                french ? "Alliages de base" : "Basic Alloys");
        add("advancement.entropic_research.primitive_metallurgy.desc",
                french ? "Terminer la recherche Métallurgie primitive." : "Complete Primitive Metallurgy research.");
        add("advancement.entropic_research.blast_furnace_formed.title",
                french ? "Sous pression et sous chaleur" : "Into the Furnace");
        add("advancement.entropic_research.blast_furnace_formed.desc",
                french ? "Former votre premier haut-fourneau multiblock." : "Assemble your first multiblock Blast Furnace.");
        add("advancement.entropic_research.steel_metallurgy.title",
                french ? "Âge de l'acier" : "Age of Steel");
        add("advancement.entropic_research.steel_metallurgy.desc",
                french ? "Terminer la recherche Métallurgie de l'acier." : "Complete Steel Metallurgy research.");
        add("advancement.entropic_research.early_electrification.title",
                french ? "L'aube numérique" : "Digital Dawn");
        add("advancement.entropic_research.early_electrification.desc",
                french ? "Terminer la recherche Électrification initiale." : "Complete Early Electrification research.");
        add("advancement.entropic_research.polymer_chemistry.title",
                french ? "Architecture moléculaire" : "Molecular Architecture");
        add("advancement.entropic_research.polymer_chemistry.desc",
                french ? "Terminer la recherche Chimie des polymères." : "Complete Polymer Chemistry research.");
        add("advancement.entropic_research.dna_sequencing_intro.title",
                french ? "Génétique éthique et simulation" : "Ethical Genetics and Simulation");
        add("advancement.entropic_research.dna_sequencing_intro.desc",
                french ? "Terminer la recherche Systèmes bio-neuraux et ADN." : "Complete Bio-Neural Systems and DNA research.");
        add("advancement.entropic_research.distillation_tower_formed.title",
                french ? "Distillation fractionnée" : "Fractional Distillation");
        add("advancement.entropic_research.distillation_tower_formed.desc",
                french ? "Former votre première Tour de distillation 5x9x5." : "Assemble your first 5x9x5 Distillation Tower.");
        add("advancement.entropic_research.petrochemical_complex_formed.title",
                french ? "Craquage catalytique" : "Catalytic Cracking");
        add("advancement.entropic_research.petrochemical_complex_formed.desc",
                french ? "Former votre premier Complexe pétrochimique 11x7x7." : "Assemble your first 11x7x7 Petrochemical Complex.");
        add("advancement.entropic_research.cleanroom_formed.title",
                french ? "Atmosphère ISO-1" : "ISO-1 Atmosphere");
        add("advancement.entropic_research.cleanroom_formed.desc",
                french ? "Former votre première Salle blanche 9x4x7." : "Assemble your first 9x4x7 Cleanroom Wafer Fab.");
        add("advancement.entropic_research.photolithography_unit_formed.title",
                french ? "Gravure sub-micronique" : "Sub-Micron Lithography");
        add("advancement.entropic_research.photolithography_unit_formed.desc",
                french ? "Former votre première Unité de photolithographie 7x7x11." : "Assemble your first 7x7x11 Photolithography Unit.");
        add("advancement.entropic_research.silicon_microelectronics.title",
                french ? "Rêves de silicium" : "Silicon Dreams");
        add("advancement.entropic_research.silicon_microelectronics.desc",
                french ? "Terminer la recherche Microélectronique sur silicium T4." : "Complete T4 Silicon Microelectronics research.");
        add("advancement.entropic_research.convergence_chamber_formed.title",
                french ? "Résonance technomagique" : "Technomagic Resonance");
        add("advancement.entropic_research.convergence_chamber_formed.desc",
                french ? "Former votre première Chambre de convergence arcanique 11x9x11." : "Assemble your first 11x9x11 Arcane Convergence Chamber.");
        add("advancement.entropic_research.cryogenic_plant_formed.title",
                french ? "Zéro absolu industriel" : "Industrial Absolute Zero");
        add("advancement.entropic_research.cryogenic_plant_formed.desc",
                french ? "Former votre première Centrale cryogénique 13x7x9." : "Assemble your first 13x7x9 Cryogenic Plant.");
        add("advancement.entropic_research.arcane_convergence.title",
                french ? "L'Éveil d'ARCANA" : "ARCANA Awakened");
        add("advancement.entropic_research.arcane_convergence.desc",
                french ? "Terminer la recherche Convergence arcanique T5." : "Complete T5 Arcane Convergence research.");
        add("advancement.entropic_research.plasma_synthesizer_formed.title",
                french ? "Confinement Cherenkov" : "Cherenkov Containment");
        add("advancement.entropic_research.plasma_synthesizer_formed.desc",
                french ? "Former votre premier Synthétiseur à plasma haute énergie 11x13x11." : "Assemble your first 11x13x11 High-Energy Plasma Synthesizer.");
        add("advancement.entropic_research.bioreactor_formed.title",
                french ? "Symbiose technomagique" : "Technomagic Symbiosis");
        add("advancement.entropic_research.bioreactor_formed.desc",
                french ? "Former votre premier Bioréacteur technomagique 13x9x13." : "Assemble your first 13x9x13 Technomagic Bioreactor.");
        add("advancement.entropic_research.high_energy_physics.title",
                french ? "Point de criticité" : "Point of Criticality");
        add("advancement.entropic_research.high_energy_physics.desc",
                french ? "Terminer la recherche Physique nucléaire haute énergie T6." : "Complete T6 High-Energy Nuclear Physics research.");
        add("advancement.entropic_research.nanoscale_photonics.title",
                french ? "Échelle nanométrique" : "Nanoscale Precision");
        add("advancement.entropic_research.nanoscale_photonics.desc",
                french ? "Terminer la recherche Photonique nanométrique T7." : "Complete T7 Nanoscale Photonics research.");
        add("advancement.entropic_research.particle_accelerator_formed.title",
                french ? "Anneau synchrotron" : "Synchrotron Ring");
        add("advancement.entropic_research.particle_accelerator_formed.desc",
                french ? "Former votre premier Accélérateur de particules synchrotron 31x7x31." : "Assemble your first 31x7x31 Synchrotron Particle Accelerator.");
        add("advancement.entropic_research.interplanetary_logistics.title",
                french ? "Horizons orbitaux" : "Orbital Horizons");
        add("advancement.entropic_research.interplanetary_logistics.desc",
                french ? "Terminer la recherche Logistique interplanétaire T8." : "Complete T8 Interplanetary Logistics research.");
        add("advancement.entropic_research.exotic_forge_formed.title",
                french ? "Plasma de quarks confiné" : "Confined Quark Plasma");
        add("advancement.entropic_research.exotic_forge_formed.desc",
                french ? "Former votre première Forge de matière exotique 19x23x19." : "Assemble your first 19x23x19 Exotic Matter Forge.");
        add("advancement.entropic_research.chaotic_energy_mastery.title",
                french ? "Singularité draconique" : "Draconic Singularity");
        add("advancement.entropic_research.chaotic_energy_mastery.desc",
                french ? "Terminer la recherche Maîtrise de l'énergie chaotique T9." : "Complete T9 Chaotic Energy Mastery research.");
        add("advancement.entropic_research.transfinite_computation.title",
                french ? "Matière transfinie" : "Transfinite Matter");
        add("advancement.entropic_research.transfinite_computation.desc",
                french ? "Terminer la recherche Calcul transfini T10." : "Complete T10 Transfinite Computation research.");
        add("advancement.entropic_research.quantum_stabilizer_formed.title",
                french ? "Observatoire spatio-temporel" : "Spacetime Observatory");
        add("advancement.entropic_research.quantum_stabilizer_formed.desc",
                french ? "Former votre premier Observatoire / Stabilisateur quantique 31x37x31." : "Assemble your first 31x37x31 Quantum Stabilizer Observatory.");
        add("advancement.entropic_research.event_horizon_mechanics.title",
                french ? "Horizon des événements" : "Event Horizon");
        add("advancement.entropic_research.event_horizon_mechanics.desc",
                french ? "Terminer la recherche Mécanique de l'horizon des événements T11." : "Complete T11 Event Horizon Mechanics research.");
        add("advancement.entropic_research.entropy_reverser_formed.title",
                french ? "Monolithe anti-entropique" : "Anti-Entropic Monolith");
        add("advancement.entropic_research.entropy_reverser_formed.desc",
                french ? "Former le Monolithe Inverseur d'Entropie 65x49x65 (T12)." : "Assemble the 65x49x65 Entropy Reverser Monolith (T12).");
        add("advancement.entropic_research.beyond_entropy.title",
                french ? "Au-delà de l'Entropie" : "Beyond Entropy");
        add("advancement.entropic_research.beyond_entropy.desc",
                french ? "Terminer la recherche ultime Beyond Entropy T12 !" : "Complete the ultimate T12 Beyond Entropy research!");

        // Tous les matériaux enregistrés dans ERMaterials + traductions des tags #c: (requis par EMI)
        Set<String> emittedTagKeys = new HashSet<>();

        for (MaterialForm form : MaterialForm.values()) {
            String folderKey = "tag.item.c." + form.commonTagFolder();
            if (emittedTagKeys.add(folderKey)) {
                add(folderKey, french ? form.frenchTagFolderName() : form.englishTagFolderName());
            }
        }

        for (MaterialEntry material : ERMaterials.all()) {
            material.items().forEach((form, item) -> {
                add(
                        item.get(),
                        french ? form.formatFrench(material.frenchName()) : form.formatEnglish(material.englishName())
                );
                String tagKey = "tag.item.c." + form.commonTagFolder() + "." + material.id();
                if (emittedTagKeys.add(tagKey)) {
                    add(
                            tagKey,
                            french ? form.formatFrenchTag(material.frenchName()) : form.formatEnglishTag(material.englishName())
                    );
                }
            });
            material.blocks().forEach((form, block) -> {
                add(
                        block.get(),
                        french ? form.formatFrench(material.frenchName()) : form.formatEnglish(material.englishName())
                );
                String tagKey = "tag.item.c." + form.commonTagFolder() + "." + material.id();
                if (emittedTagKeys.add(tagKey)) {
                    add(
                            tagKey,
                            french ? form.formatFrenchTag(material.frenchName()) : form.formatEnglishTag(material.englishName())
                    );
                }
            });
        }
    }
}
