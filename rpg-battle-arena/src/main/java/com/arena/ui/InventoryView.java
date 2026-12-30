package com.arena.ui;

import com.arena.model.Character;
import com.arena.model.Item;
import com.arena.service.ItemService;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.function.Function;

public class InventoryView extends VBox {
    private final ItemService shop;
    private final Character hero;
    private final TableView<Item> table = new TableView<>();
    private final Label stats = new Label();
    private final Label message = new Label();

    public InventoryView(ItemService shop, Character hero) {
        super(10);
        this.shop = shop;
        this.hero = hero;
        getStyleClass().add("shop");
        setStyle("-fx-padding: 15;");

        addColumn("Name", Item::getName);
        addColumn("Category", Item::getCategory);
        addColumn("Bonus ATK", i -> String.valueOf(i.getBonusAtk()));
        addColumn("Equipped", i -> i.getName().equals(shop.getEquipped(hero)) ? "Yes" : "");

        HBox buttons = new HBox(10, button("Equip", this::equip),
                button("Unequip", this::unequip), button("Discard", this::discard));

        getChildren().addAll(stats, table, buttons, message);
        refresh();
    }

    public void refresh() {
        stats.setText("Attack: " + hero.getAttack());
        table.getItems().setAll(shop.getInventory(hero));
        table.refresh();
    }

    private void equip() {
        Item item = table.getSelectionModel().getSelectedItem();
        if (item == null) message.setText("Select an item first");
        else if (shop.equipItem(hero, item)) message.setText("Equipped " + item.getName());
        refresh();
    }

    private void unequip() {
        shop.unequip(hero);
        message.setText("Unequipped");
        refresh();
    }

    private void discard() {
        Item item = table.getSelectionModel().getSelectedItem();
        if (item == null) message.setText("Select an item first");
        else if (shop.discardItem(hero, item)) message.setText("Discarded " + item.getName());
        refresh();
    }

    private void addColumn(String title, Function<Item, String> value) {
        TableColumn<Item, String> column = new TableColumn<>(title);
        column.setCellValueFactory(c -> new SimpleStringProperty(value.apply(c.getValue())));
        column.setPrefWidth(120);
        table.getColumns().add(column);
    }

    private Button button(String text, Runnable action) {
        Button b = new Button(text);
        b.setOnAction(e -> action.run());
        return b;
    }
}