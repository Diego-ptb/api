package com.skintrades.api.infrastructure.config;

import com.skintrades.api.domain.ItemType;
import com.skintrades.api.domain.repository.ItemTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ItemTypeRepository itemTypeRepository;

    @Override
    public void run(String... args) throws Exception {
        initializeItemTypes();
    }

    private void initializeItemTypes() {
        List<ItemType> types = Arrays.asList(
                createItemType(1L, "Skin", "Skin", "Weapon skin"),
                createItemType(2L, "Soundtrack", "Soundtrack", "Music kit"),
                createItemType(3L, "Crate", "Crate", "Weapon case"),
                createItemType(4L, "Agent", "Agent", "Playable character"),
                createItemType(5L, "Sticker", "Sticker", "Weapon sticker"));

        for (ItemType type : types) {
            if (itemTypeRepository.findById(type.getId()).isEmpty()) {
                itemTypeRepository.save(type);
            }
        }
    }

    private ItemType createItemType(Long id, String name, String displayName, String description) {
        ItemType type = new ItemType();
        type.setId(id);
        type.setName(name);
        type.setDisplayName(displayName);
        type.setDescription(description);
        return type;
    }
}
