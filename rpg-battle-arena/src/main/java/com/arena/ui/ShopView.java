package com.arena.ui;

import com.arena.model.Character;
import com.arena.model.Item;
import com.arena.service.ItemService;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.function.Function;

public class ShopView extends VBox {
    private final TableView<Item> table = new TableView<>();

    public ShopView(ItemService shop, Character hero) {
        super(10);
        setStyle("-fx-padding: 15;");

        addColumn("Name", Item::getName);
        addColumn("Category", Item::getCategory);
        addColumn("Price", i -> String.valueOf(i.getPrice()));
        addColumn("Bonus ATK", i -> String.valueOf(i.getBonusAtk()));
        show(shop.viewAllItems());

        TextField search = new TextField();
        search.setPromptText("Search by name");
        search.textProperty().addListener((o, old, text) -> show(shop.searchByName(text)));

        Label message = new Label("Attack: " + hero.getAttack());
        Button buy = new Button("Buy");
        buy.setOnAction(e -> {
            Item item = table.getSelectionModel().getSelectedItem();
            if (item == null) {
                message.setText("Select an item first");
            } else if (shop.buyItem(hero, item.getId())) {
                message.setText("Bought " + item.getName() + ". Attack: " + hero.getAttack());
            } else {
                message.setText("Not enough gold or already equipped");
            }
        });

        getChildren().addAll(search, table, buy, message);
    }

    private void addColumn(String title, Function<Item, String> value) {
        TableColumn<Item, String> column = new TableColumn<>(title);
        column.setCellValueFactory(c -> new SimpleStringProperty(value.apply(c.getValue())));
        column.setPrefWidth(120);
        table.getColumns().add(column);
    }

    private void show(List<Item> items) {
        table.getItems().setAll(items);
    }
}