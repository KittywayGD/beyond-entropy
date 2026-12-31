// Beyond Entropy — Startup script (KubeJS 1.21.1 NeoForge)
if (Platform.isLoaded('extendedae') && Platform.isLoaded('ae2')) {
    StartupEvents.registry('item', event => {
        event.create('beyond_entropy:infinity_matter_ball_cell', 'extendedae:custom_infinity_cell')
            .itemType('ae2:matter_ball')
            .cellModel('extendedae:block/drive/infinity_cobblestone_cell')
            .texture('extendedae:item/infinity_cell')
            .displayName('ME Infinity Matter Ball Cell')
    })
}

console.info('[Beyond Entropy] Startup scripts loaded (MC 1.21.1 / NeoForge).')
