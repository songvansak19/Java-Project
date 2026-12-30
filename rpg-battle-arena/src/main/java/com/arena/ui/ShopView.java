package com.arena.ui;

import com.arena.model.Character;
import com.arena.model.Item;
import com.arena.model.Mage;
import com.arena.model.Warrior;
import com.arena.service.ItemService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class ShopView extends VBox {
    private final ItemService shop;
    private final Character hero;
    private final TableView<Item> shopTable = new TableView<>();
    private final TextField search = new TextField();
    private final Label stats = new Label();
    private final Label message = new Label();

    public ShopView(ItemService shop, Character hero) {
        super(10);
        this.shop = shop;
        this.hero = hero;
        getStyleClass().add("shop");
        setStyle("-fx-padding: 15;");

        setUp(shopTable);

        search.setPromptText("Search ID, name or category");
        search.textProperty().addListener((o, old, text) -> showShop());

        getChildren().addAll(stats, search, shopTable, button("Buy", this::buy), message);

        
        showShop();
        refresh();
    }

    

    private void buy() {
        Item item = shopTable.getSelectionModel().getSelectedItem();
        if (item == null)
            message.setText("Select a shop item first");
        else if (shop.owns(hero, item.getId()))
            message.setText("You already own it");
        else if (shop.buyItem(hero, item.getId()))
            message.setText("Bought " + item.getName());
        else
            message.setText("Not enough gold");
        refresh();
    }

    private void showShop() {
        String text = search.getText().trim().toLowerCase();
        List<Item> result = new ArrayList<>();
        for (Item i : shop.viewAllItems()) {
            if (i.getId().toLowerCase().contains(text) || i.getName().toLowerCase().contains(text)
                    || i.getCategory().toLowerCase().contains(text)) {
                result.add(i);
            }
        }
        result.sort(Comparator.comparing(Item::getId));
        shopTable.getItems().setAll(result);
    }

    private void refresh() {
        int gold = hero instanceof Warrior w ? w.getGold() : ((Mage) hero).getGold();
        stats.setText(hero.getName() + "   Gold: " + gold);
    }

    private void setUp(TableView<Item> table) {
        table.setPrefHeight(300);
        addColumn(table, "Name", Item::getName);
        addColumn(table, "Category", Item::getCategory);
        addColumn(table, "Price", i -> String.valueOf(i.getPrice()));
        addColumn(table, "Bonus ATK", i -> String.valueOf(i.getBonusAtk()));
    }

    private void addColumn(TableView<Item> table, String title, Function<Item, String> value) {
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